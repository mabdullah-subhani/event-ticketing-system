package com.demoproject.authservice.entity;

import java.util.Arrays;

public enum Role {
    EVENT_CREATOR,
    TICKET_CONSUMER,
    ADMIN;

    public static Role fromStringIgnoreCase(String value) {
        return Arrays.stream(Role.values())
                .filter(role -> role.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid role: " + value));
    }
}
