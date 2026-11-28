package com.klu.entity;

import java.util.Arrays;

public enum OrderStatus {
    PLACED,
    CONFIRMED,
    PACKED,
    SHIPPED,
    OUT_FOR_DELIVERY,
    DELIVERED;

    public static OrderStatus fromValue(String value) {
        return Arrays.stream(values())
                .filter(status -> status.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unsupported order status. Allowed values: "
                                + Arrays.toString(values())
                ));
    }

    public OrderStatus next() {
        int nextIndex = ordinal() + 1;
        if (nextIndex >= values().length) {
            return null;
        }
        return values()[nextIndex];
    }
}
