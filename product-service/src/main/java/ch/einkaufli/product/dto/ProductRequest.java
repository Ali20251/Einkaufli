package ch.einkaufli.product.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Body of POST and PUT /products, e.g. { "name": "Milch", "category": "Milchprodukte", "price": 1.85, "unit": "Liter" } */
public record ProductRequest(
        @NotBlank String name,
        String category,
        @NotNull @Positive BigDecimal price,
        String unit) {
}
