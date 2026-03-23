package com.enterprise.inventory.infrastructure.messaging;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * CDI producer that exposes Kafka-related configuration values to the
 * application.
 * <p>
 * MicroProfile Reactive Messaging reads its channel configuration directly
 * from {@code microprofile-config.properties}. This class complements that by
 * making commonly needed values (e.g. bootstrap servers, consumer group)
 * available as injectable beans for use in health checks, metrics, or custom
 * admin endpoints.
 * </p>
 */
@ApplicationScoped
public class KafkaConfig {

    private static final Logger LOG = Logger.getLogger(KafkaConfig.class.getName());

    @Inject
    @ConfigProperty(name = "mp.messaging.outgoing.product-events.bootstrap.servers",
                    defaultValue = "localhost:9092")
    String bootstrapServers;

    @Inject
    @ConfigProperty(name = "mp.messaging.incoming.product-events-in.group.id",
                    defaultValue = "inventory-service")
    String consumerGroupId;

    @Inject
    @ConfigProperty(name = "mp.messaging.outgoing.product-events.topic",
                    defaultValue = "product-events")
    String productEventsTopic;

    @Inject
    @ConfigProperty(name = "mp.messaging.outgoing.stock-alerts.topic",
                    defaultValue = "stock-alerts")
    String stockAlertsTopic;

    /**
     * Produces the Kafka bootstrap servers string for injection elsewhere in
     * the application.
     *
     * @return the comma-separated list of Kafka broker addresses
     */
    @Produces
    @KafkaProperty("bootstrapServers")
    public String bootstrapServers() {
        LOG.log(Level.FINE, "Kafka bootstrap servers: {0}", bootstrapServers);
        return bootstrapServers;
    }

    /**
     * Produces the consumer group identifier.
     *
     * @return the Kafka consumer group ID
     */
    @Produces
    @KafkaProperty("consumerGroupId")
    public String consumerGroupId() {
        return consumerGroupId;
    }

    /**
     * Produces the product-events topic name.
     *
     * @return the Kafka topic used for general product events
     */
    @Produces
    @KafkaProperty("productEventsTopic")
    public String productEventsTopic() {
        return productEventsTopic;
    }

    /**
     * Produces the stock-alerts topic name.
     *
     * @return the Kafka topic used for stock alert events
     */
    @Produces
    @KafkaProperty("stockAlertsTopic")
    public String stockAlertsTopic() {
        return stockAlertsTopic;
    }
}
