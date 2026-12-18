package ch.einkaufli.cart.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ch.einkaufli.cart.dto.AddItemRequest;
import ch.einkaufli.cart.dto.CartResponse;
import ch.einkaufli.cart.service.CartService;
import jakarta.validation.Valid;

/**
 * REST API of the cart. Paths start with /cart because the gateway forwards /cart/** here.
 * customerId is any string that names the cart, e.g. "anna".
 */
@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/{customerId}")
    public CartResponse getCart(@PathVariable String customerId) {
        return cartService.getCart(customerId);
    }

    @PostMapping("/{customerId}/items")
    public CartResponse addItem(@PathVariable String customerId, @Valid @RequestBody AddItemRequest request) {
        return cartService.addItem(customerId, request.productId(), request.quantity());
    }

    @DeleteMapping("/{customerId}/items/{productId}")
    public CartResponse removeItem(@PathVariable String customerId, @PathVariable Long productId) {
        return cartService.removeItem(customerId, productId);
    }

    @DeleteMapping("/{customerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearCart(@PathVariable String customerId) {
        cartService.clearCart(customerId);
    }
}
