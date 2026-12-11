package ch.einkaufli.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "delivery-service")
public interface DeliveryClient {

    // Throws an exception if delivery-service is down, slow or answers 4xx/5xx
    @PostMapping("/delivery/bookings")
    void bookSlot(@RequestBody BookingRequest request);
}
