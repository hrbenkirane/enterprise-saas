package com.enterprise.inventory.domain.event;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Emitted whenever a new {@link com.enterprise.inventory.domain.model.Product}
 * is persisted in the system.
 */
public class ProductCreatedEvent extends DomainEvent {

    public static final String TYPE = "ProductCreated";

    private final Long productId;
    private final String productName;
    private final String sku;
    private final BigDecimal price;
    private final int quantity;

    /**
     * Creates a new {@code ProductCreatedEvent}.
     *
     * @param productId   the database identifier of the newly created product
     * @param productName the product name
     * @param sku         the stock-keeping unit code
     * @param price       the unit price
     * @param quantity    the initial stock quantity
     */
    public ProductCreatedEvent(Long productId, String productName, String sku,
                               BigDecimal price, int quantity) {
        super(TYPE);
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.price = price;
        this.quantity = quantity;
    }

    /**
     * Rehydration constructor used during deserialization.
     */
    public ProductCreatedEvent(String id, Instant timestamp,
                               Long productId, String productName, String sku,
                               BigDecimal price, int quantity) {
        super(id, timestamp, TYPE);
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.price = price;
        this.quantity = quantity;
    }

    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getSku() { return sku; }
    public BigDecimal getPrice() { return price; }
    public int getQuantity() { return quantity; }

    @Override
    public String toString() {
        return "ProductCreatedEvent{productId=" + productId
                + ", productName='" + productName + '\''
                + ", sku='" + sku + '\''
                + ", price=" + price
                + ", quantity=" + quantity
                + '}';
    }
}
