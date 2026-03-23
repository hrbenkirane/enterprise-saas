package com.enterprise.inventory.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductDTO(
        Long id,
        String name,
        String description,
        String sku,
        BigDecimal price,
        int quantity,
        Long categoryId,
        String categoryName,
        Long supplierId,
        String supplierName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
