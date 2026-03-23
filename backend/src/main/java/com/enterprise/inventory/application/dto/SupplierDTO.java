package com.enterprise.inventory.application.dto;

public record SupplierDTO(
        Long id,
        String companyName,
        String contactName,
        String email,
        String phone,
        String address,
        int productCount
) {}
