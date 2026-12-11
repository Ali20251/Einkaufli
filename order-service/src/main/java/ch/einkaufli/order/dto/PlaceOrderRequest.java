package ch.einkaufli.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Body of POST /orders. */
public record PlaceOrderRequest(@NotBlank String customerId, @NotNull Long slotId) {
}
