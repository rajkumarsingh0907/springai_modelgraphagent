package com.springai.graph.service;

import com.springai.graph.dto.RefundModels.*;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;

@Service
public class RefundService {

    private final Map<String, Order> orders = Map.of(
            "ORD-101", new Order("ORD-101", "SHIPPED", 1299),
            "ORD-102", new Order("ORD-102", "DELIVERED", 4999),
            "ORD-103", new Order("ORD-103", "PROCESSING", 799),
            "ORD-104", new Order("ORD-104", "DELIVERED", 2000)
    );

    public Order findOrder(Details details) {

        String id = details.orderId() == null
                ? ""
                : details.orderId().strip()
                .toUpperCase(Locale.ROOT);

        System.out.println("Looking up order: " + id);

        if (id.isEmpty()) {
            return new Order("", "MISSING", 0);
        }

        return orders.getOrDefault(
                id,
                new Order(id, "NOT_FOUND", 0)
        );
    }

    public boolean isEligible(Order order) {

        return "DELIVERED".equals(order.status())
                && order.amount() <= 2000;
    }

    public Reply accept(Order order) {

        System.out.println("Eligible node executed");

        return new Reply(
                order.id(),
                "ELIGIBLE",
                "Order is eligible for a refund of INR "
                        + order.amount()
        );
    }

    public Reply explain(Order order) {

        System.out.println("Explain node executed");

        return switch (order.status()) {

            case "MISSING" -> new Reply(
                    "",
                    "NEED_ORDER_ID",
                    "Please provide your order ID."
            );

            case "NOT_FOUND" -> new Reply(
                    order.id(),
                    "NOT_FOUND",
                    "Order not found."
            );

            case "DELIVERED" -> new Reply(
                    order.id(),
                    "REVIEW_REQUIRED",
                    "Refunds above INR 2000 require review."
            );

            default -> new Reply(
                    order.id(),
                    "NOT_ELIGIBLE",
                    "Only delivered orders are eligible."
            );
        };
    }

}
