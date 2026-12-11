package ch.einkaufli.order.kafka;

/** Received on "stock-reserved". Example: {"orderId":42,"success":false,"reason":"Nicht genug Bestand"} */
public record StockReservedEvent(Long orderId, boolean success, String reason) {
}
