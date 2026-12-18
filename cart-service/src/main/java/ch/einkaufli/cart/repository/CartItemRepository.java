package ch.einkaufli.cart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ch.einkaufli.cart.model.CartItem;

/** Spring Data creates the SQL from the method names. */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByCustomerId(String customerId);

    Optional<CartItem> findByCustomerIdAndProductId(String customerId, Long productId);

    void deleteByCustomerId(String customerId);
}
