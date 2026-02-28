package com.example.ddd.vo;

import java.util.Objects;
import java.util.UUID;

public final class OrderItemDetails {
    private final UUID productId;
    private final int quantity;
    private final Money price;

    public OrderItemDetails(UUID productId, int quantity, Money price) {
        if (productId == null)
            throw new IllegalArgumentException("Product ID is required");
        if (quantity < 1)
            throw new IllegalArgumentException("Quantity must be at least 1");
        if (price == null)
            throw new IllegalArgumentException("Price is required");

        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
    }

    public UUID getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public Money getPrice() {
        return price;
    }

    public Money calculateTotalPrice() {
        return price.multiply(quantity);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        OrderItemDetails that = (OrderItemDetails) o;
        return quantity == that.quantity &&
                Objects.equals(productId, that.productId) &&
                Objects.equals(price, that.price);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, quantity, price);
    }
}
