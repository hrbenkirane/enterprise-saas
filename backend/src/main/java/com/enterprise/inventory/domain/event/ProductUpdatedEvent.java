package com.enterprise.inventory.domain.event;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Emitted whenever an existing {@link com.enterprise.inventory.domain.model.Product}
 * is modified (name, price, quantity, etc.).
 */
public class ProductUpdatedEvent extends DomainEvent {

    public static final String TYPE = "ProductUpdated";

    private final Long productId;
    private final String productName;
    private final String sku;
    private final BigDecimal price;
    private final int quantity;

    /**
     * Creates a new {@code ProductUpdatedEvent}.
     *
     * @param productId   the identifier of the updated product
     * @param productName the (possibly new) product name
     * @param sku         the stock-keeping unit code
     * @param price       the (possibly new) unit price
     * @param quantity    the (possibly new) stock quantity
     */
    public ProductUpdatedEvent(Long productId, String productName, String sku,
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
    public ProductUpdatedEvent(String id, Instant timestamp,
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
        return "ProductUpdatedEvent{productId=" + productId
                + ", productName='" + productName + '\''
                + ", sku='" + sku + '\''
                + ", price=" + price
                + ", quantity=" + quantity
                + '}';
    }
}
