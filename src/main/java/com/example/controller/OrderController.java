package com.example.controller;

import com.example.dto.OrderDto;
import com.example.service.DtoValidator;
import com.example.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final ObjectMapper objectMapper;
    private final DtoValidator dtoValidator;

    public OrderController(OrderService orderService, ObjectMapper objectMapper, DtoValidator dtoValidator) {
        this.orderService = orderService;
        this.objectMapper = objectMapper;
        this.dtoValidator = dtoValidator;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> create(@RequestBody String json) throws Exception {
        OrderDto dto = objectMapper.readValue(json, OrderDto.class);
        dtoValidator.validateOrThrow(dto);

        OrderDto created = orderService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(objectMapper.writeValueAsString(created));
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getOne(@PathVariable Long id) throws Exception {
        return objectMapper.writeValueAsString(orderService.getById(id));
    }
}