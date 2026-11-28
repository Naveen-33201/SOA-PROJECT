
package com.klu.service;

import com.klu.dto.MedicineResponse;
import com.klu.dto.UserResponse;
import com.klu.entity.Order;
import com.klu.entity.OrderTracking;
import com.klu.repository.OrderRepository;
import com.klu.repository.OrderTrackingRepository;
import com.klu.repository.PaymentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderTrackingRepository orderTrackingRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private OrderService orderService;

    private static final String USER_URL =
        "http://SOA-Pharmaceutical-Project-UserService/users/me";

    private static final String MEDICINE_URL =
        "http://SOA-Pharmaceutical-Project-MedicineService/medicines/1";

    // Create sample user
    private UserResponse createUser() {
        UserResponse user = new UserResponse();
        user.setId(10L);
        user.setName("Customer One");
        user.setEmail("customer@gmail.com");
        user.setRole("CUSTOMER");
        return user;
    }

    private Authentication authentication(String role) {
        return new UsernamePasswordAuthenticationToken(
                "user@example.com",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
    }

    // Create sample medicine
    private MedicineResponse createMedicine() {
        MedicineResponse medicine = new MedicineResponse();
        medicine.setId(1L);
        medicine.setName("Paracetamol");
        medicine.setCategory("Pain Relief");
        medicine.setPrice(25.0);
        medicine.setStock(100);
        return medicine;
    }

    // Create sample order
    private Order createOrder() {
        Order order = new Order();
        order.setMedicineId(1L);
        order.setQuantity(2);
        return order;
    }

    // Mock User Service response
    private void mockUserService(UserResponse user) {
        when(restTemplate.exchange(
            eq(USER_URL),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            eq(UserResponse.class)
        )).thenReturn(ResponseEntity.ok(user));
    }

    // 1. Test successful order creation
    @Test
    void testCreateOrder() {

        Order order = createOrder();

        mockUserService(createUser());

        when(restTemplate.getForObject(
            MEDICINE_URL,
            MedicineResponse.class
        )).thenReturn(createMedicine());

        when(orderRepository.save(any(Order.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.createOrder(order, "Bearer test-token");

        assertNotNull(result);
        assertEquals(10L, result.getUserId());
        assertEquals(50.0, result.getTotalPrice());
        assertEquals("PLACED", result.getStatus());

        verify(restTemplate).put(
            contains("/medicines/1/reduce-stock?quantity=2"),
            isNull()
        );

        verify(orderRepository).save(order);
        verify(orderTrackingRepository).save(any(OrderTracking.class));
    }

    @Test
    void updateStatusAcceptsOnlyNextStatusForPharmacy() {
        Order order = createOrder();
        order.setId(1L);
        order.setStatus("PLACED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order updated = orderService.updateStatus(1L, "CONFIRMED", authentication("PHARMACY"));

        assertEquals("CONFIRMED", updated.getStatus());
        verify(orderTrackingRepository).save(any(OrderTracking.class));
    }

    @Test
    void updateStatusRejectsSkippedTransition() {
        Order order = createOrder();
        order.setId(1L);
        order.setStatus("PLACED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.updateStatus(1L, "PACKED", authentication("PHARMACY"))
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(orderRepository, never()).save(any());
        verify(orderTrackingRepository, never()).save(any());
    }

    @Test
    void updateStatusRejectsUnknownStatus() {
        Order order = createOrder();
        order.setId(1L);
        order.setStatus("PLACED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.updateStatus(1L, "CANCELLED", authentication("PHARMACY"))
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void customerCannotUpdateOrderStatus() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.updateStatus(1L, "CONFIRMED", authentication("CUSTOMER"))
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(orderRepository, never()).findById(anyLong());
    }

    @Test
    void customerCannotTrackAnotherCustomersOrder() {
        Order order = createOrder();
        order.setId(1L);
        order.setUserId(99L);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        mockUserService(createUser());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.getTracking(1L, "Bearer token", authentication("CUSTOMER"))
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verify(orderTrackingRepository, never()).findByOrderIdOrderByChangedAtAsc(anyLong());
    }

    @Test
    void customerCanTrackTheirOwnOrder() {
        Order order = createOrder();
        order.setId(1L);
        order.setUserId(10L);
        order.setStatus("PLACED");
        mockUserService(createUser());
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        OrderTracking tracking = new OrderTracking(order, "PLACED");
        tracking.setChangedAt(Instant.now());
        when(orderTrackingRepository.findByOrderIdOrderByChangedAtAsc(1L))
                .thenReturn(List.of(tracking));

        var result = orderService.getTracking(
                1L,
                "Bearer token",
                authentication("CUSTOMER")
        );

        assertEquals(1L, result.getOrderId());
        assertEquals("PLACED", result.getCurrentStatus());
        assertEquals(1, result.getHistory().size());
        assertEquals("PLACED", result.getHistory().get(0).getStatus());
    }

    // 2. Test User Service unavailable
    @Test
    void testCreateOrderUserServiceUnavailable() {

        Order order = createOrder();

        when(restTemplate.exchange(
            eq(USER_URL),
            eq(HttpMethod.GET),
            any(HttpEntity.class),
            eq(UserResponse.class)
        )).thenThrow(new RestClientException("Service unavailable"));

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> orderService.createOrder(order, "Bearer token"));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());

        verify(orderRepository, never()).save(any());
    }

    // 3. Test user not found
    @Test
    void testCreateOrderUserNotFound() {

        Order order = createOrder();

        mockUserService(null);

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> orderService.createOrder(order, "Bearer token"));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }

    // 4. Test Medicine Service unavailable
    @Test
    void testCreateOrderMedicineServiceUnavailable() {

        Order order = createOrder();

        mockUserService(createUser());

        when(restTemplate.getForObject(
            MEDICINE_URL,
            MedicineResponse.class
        )).thenThrow(new RestClientException("Service unavailable"));

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> orderService.createOrder(order, "Bearer token"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE,
            exception.getStatusCode());
    }

    // 5. Test medicine not found
    @Test
    void testCreateOrderMedicineNotFound() {

        Order order = createOrder();

        mockUserService(createUser());

        when(restTemplate.getForObject(
            MEDICINE_URL,
            MedicineResponse.class
        )).thenReturn(null);

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> orderService.createOrder(order, "Bearer token"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    // 6. Test invalid quantity
    @Test
    void testCreateOrderInvalidQuantity() {

        Order order = createOrder();
        order.setQuantity(0);

        mockUserService(createUser());

        when(restTemplate.getForObject(
            MEDICINE_URL,
            MedicineResponse.class
        )).thenReturn(createMedicine());

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> orderService.createOrder(order, "Bearer token"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(orderRepository, never()).save(any());
    }

    // 7. Test insufficient stock
    @Test
    void testCreateOrderInsufficientStock() {

        Order order = createOrder();
        order.setQuantity(150);

        mockUserService(createUser());

        when(restTemplate.getForObject(
            MEDICINE_URL,
            MedicineResponse.class
        )).thenReturn(createMedicine());

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> orderService.createOrder(order, "Bearer token"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(restTemplate, never()).put(anyString(), isNull());
        verify(orderRepository, never()).save(any());
    }

    // 8. Test stock update failure
    @Test
    void testCreateOrderStockUpdateFailure() {

        Order order = createOrder();

        mockUserService(createUser());

        when(restTemplate.getForObject(
            MEDICINE_URL,
            MedicineResponse.class
        )).thenReturn(createMedicine());

        doThrow(new RestClientException("Stock update failed"))
            .when(restTemplate).put(
                contains("/reduce-stock?quantity=2"),
                isNull()
            );

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> orderService.createOrder(order, "Bearer token"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE,
            exception.getStatusCode());

        verify(orderRepository, never()).save(any());
    }

    // 9. Test getting all orders
    @Test
    void testGetAllOrders() {

        List<Order> orders = Arrays.asList(createOrder(), createOrder());

        when(orderRepository.findAll()).thenReturn(orders);

        List<Order> result = orderService.getAllOrders();

        assertEquals(2, result.size());

        verify(orderRepository).findAll();
    }

    // 10. Test getting order by ID
    @Test
    void testGetOrderById() {

        Order order = createOrder();

        when(orderRepository.findById(1L))
            .thenReturn(Optional.of(order));

        Order result = orderService.getOrderById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getMedicineId());
    }

    // 11. Test order not found
    @Test
    void testGetOrderByIdNotFound() {

        when(orderRepository.findById(10L))
            .thenReturn(Optional.empty());

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> orderService.getOrderById(10L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    // 12. Test getting logged-in user's orders
    @Test
    void testGetMyOrders() {

        mockUserService(createUser());

        List<Order> orders = Arrays.asList(createOrder());

        when(orderRepository.findByUserId(10L))
            .thenReturn(orders);

        List<Order> result =
            orderService.getMyOrders("Bearer test-token");

        assertEquals(1, result.size());

        verify(orderRepository).findByUserId(10L);
    }

    // 13. Test deleting order
    @Test
    void testDeleteOrder() {

        when(orderRepository.existsById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> orderService.deleteOrder(1L));

        verify(orderRepository).deleteById(1L);
    }

    // 14. Test deleting nonexistent order
    @Test
    void testDeleteOrderNotFound() {

        when(orderRepository.existsById(10L)).thenReturn(false);

        ResponseStatusException exception =
            assertThrows(ResponseStatusException.class,
                () -> orderService.deleteOrder(10L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(orderRepository, never()).deleteById(anyLong());
    }
}
