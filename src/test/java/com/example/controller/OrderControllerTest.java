package com.example.controller;

import com.example.exception.GlobalExceptionHandler;
import com.example.model.Order;
import com.example.model.OrderStatus;
import com.example.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@Import(GlobalExceptionHandler.class)
class OrderControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    OrderService service;

    @Test
    void getUserOrders_returnsList() throws Exception {
        Order o = new Order();
        o.setId(100L);
        o.setTotalAmount(new BigDecimal("10.00"));
        o.setStatus(OrderStatus.NEW);

        when(service.getAllByUserId(1L)).thenReturn(List.of(o));

        mockMvc.perform(get("/api/users/1/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(100))
                // надёжнее как строка, чтобы не бодаться с Double/BigDecimal
                .andExpect(jsonPath("$[0].totalAmount").value("10.00"))
                .andExpect(jsonPath("$[0].status").value("NEW"));
    }

    @Test
    void createOrder_whenValid_returns201_andBody() throws Exception {
        Order created = new Order();
        created.setId(200L);
        created.setTotalAmount(new BigDecimal("99.99"));
        created.setStatus(OrderStatus.PAID);

        // service.createForUser(userId, dto) -> возвращает Order
        when(service.createForUser(eq(1L), org.mockito.ArgumentMatchers.any()))
                .thenReturn(created);

        String json = """
                {
                  "totalAmount": 99.99,
                  "status": "PAID"
                }
                """;

        mockMvc.perform(post("/api/users/1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(200))
                .andExpect(jsonPath("$.totalAmount").value("99.99"))
                .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    void createOrder_whenInvalid_returns400() throws Exception {
        mockMvc.perform(post("/api/users/1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors").exists());
    }

    @Test
    void deleteOrder_returns204() throws Exception {
        doNothing().when(service).delete(10L);

        mockMvc.perform(delete("/api/users/1/orders/10"))
                .andExpect(status().isNoContent());
    }
}