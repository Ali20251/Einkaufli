package ch.einkaufli.cart.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

import ch.einkaufli.cart.dto.CartResponse;
import ch.einkaufli.cart.service.CartService;
import ch.einkaufli.cart.service.NotFoundException;

/** Tests only the web layer (URLs, JSON, status codes). CartService is a mock. */
@WebMvcTest(CartController.class)
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CartService cartService;

    @Test
    void getEmptyCartReturns200WithTotalZero() throws Exception {
        when(cartService.getCart("anna")).thenReturn(new CartResponse("anna", List.of(), BigDecimal.ZERO));

        mockMvc.perform(get("/cart/anna"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty())
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void addItemWithQuantityZeroReturns400() throws Exception {
        mockMvc.perform(post("/cart/anna/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\": 1, \"quantity\": 0}"))
                .andExpect(status().isBadRequest());

        verify(cartService, never()).addItem(anyString(), any(), anyInt());
    }

    @Test
    void addUnknownProductReturns404() throws Exception {
        when(cartService.addItem("anna", 99L, 1)).thenThrow(new NotFoundException("Product 99 does not exist"));

        mockMvc.perform(post("/cart/anna/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\": 99, \"quantity\": 1}"))
                .andExpect(status().isNotFound());
    }
}
