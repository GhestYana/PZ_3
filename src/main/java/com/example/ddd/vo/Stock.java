package com.example.ddd.vo;

import java.util.Objects;

public final class Stock {
    private final int quantity;

    public Stock(int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("Stock quantity cannot be negative");
        this.quantity = quantity;
    }

    public int getQuantity() { return quantity; }

    public boolean hasSufficient(int requested) {
        return quantity >= requested;
    }

    public Stock decrease(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Decrease amount must be non-negative");
        if (quantity < amount) throw new IllegalStateException("Insufficient stock to decrease by " + amount);
        return new Stock(quantity - amount);
    }

    public Stock increase(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Increase amount must be non-negative");
        return new Stock(quantity + amount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Stock stock = (Stock) o;
        return quantity == stock.quantity;
    }

    @Override
    public int hashCode() {
        return Objects.hash(quantity);
    }
}
