package com.enterprise.inventory.unit;

import com.enterprise.inventory.domain.model.Product;
import com.enterprise.inventory.domain.service.ProductDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductDomainServiceTest {

    private ProductDomainService service;

    @BeforeEach
    void setUp() {
        service = new ProductDomainService();
    }

    @Test
    void validateProduct_shouldReturnNoErrors_forValidProduct() {
        Product product = new Product("Mouse", "desc", "ELEC-001", new BigDecimal("29.99"), 100);

        List<String> errors = service.validateProduct(product);

        assertTrue(errors.isEmpty());
    }

    @Test
    void validateProduct_shouldReturnError_whenNameIsBlank() {
        Product product = new Product("", "desc", "ELEC-001", new BigDecimal("29.99"), 100);

        List<String> errors = service.validateProduct(product);

        assertTrue(errors.stream().anyMatch(e -> e.contains("name")));
    }

    @Test
    void validateProduct_shouldReturnError_whenSkuIsNull() {
        Product product = new Product("Mouse", "desc", null, new BigDecimal("29.99"), 100);

        List<String> errors = service.validateProduct(product);

        assertTrue(errors.stream().anyMatch(e -> e.contains("SKU")));
    }

    @Test
    void validateProduct_shouldReturnError_whenSkuHasInvalidChars() {
        Product product = new Product("Mouse", "desc", "SKU @#$", new BigDecimal("29.99"), 100);

        List<String> errors = service.validateProduct(product);

        assertTrue(errors.stream().anyMatch(e -> e.contains("alphanumeric")));
    }

    @Test
    void validateProduct_shouldReturnError_whenPriceIsZero() {
        Product product = new Product("Mouse", "desc", "ELEC-001", BigDecimal.ZERO, 100);

        List<String> errors = service.validateProduct(product);

        assertTrue(errors.stream().anyMatch(e -> e.contains("greater than zero")));
    }

    @Test
    void validateProduct_shouldReturnError_whenPriceExceedsMax() {
        Product product = new Product("Mouse", "desc", "ELEC-001", new BigDecimal("9999999.99"), 100);

        List<String> errors = service.validateProduct(product);

        assertTrue(errors.stream().anyMatch(e -> e.contains("must not exceed")));
    }

    @Test
    void validateProduct_shouldReturnError_whenQuantityIsNegative() {
        Product product = new Product("Mouse", "desc", "ELEC-001", new BigDecimal("29.99"), -1);

        List<String> errors = service.validateProduct(product);

        assertTrue(errors.stream().anyMatch(e -> e.contains("negative")));
    }

    @Test
    void isLowStock_shouldReturnTrue_whenQuantityBelowThreshold() {
        Product product = new Product("Mouse", "desc", "ELEC-001", new BigDecimal("29.99"), 5);

        assertTrue(service.isLowStock(product));
    }

    @Test
    void isLowStock_shouldReturnFalse_whenQuantityAboveThreshold() {
        Product product = new Product("Mouse", "desc", "ELEC-001", new BigDecimal("29.99"), 50);

        assertFalse(service.isLowStock(product));
    }

    @Test
    void isOutOfStock_shouldReturnTrue_whenQuantityIsZero() {
        Product product = new Product("Mouse", "desc", "ELEC-001", new BigDecimal("29.99"), 0);

        assertTrue(service.isOutOfStock(product));
    }

    @Test
    void calculateInventoryValue_shouldReturnCorrectValue() {
        Product product = new Product("Mouse", "desc", "ELEC-001", new BigDecimal("29.99"), 10);

        BigDecimal value = service.calculateInventoryValue(product);

        assertEquals(new BigDecimal("299.90"), value);
    }

    @Test
    void calculateTotalInventoryValue_shouldSumAllProducts() {
        Product p1 = new Product("Mouse", "desc", "SKU-001", new BigDecimal("10.00"), 5);
        Product p2 = new Product("Keyboard", "desc", "SKU-002", new BigDecimal("20.00"), 3);

        BigDecimal total = service.calculateTotalInventoryValue(List.of(p1, p2));

        assertEquals(new BigDecimal("110.00"), total);
    }
}
