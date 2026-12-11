package ch.einkaufli.order.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

/** Sends order events to Kafka as JSON text. */
@Component
public class OrderEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;

    public OrderEventProducer(KafkaTemplate<String, String> kafkaTemplate, JsonMapper jsonMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
    }

    public void sendOrderCreated(OrderCreatedEvent event) {
        String json = jsonMapper.writeValueAsString(event);
        // Key = orderId: all events of one order land in the same partition (keeps their order)
        kafkaTemplate.send(KafkaTopics.ORDER_CREATED, String.valueOf(event.orderId()), json);
    }
}
