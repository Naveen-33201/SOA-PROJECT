package com.klu.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.klu.dto.CreatePaymentRequest;
import com.klu.dto.PaymentResponse;
import com.klu.dto.UserResponse;
import com.klu.entity.Order;
import com.klu.entity.Payment;
import com.klu.entity.PaymentMethod;
import com.klu.entity.PaymentStatus;
import com.klu.repository.OrderRepository;
import com.klu.repository.PaymentRepository;

@Service
public class PaymentService {

    private static final String USER_URL =
            "http://SOA-Pharmaceutical-Project-UserService/users/me";

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final RestTemplate restTemplate;

    public PaymentService(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.restTemplate = restTemplate;
    }

    @Transactional
    public PaymentResponse createPayment(
            CreatePaymentRequest request,
            String token,
            Authentication authentication) {

        requireCustomer(authentication);
        if (request == null || request.getOrderId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "orderId is required"
            );
        }
        if (request.getPaymentMethod() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "paymentMethod is required (UPI, CARD, or COD)"
            );
        }

        Order order = orderRepository.findByIdForUpdate(request.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order with ID " + request.getOrderId() + " does not exist"
                ));

        UserResponse user = getCurrentUser(token);
        if (order.getUserId() == null || !order.getUserId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only pay for orders placed by your account"
            );
        }
        if (Boolean.TRUE.equals(order.getPaid())
                || paymentRepository.existsByOrder_IdAndPaymentStatus(
                        order.getId(),
                        PaymentStatus.SUCCESS
                )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This order already has a successful payment"
            );
        }

        Double savedTotal = order.getTotalPrice();
        if (savedTotal == null || !Double.isFinite(savedTotal) || savedTotal < 0) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "The saved order total is invalid; payment cannot be created"
            );
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(BigDecimal.valueOf(savedTotal).setScale(2, RoundingMode.HALF_UP));
        payment.setPaymentMethod(request.getPaymentMethod());

        if (request.getPaymentMethod() == PaymentMethod.COD) {
            payment.setPaymentStatus(PaymentStatus.PENDING);
        } else if (request.isSimulateFailure()) {
            payment.setPaymentStatus(PaymentStatus.FAILED);
        } else {
            payment.setPaymentStatus(PaymentStatus.SUCCESS);
            payment.setTransactionId("DEMO-" + UUID.randomUUID());
            order.setPaid(true);
            orderRepository.save(order);
        }

        return new PaymentResponse(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(
            Long paymentId,
            String token,
            Authentication authentication) {

        requireCustomer(authentication);
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment with ID " + paymentId + " does not exist"
                ));
        UserResponse user = getCurrentUser(token);
        verifyPaymentOwner(payment, user);
        return new PaymentResponse(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPayments(
            String token,
            Authentication authentication) {

        requireCustomer(authentication);
        UserResponse user = getCurrentUser(token);
        return paymentRepository.findByOrder_UserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(PaymentResponse::new)
                .collect(Collectors.toList());
    }

    private UserResponse getCurrentUser(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);
        try {
            UserResponse user = restTemplate.exchange(
                    USER_URL,
                    HttpMethod.GET,
                    new HttpEntity<Void>(headers),
                    UserResponse.class
            ).getBody();
            if (user == null) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Unable to verify logged-in user"
                );
            }
            return user;
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Unable to verify logged-in user"
            );
        }
    }

    private void verifyPaymentOwner(Payment payment, UserResponse user) {
        if (payment.getOrder().getUserId() == null
                || !payment.getOrder().getUserId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only view payments for orders placed by your account"
            );
        }
    }

    private void requireCustomer(Authentication authentication) {
        if (authentication == null || authentication.getAuthorities() == null
                || authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .noneMatch("ROLE_CUSTOMER"::equals)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only CUSTOMER users can access payment information"
            );
        }
    }
}
