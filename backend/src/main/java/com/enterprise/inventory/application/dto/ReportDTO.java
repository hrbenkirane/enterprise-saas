package com.enterprise.inventory.application.dto;

import java.math.BigDecimal;

public final class ReportDTO {

    private ReportDTO() {}

    public record InventorySummary(
            long totalProducts,
            long totalCategories,
            long totalSuppliers,
            BigDecimal totalInventoryValue,
            long lowStockCount,
            long outOfStockCount
    ) {}

    public record LowStockItem(
            Long productId,
            String productName,
            String sku,
            int quantity,
            String categoryName,
            String supplierName
    ) {}

    public record CategoryDistribution(
            Long categoryId,
            String categoryName,
            long productCount,
            BigDecimal totalValue
    ) {}

    public record SupplierReport(
            Long supplierId,
            String companyName,
            long productCount,
            BigDecimal totalValue
    ) {}
}
