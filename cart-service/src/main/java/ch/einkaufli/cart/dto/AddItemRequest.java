package ch.einkaufli.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Body of POST /cart/{customerId}/items, e.g. { "productId": 1, "quantity": 2 } */
public record AddItemRequest(
        @NotNull Long productId,
        @Min(1) int quantity) {
}
