package ch.einkaufli.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import ch.einkaufli.product.model.Product;
import ch.einkaufli.product.repository.ProductRepository;

/** Integration test: real controller, service, repository and an H2 database. Nothing is mocked. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository repository;

    @Test
    void seedProductsAreListed() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'Milch')]").exists());
    }

    @Test
    void createdProductIsStoredAndCanBeRead() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Butter\", \"category\": \"Milchprodukte\", \"price\": 2.95, \"unit\": \"250 g\"}"))
                .andExpect(status().isCreated());

        Product butter = repository.findAll().stream()
                .filter(product -> product.getName().equals("Butter"))
                .findFirst().orElseThrow();
        assertThat(butter.getPrice()).isEqualByComparingTo("2.95");

        mockMvc.perform(get("/products/" + butter.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Butter"))
                .andExpect(jsonPath("$.price").value(2.95));
    }

    @Test
    void invalidProductIsNotStored() throws Exception {
        long before = repository.count();

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Gratis\", \"price\": 0}"))
                .andExpect(status().isBadRequest());

        assertThat(repository.count()).isEqualTo(before);
    }

    @Test
    void updateChangesPriceInDatabase() throws Exception {
        Product kaese = repository.save(new Product("Käse", "Milchprodukte", new BigDecimal("6.00"), "200 g"));

        mockMvc.perform(put("/products/" + kaese.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Käse\", \"category\": \"Milchprodukte\", \"price\": 6.50, \"unit\": \"200 g\"}"))
                .andExpect(status().isOk());

        assertThat(repository.findById(kaese.getId()).orElseThrow().getPrice()).isEqualByComparingTo("6.50");
    }

    @Test
    void deletedProductIsGone() throws Exception {
        Product reis = repository.save(new Product("Reis", "Vorrat", new BigDecimal("2.40"), "kg"));

        mockMvc.perform(delete("/products/" + reis.getId()))
                .andExpect(status().isNoContent());

        assertThat(repository.existsById(reis.getId())).isFalse();
        mockMvc.perform(get("/products/" + reis.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void unknownProductReturns404() throws Exception {
        mockMvc.perform(get("/products/999999"))
                .andExpect(status().isNotFound());
    }
}
