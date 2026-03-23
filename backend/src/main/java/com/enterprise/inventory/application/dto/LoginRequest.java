package com.enterprise.inventory.application.dto;

public record LoginRequest(
        String username,
        String password
) {}
