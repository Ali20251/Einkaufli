package ch.einkaufli.cart;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import ch.einkaufli.cart.client.ProductClient;
import ch.einkaufli.cart.dto.ProductDto;

/**
 * Integration test: whole app + a real PostgreSQL started by Testcontainers (Docker must run).
 * Only product-service is mocked, because it is another service.
 */
@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
@Testcontainers
class CartIntegrationTest {

    // @ServiceConnection sets spring.datasource.url/user/password to this container
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductClient productClient;

    @Test
    void addGetRemoveAndClearCart() throws Exception {
        when(productClient.getProduct(1L)).thenReturn(new ProductDto(1L, "Milch", new BigDecimal("1.60")));
        when(productClient.getProduct(2L)).thenReturn(new ProductDto(2L, "Brot", new BigDecimal("3.50")));

        // add 2 x Milch and 1 x Brot
        addItem("{\"productId\": 1, \"quantity\": 2}");
        addItem("{\"productId\": 2, \"quantity\": 1}");

        mockMvc.perform(get("/cart/anna"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.total").value(6.70));

        // remove Brot
        mockMvc.perform(delete("/cart/anna/items/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.total").value(3.20));

        // clear the cart (what order-service does after an order)
        mockMvc.perform(delete("/cart/anna"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/cart/anna"))
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.total").value(0));
    }

    private void addItem(String json) throws Exception {
        mockMvc.perform(post("/cart/anna/items").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
    }
}
