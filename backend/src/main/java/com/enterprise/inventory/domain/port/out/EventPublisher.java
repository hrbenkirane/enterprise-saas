package com.enterprise.inventory.domain.port.out;

import com.enterprise.inventory.domain.event.DomainEvent;

/**
 * Outbound port for publishing domain events to an external messaging
 * infrastructure.
 * <p>
 * Implementations of this interface live in the infrastructure layer and are
 * injected into domain services or use-case implementations via CDI. This
 * keeps the domain layer free from any messaging-technology dependency
 * (hexagonal architecture).
 * </p>
 */
public interface EventPublisher {

    /**
     * Publishes a domain event to the messaging system.
     *
     * @param event the domain event to publish; must not be {@code null}
     */
    void publish(DomainEvent event);
}
