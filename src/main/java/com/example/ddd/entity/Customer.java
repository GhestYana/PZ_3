package com.example.ddd.entity;

import com.example.ddd.vo.Address;
import com.example.ddd.vo.Email;
import com.example.ddd.vo.Name;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Customer {
    private final UUID id;
    private Name name;
    private Email email;
    private Address address;
    private final List<Order> orders;

    public Customer(UUID id, Name name, Email email, Address address) {
        this.id = id != null ? id : UUID.randomUUID();
        this.name = name;
        this.email = email;
        this.address = address;
        this.orders = new ArrayList<>();
    }

    public UUID getId() {
        return id;
    }

    public Name getName() {
        return name;
    }

    public Email getEmail() {
        return email;
    }

    public Address getAddress() {
        return address;
    }

    public List<Order> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    public void changeAddress(Address newAddress) {
        if (newAddress == null)
            throw new IllegalArgumentException("Address cannot be null");
        if (hasActiveOrders())
            throw new IllegalStateException("Cannot change address while there are active orders");
        this.address = newAddress;
    }

    public void addOrder(Order order) {
        if (order == null)
            throw new IllegalArgumentException("Order cannot be null");
        this.orders.add(order);
    }

    public boolean hasActiveOrders() {
        return orders.stream().anyMatch(o -> !o.isCompleted());
    }
}
