package com.enterprise.inventory.unit;

import com.enterprise.inventory.domain.event.ProductCreatedEvent;
import com.enterprise.inventory.domain.event.ProductDeletedEvent;
import com.enterprise.inventory.domain.event.StockAlertEvent;
import com.enterprise.inventory.infrastructure.messaging.EventSerializer;
import com.enterprise.inventory.infrastructure.messaging.KafkaEventPublisher;

import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link KafkaEventPublisher}.
 * <p>
 * Verifies that events are serialized and dispatched to the correct Kafka
 * channels, and that stock alerts are additionally sent to the dedicated
 * stock-alerts channel.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
class KafkaEventPublisherTest {

    @Mock
    private Emitter<String> productEventsEmitter;

    @Mock
    private Emitter<String> stockAlertsEmitter;

    @Mock
    private EventSerializer serializer;

    @InjectMocks
    private KafkaEventPublisher publisher;

    private ProductCreatedEvent productCreatedEvent;
    private StockAlertEvent stockAlertEvent;
    private ProductDeletedEvent productDeletedEvent;

    @BeforeEach
    void setUp() {
        productCreatedEvent = new ProductCreatedEvent(
                1L, "Widget", "WDG-001", new BigDecimal("29.99"), 100);

        stockAlertEvent = new StockAlertEvent(
                2L, "Gadget", "GDG-002", 3, 10);

        productDeletedEvent = new ProductDeletedEvent(
                3L, "OldItem", "OLD-003");
    }

    @Test
    @DisplayName("Should publish ProductCreatedEvent to product-events channel only")
    void publishProductCreatedEvent_sendsToProductEventsOnly() {
        when(serializer.serialize(productCreatedEvent)).thenReturn("{\"eventType\":\"ProductCreated\"}");

        publisher.publish(productCreatedEvent);

        verify(productEventsEmitter, times(1)).send(anyString());
        verify(stockAlertsEmitter, never()).send(anyString());
    }

    @Test
    @DisplayName("Should publish StockAlertEvent to both product-events and stock-alerts channels")
    void publishStockAlertEvent_sendsToBothChannels() {
        when(serializer.serialize(stockAlertEvent)).thenReturn("{\"eventType\":\"StockAlert\"}");

        publisher.publish(stockAlertEvent);

        verify(productEventsEmitter, times(1)).send(anyString());
        verify(stockAlertsEmitter, times(1)).send(anyString());
    }

    @Test
    @DisplayName("Should publish ProductDeletedEvent to product-events channel only")
    void publishProductDeletedEvent_sendsToProductEventsOnly() {
        when(serializer.serialize(productDeletedEvent)).thenReturn("{\"eventType\":\"ProductDeleted\"}");

        publisher.publish(productDeletedEvent);

        verify(productEventsEmitter, times(1)).send(anyString());
        verify(stockAlertsEmitter, never()).send(anyString());
    }

    @Test
    @DisplayName("Should propagate exception when serialization fails")
    void publish_serializationFails_throwsRuntimeException() {
        when(serializer.serialize(productCreatedEvent))
                .thenThrow(new IllegalArgumentException("Serialization error"));

        assertThrows(RuntimeException.class, () -> publisher.publish(productCreatedEvent));
        verify(productEventsEmitter, never()).send(anyString());
    }

    @Test
    @DisplayName("Should propagate exception when emitter fails")
    void publish_emitterFails_throwsRuntimeException() {
        when(serializer.serialize(productCreatedEvent)).thenReturn("{\"json\":true}");
        doThrow(new RuntimeException("Kafka unavailable"))
                .when(productEventsEmitter).send(anyString());

        assertThrows(RuntimeException.class, () -> publisher.publish(productCreatedEvent));
    }
}
