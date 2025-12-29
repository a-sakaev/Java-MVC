package com.example.service;

import com.example.dto.ProductDto;
import com.example.model.Product;
import com.example.exception.NotFoundException;
import com.example.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository productRepository;

    @InjectMocks
    ProductService productService;

    @Test
    void getById_whenExists_returnsDto() {
        Product p = new Product();
        p.setProductId(1L);
        p.setName("Сыр");
        p.setDescription("Голландский");
        p.setPrice(new BigDecimal("600.00"));
        p.setQuantityInStock(3);

        when(productRepository.findById(1L)).thenReturn(Optional.of(p));

        ProductDto dto = productService.getById(1L);

        assertEquals(1L, dto.productId);
        assertEquals("Сыр", dto.name);
        verify(productRepository).findById(1L);
    }

    @Test
    void getById_whenNotExists_throwsNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> productService.getById(99L));
    }

    @Test
    void getAll_returnsList() {
        when(productRepository.findAll()).thenReturn(List.of(new Product(), new Product()));
        List<ProductDto> result = productService.getAll();
        assertEquals(2, result.size());
        verify(productRepository).findAll();
    }

    @Test
    void delete_whenNotExists_throwsNotFound() {
        when(productRepository.existsById(5L)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> productService.delete(5L));
    }
}