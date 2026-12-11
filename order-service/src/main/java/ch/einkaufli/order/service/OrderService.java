package ch.einkaufli.order.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Service;

import ch.einkaufli.order.client.BookingRequest;
import ch.einkaufli.order.client.CartClient;
import ch.einkaufli.order.client.CartDto;
import ch.einkaufli.order.client.DeliveryClient;
import ch.einkaufli.order.dto.PlaceOrderRequest;
import ch.einkaufli.order.kafka.OrderCreatedEvent;
import ch.einkaufli.order.kafka.OrderEventProducer;
import ch.einkaufli.order.kafka.StockReservedEvent;
import ch.einkaufli.order.model.Order;
import ch.einkaufli.order.model.OrderItem;
import ch.einkaufli.order.model.OrderStatus;
import ch.einkaufli.order.repository.OrderRepository;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final CartClient cartClient;
    private final DeliveryClient deliveryClient;
    private final OrderEventProducer eventProducer;
    private final CircuitBreaker deliveryCircuitBreaker;

    public OrderService(OrderRepository orderRepository, CartClient cartClient, DeliveryClient deliveryClient,
                        OrderEventProducer eventProducer, CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
        this.orderRepository = orderRepository;
        this.cartClient = cartClient;
        this.deliveryClient = deliveryClient;
        this.eventProducer = eventProducer;
        // Settings for "delivery" are in application.yml (resilience4j.circuitbreaker.instances.delivery)
        this.deliveryCircuitBreaker = circuitBreakerFactory.create("delivery");
    }

    /** The order flow: read cart, save order, book slot, send order-created, clear cart. */
    public Order placeOrder(PlaceOrderRequest request) {
        CartDto cart = cartClient.getCart(request.customerId());
        if (cart.items() == null || cart.items().isEmpty()) {
            throw new EmptyCartException(request.customerId());
        }

        List<OrderItem> items = cart.items().stream()
                .map(i -> new OrderItem(i.productId(), i.productName(), i.price(), i.quantity()))
                .toList();
        // Save first: delivery-service and Kafka need the order id
        Order order = orderRepository.save(new Order(request.customerId(), request.slotId(), items, cart.total()));

        boolean slotBooked = bookSlot(order);
        if (!slotBooked) {
            order.setStatus(OrderStatus.SLOT_PENDING);
            order = orderRepository.save(order);
        }

        eventProducer.sendOrderCreated(toEvent(order));
        cartClient.clearCart(request.customerId());
        return order;
    }

    /**
     * Books the delivery slot through the circuit breaker.
     * Fallback: if delivery-service is down, slow or the breaker is open, return false instead of failing.
     */
    boolean bookSlot(Order order) {
        return deliveryCircuitBreaker.run(
                () -> {
                    deliveryClient.bookSlot(new BookingRequest(order.getId(), order.getSlotId()));
                    return true;
                },
                error -> {
                    log.warn("Lieferfenster für Bestellung {} nicht gebucht: {}", order.getId(), error.toString());
                    return false;
                });
    }

    /** Called when inventory-service answers on "stock-reserved". */
    public void handleStockReserved(StockReservedEvent event) {
        Order order = getOrder(event.orderId());
        if (!event.success()) {
            log.info("Bestellung {} abgelehnt: {}", order.getId(), event.reason());
            order.setStatus(OrderStatus.REJECTED);
        } else if (order.getStatus() == OrderStatus.CREATED) {
            order.setStatus(OrderStatus.CONFIRMED);
        }
        // SLOT_PENDING stays SLOT_PENDING: stock is fine, but the slot is still open
        orderRepository.save(order);
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    public List<Order> getOrdersOfCustomer(String customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    private OrderCreatedEvent toEvent(Order order) {
        List<OrderCreatedEvent.Item> items = order.getItems().stream()
                .map(i -> new OrderCreatedEvent.Item(i.getProductId(), i.getQuantity()))
                .toList();
        return new OrderCreatedEvent(order.getId(), items);
    }
}
