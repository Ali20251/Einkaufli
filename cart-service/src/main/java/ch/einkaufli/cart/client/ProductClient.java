package ch.einkaufli.cart.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import ch.einkaufli.cart.dto.ProductDto;

/**
 * Feign client for product-service. "product-service" is looked up in Eureka,
 * so no host or port is needed. Calls GET /products/{id}.
 * If the product does not exist, product-service answers 404 and Feign throws FeignException.NotFound.
 */
@FeignClient(name = "product-service")
public interface ProductClient {

    @GetMapping("/products/{id}")
    ProductDto getProduct(@PathVariable("id") Long id);
}
