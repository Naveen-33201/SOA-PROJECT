package com.klu.dto;

import java.time.Instant;

public class OrderTrackingEntryResponse {

    private final String status;
    private final Instant changedAt;

    public OrderTrackingEntryResponse(String status, Instant changedAt) {
        this.status = status;
        this.changedAt = changedAt;
    }

    public String getStatus() {
        return status;
    }

    public Instant getChangedAt() {
        return changedAt;
    }
}
