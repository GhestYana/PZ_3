package com.example.ddd.entity;

import com.example.ddd.vo.Address;
import com.example.ddd.vo.Money;
import com.example.ddd.vo.OrderItemDetails;
import com.example.ddd.vo.OrderStatus;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Order {
    private final UUID id;
    private final Customer customer;
    private final List<OrderItemDetails> items;
    private Money totalPrice;
    private OrderStatus status;
    private Address shippingAddress;

    public Order(UUID id, Customer customer, Address shippingAddress) {
        this.id = id != null ? id : UUID.randomUUID();
        this.customer = customer;
        this.shippingAddress = shippingAddress;
        this.items = new ArrayList<>();
        this.totalPrice = new Money(BigDecimal.ZERO, "USD"); // Default currency
        this.status = OrderStatus.NEW;
    }

    public UUID getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItemDetails> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Money getTotalPrice() {
        return totalPrice;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Address getShippingAddress() {
        return shippingAddress;
    }

    public void addItem(OrderItemDetails item) {
        if (status != OrderStatus.NEW) {
            throw new IllegalStateException("Cannot add items to " + status + " order");
        }
        if (item == null)
            throw new IllegalArgumentException("Item cannot be null");

        // Match currency with total price if items exist
        if (!items.isEmpty() && !item.getPrice().getCurrency().equals(totalPrice.getCurrency())) {
            throw new IllegalArgumentException("Item currency must match order currency");
        }

        this.items.add(item);
        calculateTotalPrice();
    }

    public void removeItem(OrderItemDetails item) {
        if (status != OrderStatus.NEW) {
            throw new IllegalStateException("Cannot remove items from " + status + " order");
        }
        if (item == null)
            throw new IllegalArgumentException("Item cannot be null");
        if (!items.remove(item))
            throw new IllegalArgumentException("Item not found in order");
        calculateTotalPrice();
    }

    private void calculateTotalPrice() {
        if (items.isEmpty()) {
            this.totalPrice = new Money(BigDecimal.ZERO, "USD");
            return;
        }

        String currency = items.get(0).getPrice().getCurrency();
        Money total = new Money(BigDecimal.ZERO, currency);
        for (OrderItemDetails item : items) {
            total = total.add(item.calculateTotalPrice());
        }
        this.totalPrice = total;
    }

    public void changeStatus(OrderStatus nextStatus) {
        if (status.canTransitionTo(nextStatus)) {
            this.status = nextStatus;
        } else {
            throw new IllegalStateException("Cannot change status from " + status + " to " + nextStatus);
        }
    }

    public void changeShippingAddress(Address newAddress) {
        if (status != OrderStatus.NEW && status != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot change address for " + status + " order");
        }
        this.shippingAddress = newAddress;
    }

    public boolean isCompleted() {
        return status == OrderStatus.DELIVERED;
    }
}
