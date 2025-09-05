package com.anoxi.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record CheckoutRequest(
        @Email @NotBlank String email,
        @NotBlank String paymentToken,
        @NotNull @Size(min = 1) List<Item> items
) {
    public record Item(@NotBlank String sku, @Min(1) int qty) {}
}