package ch.einkaufli.order.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import ch.einkaufli.order.service.OrderService;
import tools.jackson.databind.json.JsonMapper;

/** Listens for the answer of inventory-service. */
@Component
public class StockReservedListener {

    private final OrderService orderService;
    private final JsonMapper jsonMapper;

    public StockReservedListener(OrderService orderService, JsonMapper jsonMapper) {
        this.orderService = orderService;
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = KafkaTopics.STOCK_RESERVED)
    public void onStockReserved(String json) {
        StockReservedEvent event = jsonMapper.readValue(json, StockReservedEvent.class);
        orderService.handleStockReserved(event);
    }
}
