package com.enterprise.inventory.unit;

import com.enterprise.inventory.domain.event.StockAlertEvent;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link StockAlertEvent}.
 */
class StockAlertEventTest {

    @Test
    @DisplayName("Should create StockAlertEvent with correct field values")
    void constructor_setsFieldsCorrectly() {
        StockAlertEvent event = new StockAlertEvent(
                1L, "Widget", "WDG-001", 3, 10);

        assertEquals(1L, event.getProductId());
        assertEquals("Widget", event.getProductName());
        assertEquals("WDG-001", event.getSku());
        assertEquals(3, event.getCurrentQuantity());
        assertEquals(10, event.getThreshold());
        assertEquals(StockAlertEvent.TYPE, event.getEventType());
        assertNotNull(event.getId());
        assertNotNull(event.getTimestamp());
    }

    @Test
    @DisplayName("Should report out-of-stock when quantity is zero")
    void isOutOfStock_quantityZero_returnsTrue() {
        StockAlertEvent event = new StockAlertEvent(
                1L, "Widget", "WDG-001", 0, 10);

        assertTrue(event.isOutOfStock());
    }

    @Test
    @DisplayName("Should report not out-of-stock when quantity is above zero")
    void isOutOfStock_quantityAboveZero_returnsFalse() {
        StockAlertEvent event = new StockAlertEvent(
                1L, "Widget", "WDG-001", 5, 10);

        assertFalse(event.isOutOfStock());
    }

    @Test
    @DisplayName("Event type constant should be 'StockAlert'")
    void typeConstant_isStockAlert() {
        assertEquals("StockAlert", StockAlertEvent.TYPE);
    }

    @Test
    @DisplayName("Auto-generated event ID should be a UUID string")
    void eventId_isUuidFormat() {
        StockAlertEvent event = new StockAlertEvent(
                1L, "Widget", "WDG-001", 3, 10);

        assertNotNull(event.getId());
        // UUID format: 8-4-4-4-12 hex characters
        assertTrue(event.getId().matches(
                "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"));
    }

    @Test
    @DisplayName("Timestamp should be close to now")
    void timestamp_isRecentInstant() {
        Instant before = Instant.now();
        StockAlertEvent event = new StockAlertEvent(
                1L, "Widget", "WDG-001", 3, 10);
        Instant after = Instant.now();

        assertFalse(event.getTimestamp().isBefore(before));
        assertFalse(event.getTimestamp().isAfter(after));
    }

    @Test
    @DisplayName("Rehydration constructor should preserve all fields")
    void rehydrationConstructor_preservesAllFields() {
        String id = "test-id-123";
        Instant timestamp = Instant.parse("2024-06-15T10:30:00Z");

        StockAlertEvent event = new StockAlertEvent(
                id, timestamp, 42L, "Gadget", "GDG-042", 2, 5);

        assertEquals(id, event.getId());
        assertEquals(timestamp, event.getTimestamp());
        assertEquals(42L, event.getProductId());
        assertEquals("Gadget", event.getProductName());
        assertEquals("GDG-042", event.getSku());
        assertEquals(2, event.getCurrentQuantity());
        assertEquals(5, event.getThreshold());
    }

    @Test
    @DisplayName("toString should contain meaningful information")
    void toString_containsProductInfo() {
        StockAlertEvent event = new StockAlertEvent(
                1L, "Widget", "WDG-001", 3, 10);

        String str = event.toString();
        assertTrue(str.contains("Widget"));
        assertTrue(str.contains("WDG-001"));
        assertTrue(str.contains("3"));
        assertTrue(str.contains("10"));
    }
}
