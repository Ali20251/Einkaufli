package ch.einkaufli.cart.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.einkaufli.cart.client.ProductClient;
import ch.einkaufli.cart.dto.CartItemResponse;
import ch.einkaufli.cart.dto.CartResponse;
import ch.einkaufli.cart.dto.ProductDto;
import ch.einkaufli.cart.model.CartItem;
import ch.einkaufli.cart.repository.CartItemRepository;
import feign.FeignException;

/** Business logic of the cart. The controller only calls these methods. */
@Service
public class CartService {

    private final CartItemRepository repository;
    private final ProductClient productClient;

    public CartService(CartItemRepository repository, ProductClient productClient) {
        this.repository = repository;
        this.productClient = productClient;
    }

    public CartResponse getCart(String customerId) {
        List<CartItem> items = repository.findByCustomerId(customerId);
        return toResponse(customerId, items);
    }

    /** Adds a product. If it is already in the cart, the quantity is increased. */
    @Transactional
    public CartResponse addItem(String customerId, Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        Optional<CartItem> existing = repository.findByCustomerIdAndProductId(customerId, productId);
        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + quantity);
            repository.save(item);
        } else {
            ProductDto product = loadProduct(productId);
            repository.save(new CartItem(customerId, productId, product.name(), product.price(), quantity));
        }
        return getCart(customerId);
    }

    /** Removes a product completely from the cart. */
    @Transactional
    public CartResponse removeItem(String customerId, Long productId) {
        CartItem item = repository.findByCustomerIdAndProductId(customerId, productId)
                .orElseThrow(() -> new NotFoundException("Product " + productId + " is not in the cart"));
        repository.delete(item);
        return getCart(customerId);
    }

    /** Empties the cart, e.g. after order-service has created the order. */
    @Transactional
    public void clearCart(String customerId) {
        repository.deleteByCustomerId(customerId);
    }

    /** Sum of all subtotals. An empty cart has total 0. */
    public BigDecimal calculateTotal(List<CartItem> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    /** Asks product-service (via Feign) for name and price. 404 there becomes 404 here. */
    private ProductDto loadProduct(Long productId) {
        try {
            return productClient.getProduct(productId);
        } catch (FeignException.NotFound e) {
            throw new NotFoundException("Product " + productId + " does not exist");
        }
    }

    private CartResponse toResponse(String customerId, List<CartItem> items) {
        List<CartItemResponse> lines = items.stream()
                .map(item -> new CartItemResponse(item.getProductId(), item.getProductName(),
                        item.getPrice(), item.getQuantity(), item.getSubtotal()))
                .toList();
        return new CartResponse(customerId, lines, calculateTotal(items));
    }
}
