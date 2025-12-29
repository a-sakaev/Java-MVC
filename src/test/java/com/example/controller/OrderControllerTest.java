package com.example.controller;

import com.example.dto.CustomerDto;
import com.example.dto.OrderDto;
import com.example.service.DtoValidator;
import com.example.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper; // можно парсить/собирать JSON [web:174]

    @MockBean OrderService orderService;
    @MockBean DtoValidator dtoValidator;

    @Test
    void create_returns201() throws Exception {
        OrderDto created = new OrderDto();
        created.orderId = 100L;
        created.shippingAddress = "Ufa";
        created.productIds = List.of(1L, 2L);

        CustomerDto c = new CustomerDto();
        c.email = "a@a.ru";
        c.firstName = "A";
        c.lastName = "B";
        c.contactNumber = "123";
        created.customer = c;

        when(orderService.create(any(OrderDto.class))).thenReturn(created);
        doNothing().when(dtoValidator).validateOrThrow(any(OrderDto.class));

        String json = """
            {
              "customer": {"firstName":"A","lastName":"B","email":"a@a.ru","contactNumber":"123"},
              "productIds":[1,2],
              "shippingAddress":"Ufa"
            }
            """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(orderService).create(any(OrderDto.class));
        verify(dtoValidator).validateOrThrow(any(OrderDto.class));
    }
}