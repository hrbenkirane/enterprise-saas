package com.enterprise.inventory.domain.event;

import java.time.Instant;

/**
 * Emitted when a product's stock quantity falls below the configured alert
 * threshold, signalling that replenishment may be necessary.
 */
public class StockAlertEvent extends DomainEvent {

    public static final String TYPE = "StockAlert";

    private final Long productId;
    private final String productName;
    private final String sku;
    private final int currentQuantity;
    private final int threshold;

    /**
     * Creates a new {@code StockAlertEvent}.
     *
     * @param productId       the identifier of the affected product
     * @param productName     the product name
     * @param sku             the stock-keeping unit code
     * @param currentQuantity the current stock level
     * @param threshold       the minimum quantity threshold that was breached
     */
    public StockAlertEvent(Long productId, String productName, String sku,
                           int currentQuantity, int threshold) {
        super(TYPE);
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.currentQuantity = currentQuantity;
        this.threshold = threshold;
    }

    /**
     * Rehydration constructor used during deserialization.
     */
    public StockAlertEvent(String id, Instant timestamp,
                           Long productId, String productName, String sku,
                           int currentQuantity, int threshold) {
        super(id, timestamp, TYPE);
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.currentQuantity = currentQuantity;
        this.threshold = threshold;
    }

    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getSku() { return sku; }
    public int getCurrentQuantity() { return currentQuantity; }
    public int getThreshold() { return threshold; }

    /**
     * Returns {@code true} when the stock is completely depleted.
     */
    public boolean isOutOfStock() {
        return currentQuantity == 0;
    }

    @Override
    public String toString() {
        return "StockAlertEvent{productId=" + productId
                + ", productName='" + productName + '\''
                + ", sku='" + sku + '\''
                + ", currentQuantity=" + currentQuantity
                + ", threshold=" + threshold
                + '}';
    }
}
