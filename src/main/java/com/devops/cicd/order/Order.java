package com.devops.cicd.order;

import java.util.Objects;

public class Order {

    private final String id;
    private final int quantity;
    private final double unitPrice;
    private final boolean priority;

    public Order(String id, int quantity, double unitPrice, boolean priority) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.priority = priority;
    }

    public String getId() {
        return id;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public boolean isPriority() {
        return priority;
    }
}
