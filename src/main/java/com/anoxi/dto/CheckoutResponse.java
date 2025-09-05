package com.anoxi.dto;

public record CheckoutResponse(
        String orderNumber,
        String status,
        long totalCents
) {}
