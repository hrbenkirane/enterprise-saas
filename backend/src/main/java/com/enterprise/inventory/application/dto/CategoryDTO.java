package com.enterprise.inventory.application.dto;

public record CategoryDTO(
        Long id,
        String name,
        String description,
        int productCount
) {}
