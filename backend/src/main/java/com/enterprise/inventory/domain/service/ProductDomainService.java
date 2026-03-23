package com.enterprise.inventory.domain.service;

import com.enterprise.inventory.domain.model.Product;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ProductDomainService {

    private static final int LOW_STOCK_THRESHOLD = 10;
    private static final BigDecimal MAX_PRICE = new BigDecimal("999999.99");

    public List<String> validateProduct(Product product) {
        List<String> errors = new ArrayList<>();

        if (product.getName() == null || product.getName().isBlank()) {
            errors.add("Product name is required");
        }

        if (product.getSku() == null || product.getSku().isBlank()) {
            errors.add("SKU is required");
        } else if (!product.getSku().matches("^[A-Za-z0-9\\-]+$")) {
            errors.add("SKU must contain only alphanumeric characters and hyphens");
        }

        if (product.getPrice() == null) {
            errors.add("Price is required");
        } else if (product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Price must be greater than zero");
        } else if (product.getPrice().compareTo(MAX_PRICE) > 0) {
            errors.add("Price must not exceed " + MAX_PRICE);
        }

        if (product.getQuantity() < 0) {
            errors.add("Quantity cannot be negative");
        }

        return errors;
    }

    public boolean isLowStock(Product product) {
        return product.getQuantity() < LOW_STOCK_THRESHOLD;
    }

    public boolean isOutOfStock(Product product) {
        return product.getQuantity() == 0;
    }

    public BigDecimal calculateInventoryValue(Product product) {
        return product.getPrice().multiply(BigDecimal.valueOf(product.getQuantity()));
    }

    public BigDecimal calculateTotalInventoryValue(List<Product> products) {
        return products.stream()
                .map(this::calculateInventoryValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
