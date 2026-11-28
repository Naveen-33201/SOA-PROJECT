package com.klu.dto;

import java.util.List;

public class OrderTrackingResponse {

    private final Long orderId;
    private final String currentStatus;
    private final List<OrderTrackingEntryResponse> history;

    public OrderTrackingResponse(
            Long orderId,
            String currentStatus,
            List<OrderTrackingEntryResponse> history) {
        this.orderId = orderId;
        this.currentStatus = currentStatus;
        this.history = history;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public List<OrderTrackingEntryResponse> getHistory() {
        return history;
    }
}
