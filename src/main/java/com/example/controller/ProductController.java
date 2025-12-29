package com.example.controller;

import com.example.dto.ProductDto;
import com.example.service.DtoValidator;
import com.example.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final ObjectMapper objectMapper;
    private final DtoValidator dtoValidator;

    public ProductController(ProductService productService, ObjectMapper objectMapper, DtoValidator dtoValidator) {
        this.productService = productService;
        this.objectMapper = objectMapper;
        this.dtoValidator = dtoValidator;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public String getAll() throws Exception {
        return objectMapper.writeValueAsString(productService.getAll());
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getOne(@PathVariable Long id) throws Exception {
        return objectMapper.writeValueAsString(productService.getById(id));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> create(@RequestBody String json) throws Exception {
        ProductDto dto = objectMapper.readValue(json, ProductDto.class);
        dtoValidator.validateOrThrow(dto);

        ProductDto created = productService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(objectMapper.writeValueAsString(created));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public String update(@PathVariable Long id, @RequestBody String json) throws Exception {
        ProductDto dto = objectMapper.readValue(json, ProductDto.class);
        dtoValidator.validateOrThrow(dto);

        return objectMapper.writeValueAsString(productService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}