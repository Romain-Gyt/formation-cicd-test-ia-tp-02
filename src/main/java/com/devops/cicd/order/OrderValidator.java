package com.devops.cicd.order;

public final class OrderValidator {

    private OrderValidator() {
        // utility class
    }

    public static void validate(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("order must not be null");
        }

        if (order.getId() == null || order.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("id must not be blank");
        }

        if (order.getQuantity() <= 0) {
            throw new IllegalArgumentException("quantity must be > 0");
        }

        if (order.getUnitPrice() <= 0) {
            throw new IllegalArgumentException("unitPrice must be > 0");
        }
    }
}
