package com.enterprise.inventory.infrastructure.messaging;

import com.enterprise.inventory.domain.event.DomainEvent;
import com.enterprise.inventory.domain.event.StockAlertEvent;
import com.enterprise.inventory.domain.port.out.EventPublisher;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Infrastructure adapter that implements the {@link EventPublisher} outbound
 * port using MicroProfile Reactive Messaging backed by Apache Kafka.
 * <p>
 * Product lifecycle events are sent to the {@code product-events} channel,
 * while {@link StockAlertEvent}s are additionally routed to a dedicated
 * {@code stock-alerts} channel so that downstream consumers can subscribe
 * independently.
 * </p>
 */
@ApplicationScoped
public class KafkaEventPublisher implements EventPublisher {

    private static final Logger LOG = Logger.getLogger(KafkaEventPublisher.class.getName());

    @Inject
    @Channel("product-events")
    Emitter<String> productEventsEmitter;

    @Inject
    @Channel("stock-alerts")
    Emitter<String> stockAlertsEmitter;

    @Inject
    EventSerializer serializer;

    /**
     * {@inheritDoc}
     * <p>
     * Serializes the event to JSON and sends it to the appropriate Kafka
     * topic(s). Stock alert events are published to both the general
     * product-events topic and the dedicated stock-alerts topic.
     * </p>
     */
    @Override
    public void publish(DomainEvent event) {
        try {
            String json = serializer.serialize(event);

            productEventsEmitter.send(json);
            LOG.log(Level.INFO, "Published event to product-events: {0}", event.getEventType());

            if (event instanceof StockAlertEvent) {
                stockAlertsEmitter.send(json);
                LOG.log(Level.WARNING, "Stock alert published for product: {0}",
                        ((StockAlertEvent) event).getProductName());
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Failed to publish event: " + event.getEventType(), e);
            throw new RuntimeException("Event publishing failed for " + event.getEventType(), e);
        }
    }
}
