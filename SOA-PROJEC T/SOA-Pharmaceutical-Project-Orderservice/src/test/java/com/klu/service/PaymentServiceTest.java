package com.klu.service;

import java.util.List;
import java.util.Optional;

import com.klu.dto.CreatePaymentRequest;
import com.klu.dto.UserResponse;
import com.klu.entity.Order;
import com.klu.entity.Payment;
import com.klu.entity.PaymentMethod;
import com.klu.entity.PaymentStatus;
import com.klu.repository.OrderRepository;
import com.klu.repository.PaymentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    private static final String USER_URL =
            "http://SOA-Pharmaceutical-Project-UserService/users/me";

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void successfulDemoPaymentUsesSavedOrderAmountAndMarksOrderPaid() {
        Order order = order(44L, 10L, 125.50);
        when(orderRepository.findByIdForUpdate(44L)).thenReturn(Optional.of(order));
        mockCurrentUser(10L);
        when(paymentRepository.existsByOrder_IdAndPaymentStatus(44L, PaymentStatus.SUCCESS))
                .thenReturn(false);
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(orderRepository.save(order)).thenReturn(order);

        var result = paymentService.createPayment(
                request(44L, PaymentMethod.UPI, false),
                "Bearer token",
                authentication("CUSTOMER")
        );

        assertEquals(125.50, result.getAmount().doubleValue());
        assertEquals(PaymentStatus.SUCCESS, result.getPaymentStatus());
        assertTrue(result.getTransactionId().startsWith("DEMO-"));
        assertTrue(order.getPaid());
        verify(orderRepository).save(order);
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void failedDemoPaymentDoesNotMarkOrderPaid() {
        Order order = order(44L, 10L, 125.50);
        when(orderRepository.findByIdForUpdate(44L)).thenReturn(Optional.of(order));
        mockCurrentUser(10L);
        when(paymentRepository.existsByOrder_IdAndPaymentStatus(44L, PaymentStatus.SUCCESS))
                .thenReturn(false);
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = paymentService.createPayment(
                request(44L, PaymentMethod.CARD, true),
                "Bearer token",
                authentication("CUSTOMER")
        );

        assertEquals(PaymentStatus.FAILED, result.getPaymentStatus());
        assertNull(result.getTransactionId());
        assertFalse(order.getPaid());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void codPaymentRemainsPendingAndUnpaid() {
        Order order = order(44L, 10L, 125.50);
        when(orderRepository.findByIdForUpdate(44L)).thenReturn(Optional.of(order));
        mockCurrentUser(10L);
        when(paymentRepository.existsByOrder_IdAndPaymentStatus(44L, PaymentStatus.SUCCESS))
                .thenReturn(false);
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = paymentService.createPayment(
                request(44L, PaymentMethod.COD, false),
                "Bearer token",
                authentication("CUSTOMER")
        );

        assertEquals(PaymentStatus.PENDING, result.getPaymentStatus());
        assertNull(result.getTransactionId());
        assertFalse(order.getPaid());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void duplicateSuccessfulPaymentIsRejected() {
        Order order = order(44L, 10L, 125.50);
        order.setPaid(true);
        when(orderRepository.findByIdForUpdate(44L)).thenReturn(Optional.of(order));
        mockCurrentUser(10L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.createPayment(
                        request(44L, PaymentMethod.UPI, false),
                        "Bearer token",
                        authentication("CUSTOMER")
                )
        );

        assertEquals(409, exception.getStatusCode().value());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void successfulPaymentRecordAlsoPreventsDuplicate() {
        Order order = order(44L, 10L, 125.50);
        when(orderRepository.findByIdForUpdate(44L)).thenReturn(Optional.of(order));
        mockCurrentUser(10L);
        when(paymentRepository.existsByOrder_IdAndPaymentStatus(44L, PaymentStatus.SUCCESS))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.createPayment(
                        request(44L, PaymentMethod.CARD, false),
                        "Bearer token",
                        authentication("CUSTOMER")
                )
        );

        assertEquals(409, exception.getStatusCode().value());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void customerCannotPayAnotherCustomersOrder() {
        when(orderRepository.findByIdForUpdate(44L))
                .thenReturn(Optional.of(order(44L, 99L, 125.50)));
        mockCurrentUser(10L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.createPayment(
                        request(44L, PaymentMethod.UPI, false),
                        "Bearer token",
                        authentication("CUSTOMER")
                )
        );

        assertEquals(403, exception.getStatusCode().value());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void pharmacyCannotCreatePayment() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.createPayment(
                        request(44L, PaymentMethod.UPI, false),
                        "Bearer token",
                        authentication("PHARMACY")
                )
        );

        assertEquals(403, exception.getStatusCode().value());
        verify(orderRepository, never()).findByIdForUpdate(anyLong());
    }

    @Test
    void customerCannotViewAnotherCustomersPayment() {
        Order order = order(44L, 99L, 125.50);
        Payment payment = new Payment();
        payment.setOrder(order);
        when(paymentRepository.findById(3L)).thenReturn(Optional.of(payment));
        mockCurrentUser(10L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.getPayment(3L, "Bearer token", authentication("CUSTOMER"))
        );

        assertEquals(403, exception.getStatusCode().value());
    }

    @Test
    void paymentHistoryIsScopedToAuthenticatedCustomer() {
        Order order = order(44L, 10L, 125.50);
        Payment payment = new Payment();
        payment.setId(3L);
        payment.setOrder(order);
        payment.setPaymentMethod(PaymentMethod.UPI);
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        when(paymentRepository.findByOrder_UserIdOrderByCreatedAtDesc(10L))
                .thenReturn(List.of(payment));
        mockCurrentUser(10L);

        var result = paymentService.getMyPayments(
                "Bearer token",
                authentication("CUSTOMER")
        );

        assertEquals(1, result.size());
        assertEquals(44L, result.get(0).getOrderId());
        verify(paymentRepository).findByOrder_UserIdOrderByCreatedAtDesc(10L);
    }

    private Order order(Long id, Long userId, Double total) {
        Order order = new Order();
        order.setId(id);
        order.setUserId(userId);
        order.setTotalPrice(total);
        order.setStatus("PLACED");
        return order;
    }

    private CreatePaymentRequest request(
            Long orderId,
            PaymentMethod method,
            boolean simulateFailure) {
        CreatePaymentRequest request = new CreatePaymentRequest();
        request.setOrderId(orderId);
        request.setPaymentMethod(method);
        request.setSimulateFailure(simulateFailure);
        return request;
    }

    private void mockCurrentUser(Long id) {
        UserResponse user = new UserResponse();
        user.setId(id);
        user.setEmail("customer@example.com");
        user.setRole("CUSTOMER");
        when(restTemplate.exchange(
                eq(USER_URL),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(UserResponse.class)
        )).thenReturn(ResponseEntity.ok(user));
    }

    private Authentication authentication(String role) {
        return new UsernamePasswordAuthenticationToken(
                "user@example.com",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
    }
}
