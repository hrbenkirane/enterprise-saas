package com.enterprise.inventory.application.dto;

public record LoginResponse(
        String token,
        String username,
        String role,
        long expiresAt
) {}
