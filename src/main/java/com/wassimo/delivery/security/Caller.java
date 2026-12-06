package com.wassimo.delivery.security;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

public record Caller(
        Long userId,
        List<String> roles,
        List<String> permissions,
        Long restaurantId
) {
    public static Caller from(HttpServletRequest request) {
        return (Caller) request.getAttribute(CallerFilter.ATTR);
    }

    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    public boolean hasPermission(String permission) {
        return permissions.contains(permission);
    }

    public boolean isAdmin() {
        return roles.contains("admin");
    }
}
