package com.example.ddd.entity;

import com.example.ddd.vo.Money;
import com.example.ddd.vo.ProductDetails;
import com.example.ddd.vo.Stock;
import java.util.UUID;

public class Product {
    private final UUID id;
    private ProductDetails details;
    private Money price;
    private Money costPrice; // собівартість
    private Stock stock;

    public Product(UUID id, ProductDetails details, Money price, Money costPrice, Stock stock) {
        if (price == null)
            throw new IllegalArgumentException("Price cannot be null");
        if (costPrice == null)
            throw new IllegalArgumentException("Cost price cannot be null");
        if (price.getAmount().compareTo(costPrice.getAmount()) < 0)
            throw new IllegalArgumentException("Price cannot be lower than cost price");
        this.id = id != null ? id : UUID.randomUUID();
        this.details = details;
        this.price = price;
        this.costPrice = costPrice;
        this.stock = stock;
    }

    public UUID getId() {
        return id;
    }

    public ProductDetails getDetails() {
        return details;
    }

    public Money getPrice() {
        return price;
    }

    public Money getCostPrice() {
        return costPrice;
    }

    public Stock getStock() {
        return stock;
    }

    public void updatePrice(Money newPrice) {
        if (newPrice == null)
            throw new IllegalArgumentException("Price cannot be null");
        if (newPrice.getAmount().signum() <= 0)
            throw new IllegalArgumentException("Price must be greater than zero");
        if (newPrice.getAmount().compareTo(costPrice.getAmount()) < 0)
            throw new IllegalArgumentException(
                    "Price cannot be lower than cost price (" + costPrice.toDisplayString() + ")");
        this.price = newPrice;
    }

    public boolean isAvailable(int requestedQuantity) {
        return stock.hasSufficient(requestedQuantity);
    }

    public void decreaseStock(int quantity) {
        this.stock = this.stock.decrease(quantity);
    }

    public void restock(int quantity) {
        this.stock = this.stock.increase(quantity);
    }
}
