package com.devops.cicd.order;

public class OrderService {

    public static final double PRIORITY_FEE = 9.99;

    /**
     * Ordre des opérations (SPEC_ORDER.md) :
     * 1) validation
     * 2) subtotal = quantity * unitPrice
     * 3) remise 5% si subtotal >= 100
     * 4) frais priorité si priority = true
     * 5) arrondi à 2 décimales (à la fin)
     */
    public double computeTotal(Order order) {
        OrderValidator.validate(order);

        double subtotal = order.getQuantity() * order.getUnitPrice();

        double total = subtotal;
        if (subtotal >= 100.0) {
            total = subtotal * 0.95;
        }

        if (order.isPriority()) {
            total += PRIORITY_FEE;
        }

        return round2(total);
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
