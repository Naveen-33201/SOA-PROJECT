
package com.klu.controller;

import com.klu.entity.Order;
import com.klu.dto.OrderTrackingResponse;
import com.klu.dto.OrderTrackingEntryResponse;
import com.klu.service.OrderService;
import com.klu.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private JwtUtil jwtutil;
    private Order createOrder() {
        Order order = new Order();
        order.setId(1L);
        order.setUserId(10L);
        order.setMedicineId(1L);
        order.setQuantity(2);
        order.setTotalPrice(50.0);
        order.setStatus("PLACED");
        return order;
    }

    // 1. Test create order API
    @Test
    void testCreateOrder() throws Exception {

        Order order = createOrder();

        when(orderService.createOrder(any(Order.class), eq("Bearer test-token")))
                .thenReturn(order);

        mockMvc.perform(post("/orders")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(order)))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PLACED"));

        verify(orderService).createOrder(any(Order.class), eq("Bearer test-token"));
    }

    // 2. Test get my orders API
    @Test
    void testGetMyOrders() throws Exception {

        List<Order> orders = Arrays.asList(createOrder());

        when(orderService.getMyOrders("Bearer test-token"))
                .thenReturn(orders);

        mockMvc.perform(get("/orders/my-orders")
                .header("Authorization", "Bearer test-token"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("PLACED"));
    }

    // 3. Test get all orders API
    @Test
    void testGetAllOrders() throws Exception {

        List<Order> orders = Arrays.asList(createOrder());

        when(orderService.getAllOrders()).thenReturn(orders);

        mockMvc.perform(get("/orders"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    // 4. Test get order by ID API
    @Test
    void testGetOrderById() throws Exception {

        Order order = createOrder();

        when(orderService.getOrderById(1L)).thenReturn(order);

        mockMvc.perform(get("/orders/1"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.medicineId").value(1));
    }

    @Test
    void testUpdateOrderStatus() throws Exception {
        Order updated = createOrder();
        updated.setStatus("CONFIRMED");
        Authentication pharmacy = authentication("PHARMACY");
        when(orderService.updateStatus(eq(1L), eq("CONFIRMED"), any(Authentication.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/orders/1/status")
                .principal(pharmacy)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"CONFIRMED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void testGetOrderTracking() throws Exception {
        Authentication customer = authentication("CUSTOMER");
        OrderTrackingResponse tracking = new OrderTrackingResponse(
                1L,
                "PLACED",
                List.of(new OrderTrackingEntryResponse("PLACED", null))
        );
        when(orderService.getTracking(eq(1L), eq("Bearer token"), any(Authentication.class)))
                .thenReturn(tracking);

        mockMvc.perform(get("/orders/1/tracking")
                .principal(customer)
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(1))
                .andExpect(jsonPath("$.currentStatus").value("PLACED"))
                .andExpect(jsonPath("$.history[0].status").value("PLACED"));
    }

    // 5. Test delete order API
    @Test
    void testDeleteOrder() throws Exception {

        doNothing().when(orderService).deleteOrder(1L);

        mockMvc.perform(delete("/orders/1"))

                .andExpect(status().isOk())
                .andExpect(content().string("Order deleted successfully"));

        verify(orderService).deleteOrder(1L);
    }

    private Authentication authentication(String role) {
        return new UsernamePasswordAuthenticationToken(
                "user@example.com",
                null,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
        );
    }
}
