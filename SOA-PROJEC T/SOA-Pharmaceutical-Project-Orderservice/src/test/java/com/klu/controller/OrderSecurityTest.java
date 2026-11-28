package com.klu.controller;

import io.jsonwebtoken.Claims;
import com.klu.entity.Order;
import com.klu.security.JwtUtil;
import com.klu.service.OrderService;
import com.klu.service.PaymentService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@SpringBootTest
class OrderSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private PaymentService paymentService;

    @Test
    void customerCannotUpdateOrderStatus() throws Exception {
        Claims customerClaims = claims("CUSTOMER");
        when(jwtUtil.extractClaims("customer-token")).thenReturn(customerClaims);

        mockMvc.perform(put("/orders/44/status")
                .header("Authorization", "Bearer customer-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"CONFIRMED\"}"))
                .andExpect(status().isForbidden());

        verify(orderService, never()).updateStatus(anyLong(), anyString(), any());
    }

    @Test
    void pharmacyCanReachOrderStatusEndpoint() throws Exception {
        Claims pharmacyClaims = claims("PHARMACY");
        when(jwtUtil.extractClaims("pharmacy-token")).thenReturn(pharmacyClaims);
        Order order = new Order();
        order.setId(44L);
        order.setStatus("CONFIRMED");
        when(orderService.updateStatus(eq(44L), eq("CONFIRMED"), any()))
                .thenReturn(order);

        mockMvc.perform(put("/orders/44/status")
                .header("Authorization", "Bearer pharmacy-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"CONFIRMED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void pharmacyCannotReadPrivatePaymentEndpoint() throws Exception {
        Claims pharmacyClaims = claims("PHARMACY");
        when(jwtUtil.extractClaims("pharmacy-token")).thenReturn(pharmacyClaims);

        mockMvc.perform(get("/payments/7")
                .header("Authorization", "Bearer pharmacy-token"))
                .andExpect(status().isForbidden());

        verify(paymentService, never()).getPayment(anyLong(), anyString(), any());
    }

    private Claims claims(String role) {
        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn("user@example.com");
        when(claims.get("role", String.class)).thenReturn(role);
        return claims;
    }
}
