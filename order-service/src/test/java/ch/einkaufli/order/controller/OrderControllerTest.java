package ch.einkaufli.order.controller;

import static org.mockito.ArgumentMatchers.any;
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

import ch.einkaufli.order.dto.PlaceOrderRequest;
import ch.einkaufli.order.model.Order;
import ch.einkaufli.order.service.EmptyCartException;
import ch.einkaufli.order.service.OrderNotFoundException;
import ch.einkaufli.order.service.OrderService;

/** Tests only the web layer: JSON in/out and status codes. OrderService is a mock. */
@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void postOrder_returns201_withStatusCreated() throws Exception {
        when(orderService.placeOrder(any(PlaceOrderRequest.class)))
                .thenReturn(new Order("anna", 7L, List.of(), new BigDecimal("3.90")));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"anna\",\"slotId\":7}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.customerId").value("anna"));
    }

    @Test
    void postOrder_withoutCustomerId_returns400() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"slotId\":7}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postOrder_withEmptyCart_returns400() throws Exception {
        when(orderService.placeOrder(any(PlaceOrderRequest.class))).thenThrow(new EmptyCartException("anna"));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"anna\",\"slotId\":7}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getOrder_unknownId_returns404() throws Exception {
        when(orderService.getOrder(99L)).thenThrow(new OrderNotFoundException(99L));

        mockMvc.perform(get("/orders/99"))
                .andExpect(status().isNotFound());
    }
}
