package com.example.controller;

import com.example.dto.ProductDto;
import com.example.service.DtoValidator;
import com.example.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper; // удобно для подготовки JSON и парсинга [web:174]

    @MockBean ProductService productService;
    @MockBean DtoValidator dtoValidator;

    @Test
    void getAll_returns200AndJson() throws Exception {
        ProductDto dto = new ProductDto();
        dto.productId = 1L;
        dto.name = "Mouse";
        dto.price = new BigDecimal("1200.00");
        dto.quantityInStock = 3;

        when(productService.getAll()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/products").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(productService).getAll();
    }

    @Test
    void create_returns201() throws Exception {
        ProductDto created = new ProductDto();
        created.productId = 1L;
        created.name = "Mouse";
        created.price = new BigDecimal("1200.00");
        created.quantityInStock = 3;

        when(productService.create(any(ProductDto.class))).thenReturn(created);
        doNothing().when(dtoValidator).validateOrThrow(any(ProductDto.class));

        String json = """
                {"name":"Mouse","description":"Wireless","price":1200.00,"quantityInStock":3}
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verify(productService).create(any(ProductDto.class));
        verify(dtoValidator).validateOrThrow(any(ProductDto.class));
    }
}