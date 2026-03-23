package com.enterprise.inventory.infrastructure.messaging;

import com.enterprise.inventory.domain.event.BatchImportCompletedEvent;
import com.enterprise.inventory.domain.event.DomainEvent;
import com.enterprise.inventory.domain.event.ProductCreatedEvent;
import com.enterprise.inventory.domain.event.ProductDeletedEvent;
import com.enterprise.inventory.domain.event.ProductUpdatedEvent;
import com.enterprise.inventory.domain.event.StockAlertEvent;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonReader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles JSON serialization and deserialization of {@link DomainEvent}
 * instances for Kafka transport.
 * <p>
 * Uses Jakarta JSON-P (JSON Processing), which is available out of the box on
 * Open Liberty with the {@code jsonp-2.1} feature.
 * </p>
 */
@ApplicationScoped
public class EventSerializer {

    private static final Logger LOG = Logger.getLogger(EventSerializer.class.getName());

    /**
     * Serializes any {@link DomainEvent} subclass into a JSON string suitable
     * for Kafka message values.
     *
     * @param event the domain event to serialize
     * @return a JSON string representation
     * @throws IllegalArgumentException if the event type is not supported
     */
    public String serialize(DomainEvent event) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("id", event.getId())
                .add("timestamp", event.getTimestamp().toString())
                .add("eventType", event.getEventType());

        if (event instanceof ProductCreatedEvent e) {
            builder.add("productId", e.getProductId())
                   .add("productName", e.getProductName())
                   .add("sku", e.getSku())
                   .add("price", e.getPrice())
                   .add("quantity", e.getQuantity());

        } else if (event instanceof ProductUpdatedEvent e) {
            builder.add("productId", e.getProductId())
                   .add("productName", e.getProductName())
                   .add("sku", e.getSku())
                   .add("price", e.getPrice())
                   .add("quantity", e.getQuantity());

        } else if (event instanceof ProductDeletedEvent e) {
            builder.add("productId", e.getProductId())
                   .add("productName", e.getProductName())
                   .add("sku", e.getSku());

        } else if (event instanceof StockAlertEvent e) {
            builder.add("productId", e.getProductId())
                   .add("productName", e.getProductName())
                   .add("sku", e.getSku())
                   .add("currentQuantity", e.getCurrentQuantity())
                   .add("threshold", e.getThreshold());

        } else if (event instanceof BatchImportCompletedEvent e) {
            builder.add("totalItems", e.getTotalItems())
                   .add("successCount", e.getSuccessCount())
                   .add("failureCount", e.getFailureCount())
                   .add("initiatedBy", e.getInitiatedBy());

        } else {
            throw new IllegalArgumentException(
                    "Unsupported event type: " + event.getClass().getName());
        }

        return builder.build().toString();
    }

    /**
     * Deserializes a JSON string back into the appropriate {@link DomainEvent}
     * subclass.
     *
     * @param json the JSON string previously produced by {@link #serialize}
     * @return the reconstituted domain event
     * @throws IllegalArgumentException if the {@code eventType} field is
     *                                  unknown or the JSON is malformed
     */
    public DomainEvent deserialize(String json) {
        try (JsonReader reader = Json.createReader(new StringReader(json))) {
            JsonObject obj = reader.readObject();
            String eventType = obj.getString("eventType");
            String id = obj.getString("id");
            Instant timestamp = Instant.parse(obj.getString("timestamp"));

            return switch (eventType) {
                case ProductCreatedEvent.TYPE -> new ProductCreatedEvent(
                        id, timestamp,
                        obj.getJsonNumber("productId").longValue(),
                        obj.getString("productName"),
                        obj.getString("sku"),
                        obj.getJsonNumber("price").bigDecimalValue(),
                        obj.getInt("quantity"));

                case ProductUpdatedEvent.TYPE -> new ProductUpdatedEvent(
                        id, timestamp,
                        obj.getJsonNumber("productId").longValue(),
                        obj.getString("productName"),
                        obj.getString("sku"),
                        obj.getJsonNumber("price").bigDecimalValue(),
                        obj.getInt("quantity"));

                case ProductDeletedEvent.TYPE -> new ProductDeletedEvent(
                        id, timestamp,
                        obj.getJsonNumber("productId").longValue(),
                        obj.getString("productName"),
                        obj.getString("sku"));

                case StockAlertEvent.TYPE -> new StockAlertEvent(
                        id, timestamp,
                        obj.getJsonNumber("productId").longValue(),
                        obj.getString("productName"),
                        obj.getString("sku"),
                        obj.getInt("currentQuantity"),
                        obj.getInt("threshold"));

                case BatchImportCompletedEvent.TYPE -> new BatchImportCompletedEvent(
                        id, timestamp,
                        obj.getInt("totalItems"),
                        obj.getInt("successCount"),
                        obj.getInt("failureCount"),
                        obj.getString("initiatedBy"));

                default -> throw new IllegalArgumentException(
                        "Unknown event type: " + eventType);
            };
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Failed to deserialize event from JSON", e);
            throw new IllegalArgumentException("Malformed event JSON: " + e.getMessage(), e);
        }
    }
}
