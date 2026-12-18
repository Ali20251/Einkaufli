package ch.einkaufli.cart.dto;

import java.math.BigDecimal;

/** One line of the cart as it is sent to the client. */
public record CartItemResponse(Long productId, String productName, BigDecimal price, int quantity, BigDecimal subtotal) {
}
