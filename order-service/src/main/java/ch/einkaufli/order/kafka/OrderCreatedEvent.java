package ch.einkaufli.order.kafka;

import java.util.List;

/** Sent on "order-created". Example: {"orderId":42,"items":[{"productId":1,"quantity":2}]} */
public record OrderCreatedEvent(Long orderId, List<Item> items) {

    public record Item(Long productId, int quantity) {
    }
}
