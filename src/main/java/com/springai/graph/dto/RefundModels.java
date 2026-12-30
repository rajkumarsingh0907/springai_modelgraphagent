package com.springai.graph.dto;

public class RefundModels {

    public record Request(String message) {}

    public record Details(String orderId) {}

    public record Order(
            String id,
            String status,
            int amount
    ) {}

    public record Reply(
            String orderId,
            String decision,
            String message
    ) {}
}
