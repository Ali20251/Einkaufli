package ch.einkaufli.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;

/** Checks that application.yml defines one route per service with a load-balanced URI. */
@SpringBootTest(properties = "eureka.client.enabled=false")
class GatewayRoutesTests {

    @Autowired
    private RouteLocator routeLocator;

    @Test
    void allServiceRoutesAreConfigured() {
        Map<String, URI> routes = routeLocator.getRoutes()
                .collectMap(Route::getId, Route::getUri)
                .block();

        assertThat(routes).containsExactlyInAnyOrderEntriesOf(Map.of(
                "product-service", URI.create("lb://product-service"),
                "cart-service", URI.create("lb://cart-service"),
                "order-service", URI.create("lb://order-service"),
                "inventory-service", URI.create("lb://inventory-service"),
                "delivery-service", URI.create("lb://delivery-service")));
    }
}
