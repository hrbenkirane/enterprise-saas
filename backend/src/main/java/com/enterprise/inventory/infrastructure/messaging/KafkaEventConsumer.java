package com.enterprise.inventory.infrastructure.messaging;

import com.enterprise.inventory.domain.event.DomainEvent;
import com.enterprise.inventory.domain.event.StockAlertEvent;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Incoming;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Kafka consumer that listens on the {@code product-events-in} and
 * {@code stock-alerts-in} channels and delegates processing to the
 * {@link NotificationService}.
 * <p>
 * Incoming messages are deserialized from JSON using the
 * {@link EventSerializer} and then dispatched to the appropriate handler.
 * </p>
 */
@ApplicationScoped
public class KafkaEventConsumer {

    private static final Logger LOG = Logger.getLogger(KafkaEventConsumer.class.getName());

    @Inject
    EventSerializer serializer;

    @Inject
    NotificationService notificationService;

    /**
     * Consumes messages from the general product events topic.
     * <p>
     * Every incoming message is deserialized and forwarded to the
     * {@link NotificationService} for audit logging and notification dispatch.
     * </p>
     *
     * @param message the raw JSON payload from Kafka
     */
    @Incoming("product-events-in")
    public void consumeProductEvent(String message) {
        try {
            DomainEvent event = serializer.deserialize(message);
            LOG.log(Level.INFO, "Consumed product event: {0} (id={1})",
                    new Object[]{event.getEventType(), event.getId()});
            notificationService.processEvent(event);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error processing product event message", e);
        }
    }

    /**
     * Consumes messages from the dedicated stock-alerts topic.
     * <p>
     * Only {@link StockAlertEvent} messages are expected here. They are passed
     * to the {@link NotificationService} for immediate alerting.
     * </p>
     *
     * @param message the raw JSON payload from Kafka
     */
    @Incoming("stock-alerts-in")
    public void consumeStockAlert(String message) {
        try {
            DomainEvent event = serializer.deserialize(message);
            if (event instanceof StockAlertEvent stockAlert) {
                LOG.log(Level.WARNING,
                        "Stock alert received - Product: {0}, Quantity: {1}, Threshold: {2}",
                        new Object[]{stockAlert.getProductName(),
                                stockAlert.getCurrentQuantity(),
                                stockAlert.getThreshold()});
                notificationService.processStockAlert(stockAlert);
            } else {
                LOG.log(Level.WARNING,
                        "Unexpected event type on stock-alerts topic: {0}",
                        event.getEventType());
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error processing stock alert message", e);
        }
    }
}
