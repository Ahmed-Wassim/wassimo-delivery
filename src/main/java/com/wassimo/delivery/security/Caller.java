package com.wassimo.delivery.security;

import java.util.List;

public record Caller(
        Long userId,
        List<String> roles,
        List<String> permissions,
        Long restaurantId
) {
    public boolean hasRole(String role) {
        return roles.contains(role);
    }
}
