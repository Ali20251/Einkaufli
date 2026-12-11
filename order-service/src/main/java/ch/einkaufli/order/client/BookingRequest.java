package ch.einkaufli.order.client;

/** Body of delivery-service POST /delivery/bookings. */
public record BookingRequest(Long orderId, Long slotId) {
}
