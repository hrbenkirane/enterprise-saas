package com.enterprise.inventory.application.dto;

public record RegisterRequest(
        String username,
        String email,
        String password,
        String role
) {}
