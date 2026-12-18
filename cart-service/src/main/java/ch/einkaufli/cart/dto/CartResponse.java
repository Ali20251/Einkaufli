package ch.einkaufli.cart.dto;

import java.math.BigDecimal;
import java.util.List;

/** The whole cart: all lines plus the total. Also read by order-service via Feign. */
public record CartResponse(String customerId, List<CartItemResponse> items, BigDecimal total) {
}
