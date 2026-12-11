package ch.einkaufli.order.model;

public enum OrderStatus {
    /** Saved, slot booked, waiting for inventory-service (stock-reserved). */
    CREATED,
    /** delivery-service was down: order saved, slot will be confirmed later. */
    SLOT_PENDING,
    /** Stock reserved and slot booked. */
    CONFIRMED,
    /** Not enough stock. */
    REJECTED
}
