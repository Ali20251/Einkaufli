package ch.einkaufli.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// "cart-service" is the Eureka name: Feign looks up the address in Eureka
@FeignClient(name = "cart-service")
public interface CartClient {

    @GetMapping("/cart/{customerId}")
    CartDto getCart(@PathVariable("customerId") String customerId);

    @DeleteMapping("/cart/{customerId}")
    void clearCart(@PathVariable("customerId") String customerId);
}
