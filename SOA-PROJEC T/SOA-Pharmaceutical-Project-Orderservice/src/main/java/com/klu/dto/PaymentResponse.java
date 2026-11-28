package com.klu.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.klu.entity.PaymentMethod;
import com.klu.entity.Payment;
import com.klu.entity.PaymentStatus;

public class PaymentResponse {

    private final Long id;
    private final Long orderId;
    private final BigDecimal amount;
    private final PaymentMethod paymentMethod;
    private final PaymentStatus paymentStatus;
    private final String transactionId;
    private final Instant createdAt;

    public PaymentResponse(Payment payment) {
        this.id = payment.getId();
        this.orderId = payment.getOrderId();
        this.amount = payment.getAmount();
        this.paymentMethod = payment.getPaymentMethod();
        this.paymentStatus = payment.getPaymentStatus();
        this.transactionId = payment.getTransactionId();
        this.createdAt = payment.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
