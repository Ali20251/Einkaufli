package ch.einkaufli.product.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ch.einkaufli.product.dto.ProductRequest;
import ch.einkaufli.product.dto.ProductResponse;
import ch.einkaufli.product.service.NotFoundException;
import ch.einkaufli.product.service.ProductService;

/** Tests only the web layer (URLs, JSON, status codes). ProductService is a mock. */
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    private static final ProductResponse MILCH =
            new ProductResponse(1L, "Milch", "Milchprodukte", new BigDecimal("1.85"), "Liter");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void getAllProductsReturnsList() throws Exception {
        when(productService.findAll()).thenReturn(List.of(MILCH));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Milch"));
    }

    @Test
    void getProductReturnsFieldsThatCartServiceReads() throws Exception {
        when(productService.findById(1L)).thenReturn(MILCH);

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Milch"))
                .andExpect(jsonPath("$.price").value(1.85));
    }

    @Test
    void getUnknownProductReturns404() throws Exception {
        when(productService.findById(99L)).thenThrow(new NotFoundException("Product 99 does not exist"));

        mockMvc.perform(get("/products/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createProductReturns201() throws Exception {
        when(productService.create(any(ProductRequest.class))).thenReturn(MILCH);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Milch\", \"category\": \"Milchprodukte\", \"price\": 1.85, \"unit\": \"Liter\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createWithBlankNameReturns400() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\", \"price\": 1.85}"))
                .andExpect(status().isBadRequest());

        verify(productService, never()).create(any());
    }

    @Test
    void createWithNegativePriceReturns400() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Milch\", \"price\": -1}"))
                .andExpect(status().isBadRequest());

        verify(productService, never()).create(any());
    }

    @Test
    void updateProductReturns200() throws Exception {
        when(productService.update(any(), any(ProductRequest.class))).thenReturn(MILCH);

        mockMvc.perform(put("/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"Milch\", \"price\": 1.85}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Milch"));
    }

    @Test
    void deleteProductReturns204() throws Exception {
        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isNoContent());

        verify(productService).delete(1L);
    }
}
