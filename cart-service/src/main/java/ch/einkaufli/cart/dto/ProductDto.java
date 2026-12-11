package ch.einkaufli.cart.dto;

import java.math.BigDecimal;

/** What product-service returns for GET /products/{id}. Only the fields the cart needs. */
public record ProductDto(Long id, String name, BigDecimal price) {
}
