package ch.einkaufli.order.client;

import java.math.BigDecimal;
import java.util.List;

/** Response of cart-service GET /cart/{customerId}. */
public record CartDto(String customerId, List<CartItemDto> items, BigDecimal total) {
}
