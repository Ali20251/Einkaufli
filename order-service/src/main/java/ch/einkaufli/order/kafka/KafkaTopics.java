package ch.einkaufli.order.kafka;

/** Topic names, agreed with inventory-service (see docs/architektur.md). */
public final class KafkaTopics {

    public static final String ORDER_CREATED = "order-created";
    public static final String STOCK_RESERVED = "stock-reserved";

    private KafkaTopics() {
    }
}
