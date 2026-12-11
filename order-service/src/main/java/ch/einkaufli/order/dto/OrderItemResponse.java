package ch.einkaufli.order.dto;

import java.math.BigDecimal;

import ch.einkaufli.order.model.OrderItem;

public record OrderItemResponse(Long productId, String productName, BigDecimal price, int quantity) {

    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(item.getProductId(), item.getProductName(), item.getPrice(), item.getQuantity());
    }
}
