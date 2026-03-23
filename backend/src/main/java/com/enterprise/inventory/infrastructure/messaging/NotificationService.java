package com.enterprise.inventory.infrastructure.messaging;

import com.enterprise.inventory.domain.event.BatchImportCompletedEvent;
import com.enterprise.inventory.domain.event.DomainEvent;
import com.enterprise.inventory.domain.event.ProductCreatedEvent;
import com.enterprise.inventory.domain.event.ProductDeletedEvent;
import com.enterprise.inventory.domain.event.ProductUpdatedEvent;
import com.enterprise.inventory.domain.event.StockAlertEvent;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Processes domain events and creates notifications.
 * <p>
 * This service acts as the central dispatcher for all consumed events. In its
 * current form it writes structured log entries that can be picked up by a
 * log-aggregation platform. The design is intentionally extensible: adding
 * email, WebSocket, or SMS notifications only requires injecting the
 * appropriate gateway and calling it from the relevant handler method.
 * </p>
 */
@ApplicationScoped
public class NotificationService {

    private static final Logger LOG = Logger.getLogger(NotificationService.class.getName());

    /**
     * Routes a generic {@link DomainEvent} to the appropriate type-specific
     * handler.
     *
     * @param event the incoming domain event
     */
    public void processEvent(DomainEvent event) {
        LOG.log(Level.INFO, "Processing event: {0} (id={1})",
                new Object[]{event.getEventType(), event.getId()});

        if (event instanceof ProductCreatedEvent e) {
            handleProductCreated(e);
        } else if (event instanceof ProductUpdatedEvent e) {
            handleProductUpdated(e);
        } else if (event instanceof ProductDeletedEvent e) {
            handleProductDeleted(e);
        } else if (event instanceof StockAlertEvent e) {
            processStockAlert(e);
        } else if (event instanceof BatchImportCompletedEvent e) {
            handleBatchImportCompleted(e);
        } else {
            LOG.log(Level.WARNING, "Unhandled event type: {0}", event.getEventType());
        }
    }

    /**
     * Handles stock alert events with higher urgency. Called both from the
     * general event processor and from the dedicated stock-alerts consumer.
     *
     * @param alert the stock alert event
     */
    public void processStockAlert(StockAlertEvent alert) {
        if (alert.isOutOfStock()) {
            LOG.log(Level.SEVERE,
                    "OUT OF STOCK - Product: {0} (SKU: {1}) has zero inventory!",
                    new Object[]{alert.getProductName(), alert.getSku()});
        } else {
            LOG.log(Level.WARNING,
                    "LOW STOCK WARNING - Product: {0} (SKU: {1}), "
                            + "Current: {2}, Threshold: {3}",
                    new Object[]{alert.getProductName(), alert.getSku(),
                            alert.getCurrentQuantity(), alert.getThreshold()});
        }
        // Extension point: send email, push WebSocket notification, trigger
        // reorder workflow, etc.
    }

    // ------------------------------------------------------------------
    // Type-specific handlers
    // ------------------------------------------------------------------

    private void handleProductCreated(ProductCreatedEvent event) {
        LOG.log(Level.INFO,
                "NOTIFICATION - New product created: {0} (SKU: {1}), "
                        + "Price: {2}, Initial Stock: {3}",
                new Object[]{event.getProductName(), event.getSku(),
                        event.getPrice(), event.getQuantity()});
        // Extension point: notify catalog subscribers, update search index, etc.
    }

    private void handleProductUpdated(ProductUpdatedEvent event) {
        LOG.log(Level.INFO,
                "NOTIFICATION - Product updated: {0} (SKU: {1}), "
                        + "Price: {2}, Stock: {3}",
                new Object[]{event.getProductName(), event.getSku(),
                        event.getPrice(), event.getQuantity()});
        // Extension point: notify price-watch subscribers, sync external
        // systems, etc.
    }

    private void handleProductDeleted(ProductDeletedEvent event) {
        LOG.log(Level.INFO,
                "NOTIFICATION - Product deleted: {0} (SKU: {1})",
                new Object[]{event.getProductName(), event.getSku()});
        // Extension point: notify dependent services, clean up related data,
        // etc.
    }

    private void handleBatchImportCompleted(BatchImportCompletedEvent event) {
        String status = event.isFullySuccessful() ? "SUCCESS" : "PARTIAL_FAILURE";
        LOG.log(Level.INFO,
                "NOTIFICATION - Batch import {0}: Total={1}, Success={2}, "
                        + "Failed={3}, InitiatedBy={4}",
                new Object[]{status, event.getTotalItems(),
                        event.getSuccessCount(), event.getFailureCount(),
                        event.getInitiatedBy()});
        // Extension point: email import report to the initiating user, etc.
    }
}
