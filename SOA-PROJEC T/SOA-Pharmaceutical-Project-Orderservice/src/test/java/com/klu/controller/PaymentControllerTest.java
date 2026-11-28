package com.klu.controller;

import java.math.BigDecimal;
import java.util.List;

import com.klu.dto.CreatePaymentRequest;
import com.klu.dto.PaymentResponse;
import com.klu.entity.Order;
import com.klu.entity.Payment;
import com.klu.entity.PaymentMethod;
import com.klu.entity.PaymentStatus;
import com.klu.security.JwtUtil;
import com.klu.service.PaymentService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
@AutoConfigureMockMvc(addFilters = false)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PaymentService paymentService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @Test
    void createPaymentEndpointAcceptsOrderAndMethodOnly() throws Exception {
        CreatePaymentRequest request = new CreatePaymentRequest();
        request.setOrderId(44L);
        request.setPaymentMethod(PaymentMethod.UPI);
        PaymentResponse response = response(PaymentStatus.SUCCESS);
        when(paymentService.createPayment(
                any(CreatePaymentRequest.class),
                eq("Bearer token"),
                any(Authentication.class)
        )).thenReturn(response);

        mockMvc.perform(post("/payments")
                .principal(customer())
                .header("Authorization", "Bearer token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(44))
                .andExpect(jsonPath("$.amount").value(125.50))
                .andExpect(jsonPath("$.paymentStatus").value("SUCCESS"));
    }

    @Test
    void retrievePaymentEndpointReturnsPaymentDetails() throws Exception {
        when(paymentService.getPayment(eq(7L), eq("Bearer token"), any(Authentication.class)))
                .thenReturn(response(PaymentStatus.SUCCESS));

        mockMvc.perform(get("/payments/7")
                .principal(customer())
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.transactionId").value("DEMO-test"));
    }

    @Test
    void paymentHistoryEndpointReturnsCustomerPayments() throws Exception {
        when(paymentService.getMyPayments(eq("Bearer token"), any(Authentication.class)))
                .thenReturn(List.of(response(PaymentStatus.SUCCESS)));

        mockMvc.perform(get("/payments/my-payments")
                .principal(customer())
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].paymentStatus").value("SUCCESS"));
    }

    private PaymentResponse response(PaymentStatus status) {
        Order order = new Order();
        order.setId(44L);
        Payment payment = new Payment();
        payment.setId(7L);
        payment.setOrder(order);
        payment.setAmount(new BigDecimal("125.50"));
        payment.setPaymentMethod(PaymentMethod.UPI);
        payment.setPaymentStatus(status);
        payment.setTransactionId("DEMO-test");
        return new PaymentResponse(payment);
    }

    private Authentication customer() {
        return new UsernamePasswordAuthenticationToken(
                "customer@example.com",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
        );
    }
}
