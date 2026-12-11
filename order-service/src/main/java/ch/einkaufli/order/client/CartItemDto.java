package ch.einkaufli.order.client;

import java.math.BigDecimal;

/** One item as cart-service returns it. */
public record CartItemDto(Long productId, String productName, BigDecimal price, int quantity) {
}
