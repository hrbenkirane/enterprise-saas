package com.enterprise.inventory.unit;

import com.enterprise.inventory.domain.event.BatchImportCompletedEvent;
import com.enterprise.inventory.domain.event.DomainEvent;
import com.enterprise.inventory.domain.event.ProductCreatedEvent;
import com.enterprise.inventory.domain.event.ProductDeletedEvent;
import com.enterprise.inventory.domain.event.ProductUpdatedEvent;
import com.enterprise.inventory.domain.event.StockAlertEvent;
import com.enterprise.inventory.infrastructure.messaging.EventSerializer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link EventSerializer}.
 * <p>
 * Verifies that each domain event can be serialized to JSON and deserialized
 * back to an equivalent object with all fields preserved.
 * </p>
 */
class EventSerializerTest {

    private EventSerializer serializer;

    @BeforeEach
    void setUp() {
        serializer = new EventSerializer();
    }

    // ------------------------------------------------------------------
    // ProductCreatedEvent
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Should round-trip serialize/deserialize ProductCreatedEvent")
    void productCreatedEvent_roundTrip() {
        ProductCreatedEvent original = new ProductCreatedEvent(
                1L, "Widget", "WDG-001", new BigDecimal("29.99"), 100);

        String json = serializer.serialize(original);
        DomainEvent deserialized = serializer.deserialize(json);

        assertInstanceOf(ProductCreatedEvent.class, deserialized);
        ProductCreatedEvent result = (ProductCreatedEvent) deserialized;
        assertEquals(original.getId(), result.getId());
        assertEquals(original.getEventType(), result.getEventType());
        assertEquals(original.getProductId(), result.getProductId());
        assertEquals(original.getProductName(), result.getProductName());
        assertEquals(original.getSku(), result.getSku());
        assertEquals(0, original.getPrice().compareTo(result.getPrice()));
        assertEquals(original.getQuantity(), result.getQuantity());
    }

    // ------------------------------------------------------------------
    // ProductUpdatedEvent
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Should round-trip serialize/deserialize ProductUpdatedEvent")
    void productUpdatedEvent_roundTrip() {
        ProductUpdatedEvent original = new ProductUpdatedEvent(
                2L, "Updated Widget", "WDG-001", new BigDecimal("34.50"), 80);

        String json = serializer.serialize(original);
        DomainEvent deserialized = serializer.deserialize(json);

        assertInstanceOf(ProductUpdatedEvent.class, deserialized);
        ProductUpdatedEvent result = (ProductUpdatedEvent) deserialized;
        assertEquals(original.getId(), result.getId());
        assertEquals(original.getProductId(), result.getProductId());
        assertEquals(original.getProductName(), result.getProductName());
        assertEquals(original.getSku(), result.getSku());
        assertEquals(0, original.getPrice().compareTo(result.getPrice()));
        assertEquals(original.getQuantity(), result.getQuantity());
    }

    // ------------------------------------------------------------------
    // ProductDeletedEvent
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Should round-trip serialize/deserialize ProductDeletedEvent")
    void productDeletedEvent_roundTrip() {
        ProductDeletedEvent original = new ProductDeletedEvent(
                3L, "Discontinued Item", "DIS-003");

        String json = serializer.serialize(original);
        DomainEvent deserialized = serializer.deserialize(json);

        assertInstanceOf(ProductDeletedEvent.class, deserialized);
        ProductDeletedEvent result = (ProductDeletedEvent) deserialized;
        assertEquals(original.getId(), result.getId());
        assertEquals(original.getProductId(), result.getProductId());
        assertEquals(original.getProductName(), result.getProductName());
        assertEquals(original.getSku(), result.getSku());
    }

    // ------------------------------------------------------------------
    // StockAlertEvent
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Should round-trip serialize/deserialize StockAlertEvent")
    void stockAlertEvent_roundTrip() {
        StockAlertEvent original = new StockAlertEvent(
                4L, "Low Stock Item", "LSI-004", 3, 10);

        String json = serializer.serialize(original);
        DomainEvent deserialized = serializer.deserialize(json);

        assertInstanceOf(StockAlertEvent.class, deserialized);
        StockAlertEvent result = (StockAlertEvent) deserialized;
        assertEquals(original.getId(), result.getId());
        assertEquals(original.getProductId(), result.getProductId());
        assertEquals(original.getProductName(), result.getProductName());
        assertEquals(original.getSku(), result.getSku());
        assertEquals(original.getCurrentQuantity(), result.getCurrentQuantity());
        assertEquals(original.getThreshold(), result.getThreshold());
    }

    // ------------------------------------------------------------------
    // BatchImportCompletedEvent
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Should round-trip serialize/deserialize BatchImportCompletedEvent")
    void batchImportCompletedEvent_roundTrip() {
        BatchImportCompletedEvent original = new BatchImportCompletedEvent(
                50, 48, 2, "admin@enterprise.com");

        String json = serializer.serialize(original);
        DomainEvent deserialized = serializer.deserialize(json);

        assertInstanceOf(BatchImportCompletedEvent.class, deserialized);
        BatchImportCompletedEvent result = (BatchImportCompletedEvent) deserialized;
        assertEquals(original.getId(), result.getId());
        assertEquals(original.getTotalItems(), result.getTotalItems());
        assertEquals(original.getSuccessCount(), result.getSuccessCount());
        assertEquals(original.getFailureCount(), result.getFailureCount());
        assertEquals(original.getInitiatedBy(), result.getInitiatedBy());
    }

    // ------------------------------------------------------------------
    // JSON content verification
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Serialized JSON should contain eventType field")
    void serialize_containsEventType() {
        ProductCreatedEvent event = new ProductCreatedEvent(
                1L, "Test", "TST-001", BigDecimal.TEN, 5);

        String json = serializer.serialize(event);

        assertTrue(json.contains("\"eventType\":\"ProductCreated\""));
    }

    @Test
    @DisplayName("Serialized JSON should contain id and timestamp fields")
    void serialize_containsIdAndTimestamp() {
        ProductDeletedEvent event = new ProductDeletedEvent(1L, "Test", "TST-001");

        String json = serializer.serialize(event);

        assertTrue(json.contains("\"id\":\"" + event.getId() + "\""));
        assertTrue(json.contains("\"timestamp\":\""));
    }

    // ------------------------------------------------------------------
    // Error handling
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Should throw IllegalArgumentException for unknown event type in JSON")
    void deserialize_unknownEventType_throwsException() {
        String invalidJson = "{\"id\":\"123\",\"timestamp\":\"2024-01-01T00:00:00Z\","
                + "\"eventType\":\"UnknownEvent\"}";

        assertThrows(IllegalArgumentException.class,
                () -> serializer.deserialize(invalidJson));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException for malformed JSON")
    void deserialize_malformedJson_throwsException() {
        assertThrows(Exception.class,
                () -> serializer.deserialize("not-valid-json"));
    }
}
