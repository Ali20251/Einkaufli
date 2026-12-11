package ch.einkaufli.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import ch.einkaufli.order.model.Order;
import ch.einkaufli.order.model.OrderStatus;

/** What the API returns for an order (we never return the entity directly). */
public record OrderResponse(Long id, String customerId, Long slotId, OrderStatus status,
                            BigDecimal total, LocalDateTime createdAt, List<OrderItemResponse> items) {

    public static OrderResponse from(Order order) {
        List<OrderItemResponse> items = order.getItems().stream().map(OrderItemResponse::from).toList();
        return new OrderResponse(order.getId(), order.getCustomerId(), order.getSlotId(), order.getStatus(),
                order.getTotal(), order.getCreatedAt(), items);
    }
}
