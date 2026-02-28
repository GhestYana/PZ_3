package com.example.ddd.vo;

public enum OrderStatus {
    NEW,
    CONFIRMED,
    SHIPPED,
    DELIVERED;

    public boolean canTransitionTo(OrderStatus next) {
        switch (this) {
            case NEW:
                return next == CONFIRMED;
            case CONFIRMED:
                return next == SHIPPED;
            case SHIPPED:
                return next == DELIVERED;
            case DELIVERED:
                return false;
            default:
                return false;
        }
    }
}
