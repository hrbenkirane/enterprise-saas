package com.enterprise.inventory.domain.event;

import java.time.Instant;

/**
 * Emitted whenever a {@link com.enterprise.inventory.domain.model.Product}
 * is removed from the system.
 */
public class ProductDeletedEvent extends DomainEvent {

    public static final String TYPE = "ProductDeleted";

    private final Long productId;
    private final String productName;
    private final String sku;

    /**
     * Creates a new {@code ProductDeletedEvent}.
     *
     * @param productId   the identifier of the deleted product
     * @param productName the name of the deleted product
     * @param sku         the SKU of the deleted product
     */
    public ProductDeletedEvent(Long productId, String productName, String sku) {
        super(TYPE);
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
    }

    /**
     * Rehydration constructor used during deserialization.
     */
    public ProductDeletedEvent(String id, Instant timestamp,
                               Long productId, String productName, String sku) {
        super(id, timestamp, TYPE);
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
    }

    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getSku() { return sku; }

    @Override
    public String toString() {
        return "ProductDeletedEvent{productId=" + productId
                + ", productName='" + productName + '\''
                + ", sku='" + sku + '\''
                + '}';
    }
}
