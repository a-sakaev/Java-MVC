package com.example.service;

import com.example.dto.ProductDto;
import com.example.model.Product;
import com.example.exception.NotFoundException;
import com.example.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductDto> getAll() {
        return productRepository.findAll().stream().map(this::toDto).toList();
    }

    public ProductDto getById(Long id) {
        return toDto(getEntity(id));
    }

    public ProductDto create(ProductDto dto) {
        Product p = new Product();
        apply(p, dto);
        return toDto(productRepository.save(p));
    }

    public ProductDto update(Long id, ProductDto dto) {
        Product p = getEntity(id);
        apply(p, dto);
        return toDto(productRepository.save(p));
    }

    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new NotFoundException("Продукт не найден: " + id);
        }
        productRepository.deleteById(id);
    }

    private Product getEntity(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Продукт не найден: " + id));
    }

    private void apply(Product p, ProductDto dto) {
        p.setName(dto.name);
        p.setDescription(dto.description);
        p.setPrice(dto.price);
        p.setQuantityInStock(dto.quantityInStock);
    }

    private ProductDto toDto(Product p) {
        ProductDto dto = new ProductDto();
        dto.productId = p.getProductId();
        dto.name = p.getName();
        dto.description = p.getDescription();
        dto.price = p.getPrice();
        dto.quantityInStock = p.getQuantityInStock();
        return dto;
    }
}