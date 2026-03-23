package com.enterprise.inventory.domain.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Base class for all domain events in the inventory bounded context.
 * <p>
 * Every domain event carries a unique identifier, a timestamp indicating when
 * the event occurred, and a human-readable event type used for routing and
 * deserialization.
 * </p>
 */
public abstract class DomainEvent {

    private final String id;
    private final Instant timestamp;
    private final String eventType;

    /**
     * Constructs a new domain event with an auto-generated UUID and the current
     * timestamp.
     *
     * @param eventType a short, descriptive label for this event
     *                  (e.g. {@code "ProductCreated"})
     */
    protected DomainEvent(String eventType) {
        this.id = UUID.randomUUID().toString();
        this.timestamp = Instant.now();
        this.eventType = eventType;
    }

    /**
     * Constructs a domain event with all fields specified explicitly.
     * Useful for rehydration from a serialized form.
     *
     * @param id        the unique event identifier
     * @param timestamp the moment the event was produced
     * @param eventType a short, descriptive label for this event
     */
    protected DomainEvent(String id, Instant timestamp, String eventType) {
        this.id = id;
        this.timestamp = timestamp;
        this.eventType = eventType;
    }

    /** Returns the unique identifier of this event. */
    public String getId() {
        return id;
    }

    /** Returns the instant at which this event was created. */
    public Instant getTimestamp() {
        return timestamp;
    }

    /** Returns the descriptive type label of this event. */
    public String getEventType() {
        return eventType;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName()
                + "{id='" + id + '\''
                + ", timestamp=" + timestamp
                + ", eventType='" + eventType + '\''
                + '}';
    }
}
