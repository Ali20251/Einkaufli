package ch.einkaufli.order.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;

import ch.einkaufli.order.client.BookingRequest;
import ch.einkaufli.order.client.CartClient;
import ch.einkaufli.order.client.CartDto;
import ch.einkaufli.order.client.CartItemDto;
import ch.einkaufli.order.client.DeliveryClient;
import ch.einkaufli.order.dto.PlaceOrderRequest;
import ch.einkaufli.order.kafka.OrderCreatedEvent;
import ch.einkaufli.order.kafka.OrderEventProducer;
import ch.einkaufli.order.kafka.StockReservedEvent;
import ch.einkaufli.order.model.Order;
import ch.einkaufli.order.model.OrderItem;
import ch.einkaufli.order.model.OrderStatus;
import ch.einkaufli.order.repository.OrderRepository;

/** Unit tests: no Spring, no DB, no Kafka. Everything around OrderService is a mock. */
class OrderServiceTest {

    private OrderRepository orderRepository;
    private CartClient cartClient;
    private DeliveryClient deliveryClient;
    private OrderEventProducer eventProducer;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        cartClient = mock(CartClient.class);
        deliveryClient = mock(DeliveryClient.class);
        eventProducer = mock(OrderEventProducer.class);

        // Simple circuit breaker for tests: run the call, use the fallback on any exception
        CircuitBreaker simpleBreaker = new CircuitBreaker() {
            @Override
            public <T> T run(Supplier<T> toRun, Function<Throwable, T> fallback) {
                try {
                    return toRun.get();
                } catch (RuntimeException e) {
                    return fallback.apply(e);
                }
            }
        };
        CircuitBreakerFactory<?, ?> factory = mock(CircuitBreakerFactory.class);
        when(factory.create("delivery")).thenReturn(simpleBreaker);

        orderService = new OrderService(orderRepository, cartClient, deliveryClient, eventProducer, factory);

        // save() returns the order it got (like the real repository)
        when(orderRepository.save(any(Order.class))).thenAnswer(call -> call.getArgument(0));
    }

    private CartDto cartWithMilk() {
        CartItemDto milk = new CartItemDto(1L, "Milch", new BigDecimal("1.95"), 2);
        return new CartDto("anna", List.of(milk), new BigDecimal("3.90"));
    }

    @Test
    void placeOrder_savesOrderFromCart_sendsEvent_andClearsCart() {
        when(cartClient.getCart("anna")).thenReturn(cartWithMilk());

        Order order = orderService.placeOrder(new PlaceOrderRequest("anna", 7L));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(order.getTotal()).isEqualByComparingTo("3.90");
        assertThat(order.getSlotId()).isEqualTo(7L);
        assertThat(order.getItems()).extracting(OrderItem::getProductName).containsExactly("Milch");

        ArgumentCaptor<OrderCreatedEvent> event = ArgumentCaptor.forClass(OrderCreatedEvent.class);
        verify(eventProducer).sendOrderCreated(event.capture());
        assertThat(event.getValue().items()).containsExactly(new OrderCreatedEvent.Item(1L, 2));
        verify(cartClient).clearCart("anna");
    }

    @Test
    void placeOrder_withEmptyCart_throws_andSavesNothing() {
        when(cartClient.getCart("anna")).thenReturn(new CartDto("anna", List.of(), BigDecimal.ZERO));

        assertThatThrownBy(() -> orderService.placeOrder(new PlaceOrderRequest("anna", 7L)))
                .isInstanceOf(EmptyCartException.class);

        verify(orderRepository, never()).save(any());
        verify(eventProducer, never()).sendOrderCreated(any());
    }

    @Test
    void placeOrder_whenDeliveryServiceIsDown_orderIsStillCreated_withSlotPending() {
        when(cartClient.getCart("anna")).thenReturn(cartWithMilk());
        doThrow(new RuntimeException("delivery-service down"))
                .when(deliveryClient).bookSlot(any(BookingRequest.class));

        Order order = orderService.placeOrder(new PlaceOrderRequest("anna", 7L));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.SLOT_PENDING);
        // Stock is still reserved, even without a slot
        verify(eventProducer).sendOrderCreated(any());
    }

    @Test
    void stockReserved_success_confirmsOrder() {
        Order order = new Order("anna", 7L, List.of(), BigDecimal.TEN);
        when(orderRepository.findById(42L)).thenReturn(Optional.of(order));

        orderService.handleStockReserved(new StockReservedEvent(42L, true, null));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    void stockReserved_failure_rejectsOrder() {
        Order order = new Order("anna", 7L, List.of(), BigDecimal.TEN);
        when(orderRepository.findById(42L)).thenReturn(Optional.of(order));

        orderService.handleStockReserved(new StockReservedEvent(42L, false, "Nicht genug Bestand"));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.REJECTED);
    }

    @Test
    void stockReserved_success_keepsSlotPending() {
        Order order = new Order("anna", 7L, List.of(), BigDecimal.TEN);
        order.setStatus(OrderStatus.SLOT_PENDING);
        when(orderRepository.findById(42L)).thenReturn(Optional.of(order));

        orderService.handleStockReserved(new StockReservedEvent(42L, true, null));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.SLOT_PENDING);
    }

    @Test
    void getOrder_unknownId_throwsNotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrder(99L))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("99");
    }
}
