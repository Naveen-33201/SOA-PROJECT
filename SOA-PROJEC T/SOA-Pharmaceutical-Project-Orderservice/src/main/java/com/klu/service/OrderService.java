package com.klu.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.klu.dto.MedicineResponse;
import com.klu.dto.OrderTrackingEntryResponse;
import com.klu.dto.OrderTrackingResponse;
import com.klu.dto.UserResponse;
import com.klu.entity.Order;
import com.klu.entity.OrderStatus;
import com.klu.entity.OrderTracking;
import com.klu.repository.OrderRepository;
import com.klu.repository.OrderTrackingRepository;
import com.klu.repository.PaymentRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderTrackingRepository orderTrackingRepository;
    private final PaymentRepository paymentRepository;
    private final RestTemplate restTemplate;

    public OrderService(OrderRepository orderRepository,
                        OrderTrackingRepository orderTrackingRepository,
                        PaymentRepository paymentRepository,
                        RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.orderTrackingRepository = orderTrackingRepository;
        this.paymentRepository = paymentRepository;
        this.restTemplate = restTemplate;
    }

    // Create Order
    public Order createOrder(Order order, String token) {

        // -----------------------------------------
        // 1. Get logged-in user from User Service
        // -----------------------------------------
        String userUrl =
                "http://SOA-Pharmaceutical-Project-UserService/users/me";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);

        HttpEntity<Void> requestEntity =
                new HttpEntity<>(headers);

        UserResponse user;

        try {
            user = restTemplate.exchange(
                    userUrl,
                    HttpMethod.GET,
                    requestEntity,
                    UserResponse.class
            ).getBody();

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Unable to verify logged-in user"
            );
        }

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User not found"
            );
        }

        // Set userId from authenticated user
        order.setUserId(user.getId());


        // -----------------------------------------
        // 2. Get medicine details
        // -----------------------------------------
        String medicineUrl =
                "http://SOA-Pharmaceutical-Project-MedicineService/medicines/"
                + order.getMedicineId();

        MedicineResponse medicine;

        try {
            medicine = restTemplate.getForObject(
                    medicineUrl,
                    MedicineResponse.class
            );

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Medicine Service is currently unavailable"
            );
        }

        if (medicine == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Medicine with ID "
                    + order.getMedicineId()
                    + " does not exist"
            );
        }


        // -----------------------------------------
        // 3. Validate quantity
        // -----------------------------------------
        if (order.getQuantity() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than 0"
            );
        }

        if (order.getQuantity() > medicine.getStock()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient stock for medicine "
                    + medicine.getName()
            );
        }


        // -----------------------------------------
        // 4. Calculate total price
        // -----------------------------------------
        double totalPrice =
                medicine.getPrice() * order.getQuantity();


        // -----------------------------------------
        // 5. Reduce medicine stock
        // -----------------------------------------
        String stockUrl =
                "http://SOA-Pharmaceutical-Project-MedicineService/medicines/"
                + order.getMedicineId()
                + "/reduce-stock?quantity="
                + order.getQuantity();

        try {

            restTemplate.put(
                    stockUrl,
                    null
            );

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to update medicine stock"
            );
        }


        // -----------------------------------------
        // 6. Set order details
        // -----------------------------------------
        order.setTotalPrice(totalPrice);
        order.setStatus("PLACED");
        order.setPaid(false);


        // -----------------------------------------
        // 7. Save order and its initial tracking event
        // -----------------------------------------
        Order savedOrder = orderRepository.save(order);
        orderTrackingRepository.save(new OrderTracking(savedOrder, order.getStatus()));
        return savedOrder;
    }


    // Get all orders
    // This will later be restricted to PHARMACY
    public List<Order> getAllOrders() {

        return orderRepository.findAll();
    }


    // Get order by ID
    public Order getOrderById(Long id) {

        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Order with ID "
                                + id
                                + " does not exist"
                        )
                );
    }

    @Transactional
    public Order updateStatus(
            Long id,
            String requestedStatus,
            Authentication authentication) {

        requireAuthority(authentication, "ROLE_PHARMACY");

        Order order = getOrderById(id);
        OrderStatus currentStatus;
        OrderStatus nextStatus;
        try {
            currentStatus = OrderStatus.fromValue(order.getStatus());
            nextStatus = OrderStatus.fromValue(requestedStatus);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage()
            );
        }

        OrderStatus expectedStatus = currentStatus.next();
        if (expectedStatus != nextStatus) {
            String transitionMessage = expectedStatus == null
                    ? currentStatus + " is the final order status; no further transition is allowed."
                    : "The next allowed status is " + expectedStatus + ".";
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order status transition from " + currentStatus
                            + " to " + nextStatus
                            + ". " + transitionMessage
            );
        }

        order.setStatus(nextStatus.name());
        Order savedOrder = orderRepository.save(order);
        orderTrackingRepository.save(new OrderTracking(savedOrder, nextStatus.name()));
        return savedOrder;
    }

    @Transactional(readOnly = true)
    public OrderTrackingResponse getTracking(
            Long id,
            String token,
            Authentication authentication) {

        requireOneOfAuthorities(authentication, "ROLE_CUSTOMER", "ROLE_PHARMACY");

        Order order = getOrderById(id);
        if (hasAuthority(authentication, "ROLE_CUSTOMER")) {
            UserResponse user = getCurrentUser(token);
            if (order.getUserId() == null || !order.getUserId().equals(user.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You can only track orders placed by your account"
                );
            }
        }

        List<OrderTrackingEntryResponse> history =
                orderTrackingRepository.findByOrderIdOrderByChangedAtAsc(id)
                        .stream()
                        .map(entry -> new OrderTrackingEntryResponse(
                                entry.getStatus(),
                                entry.getChangedAt()
                        ))
                        .collect(Collectors.toList());

        return new OrderTrackingResponse(id, order.getStatus(), history);
    }


    // Get orders belonging to logged-in user
    public List<Order> getMyOrders(String token) {
        UserResponse user = getCurrentUser(token);
        return orderRepository.findByUserId(user.getId());
    }

    private UserResponse getCurrentUser(String token) {
        String userUrl =
                "http://SOA-Pharmaceutical-Project-UserService/users/me";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        UserResponse user;
        try {
            user = restTemplate.exchange(
                    userUrl,
                    HttpMethod.GET,
                    requestEntity,
                    UserResponse.class
            ).getBody();
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Unable to verify logged-in user"
            );
        }
        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User not found"
            );
        }
        return user;
    }

    private void requireAuthority(Authentication authentication, String authority) {
        if (!hasAuthority(authentication, authority)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only PHARMACY users can update order status"
            );
        }
    }

    private void requireOneOfAuthorities(
            Authentication authentication,
            String firstAuthority,
            String secondAuthority) {
        if (!hasAuthority(authentication, firstAuthority)
                && !hasAuthority(authentication, secondAuthority)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only CUSTOMER and PHARMACY users can access order tracking"
            );
        }
    }

    private boolean hasAuthority(Authentication authentication, String authority) {
        if (authentication == null || authentication.getAuthorities() == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority::equals);
    }


    // Delete order
    @Transactional
    public void deleteOrder(Long id) {

        if (!orderRepository.existsById(id)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order with ID "
                    + id
                    + " does not exist"
            );
        }

        orderTrackingRepository.deleteByOrderId(id);
        paymentRepository.deleteByOrderId(id);
        orderRepository.deleteById(id);
    }
}