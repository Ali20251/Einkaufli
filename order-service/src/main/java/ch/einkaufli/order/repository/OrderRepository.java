package ch.einkaufli.order.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ch.einkaufli.order.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Spring Data builds the query from the method name
    List<Order> findByCustomerIdOrderByCreatedAtDesc(String customerId);
}
