package com.klu.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klu.dto.CreatePaymentRequest;
import com.klu.dto.PaymentResponse;
import com.klu.service.PaymentService;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public PaymentResponse createPayment(
            @RequestBody CreatePaymentRequest request,
            @RequestHeader("Authorization") String token,
            Authentication authentication) {
        return paymentService.createPayment(request, token, authentication);
    }

    @GetMapping("/{id}")
    public PaymentResponse getPayment(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token,
            Authentication authentication) {
        return paymentService.getPayment(id, token, authentication);
    }

    @GetMapping("/my-payments")
    public List<PaymentResponse> getMyPayments(
            @RequestHeader("Authorization") String token,
            Authentication authentication) {
        return paymentService.getMyPayments(token, authentication);
    }
}
