package ch.einkaufli.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ch.einkaufli.order.client.BookingRequest;
import ch.einkaufli.order.client.CartClient;
import ch.einkaufli.order.client.CartDto;
import ch.einkaufli.order.client.CartItemDto;
import ch.einkaufli.order.client.DeliveryClient;
import ch.einkaufli.order.kafka.KafkaTopics;
import ch.einkaufli.order.model.OrderStatus;
import ch.einkaufli.order.repository.OrderRepository;
import tools.jackson.databind.json.JsonMapper;

/**
 * Integration test: real controller, service, H2 database, embedded Kafka and the real circuit breaker.
 * Only the other services (cart, delivery) are mocks.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@EmbeddedKafka(partitions = 1, topics = {KafkaTopics.ORDER_CREATED, KafkaTopics.STOCK_RESERVED},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class OrderFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private EmbeddedKafkaBroker kafkaBroker;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private CartClient cartClient;

    @MockitoBean
    private DeliveryClient deliveryClient;

    private void cartOfAnnaHasMilk() {
        CartItemDto milk = new CartItemDto(1L, "Milch", new BigDecimal("1.95"), 2);
        when(cartClient.getCart("anna")).thenReturn(new CartDto("anna", List.of(milk), new BigDecimal("3.90")));
    }

    private long placeOrder() throws Exception {
        String response = mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"anna\",\"slotId\":7}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return jsonMapper.readTree(response).get("id").asLong();
    }

    @Test
    void orderFlow_orderIsSaved_eventIsSent_andStockReservedConfirmsIt() throws Exception {
        cartOfAnnaHasMilk();

        long orderId = placeOrder();

        // 1. Order is in the database
        assertThat(orderRepository.findById(orderId)).get()
                .extracting(o -> o.getStatus()).isEqualTo(OrderStatus.CREATED);

        // 2. order-created was sent to Kafka with the order id and the items
        try (Consumer<String, String> consumer = createConsumer()) {
            kafkaBroker.consumeFromAnEmbeddedTopic(consumer, KafkaTopics.ORDER_CREATED);
            // Other tests also send events, so pick the one with our order id as key
            List<String> eventsOfThisOrder = new ArrayList<>();
            for (ConsumerRecord<String, String> record : KafkaTestUtils.getRecords(consumer, Duration.ofSeconds(10))) {
                if (record.key().equals(String.valueOf(orderId))) {
                    eventsOfThisOrder.add(record.value());
                }
            }
            assertThat(eventsOfThisOrder).hasSize(1);
            assertThat(eventsOfThisOrder.get(0))
                    .contains("\"orderId\":" + orderId)
                    .contains("\"productId\":1")
                    .contains("\"quantity\":2");
        }

        // 3. inventory-service answers -> order becomes CONFIRMED (asynchronous, so we wait)
        kafkaTemplate.send(KafkaTopics.STOCK_RESERVED,
                "{\"orderId\":" + orderId + ",\"success\":true,\"reason\":null}");
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
                assertThat(orderRepository.findById(orderId).orElseThrow().getStatus())
                        .isEqualTo(OrderStatus.CONFIRMED));
    }

    @Test
    void deliveryServiceDown_fallbackCreatesOrderWithSlotPending() throws Exception {
        cartOfAnnaHasMilk();
        doThrow(new RuntimeException("delivery-service down")).when(deliveryClient).bookSlot(any(BookingRequest.class));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"anna\",\"slotId\":7}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SLOT_PENDING"));
    }

    private Consumer<String, String> createConsumer() {
        Map<String, Object> props = KafkaTestUtils.consumerProps(kafkaBroker, "test-consumer", true);
        props.put("auto.offset.reset", "earliest");
        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), new StringDeserializer())
                .createConsumer();
    }
}
