package com.example.service;

import com.example.dto.CustomerDto;
import com.example.dto.OrderDto;
import com.example.model.*;
import com.example.exception.NotFoundException;
import com.example.repository.CustomerRepository;
import com.example.repository.OrderRepository;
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
class OrderServiceTest {

    @Mock OrderRepository orderRepository;
    @Mock ProductRepository productRepository;
    @Mock CustomerRepository customerRepository;

    @InjectMocks OrderService orderService;

    @Test
    void create_whenCustomerExists_createsOrder() {
        OrderDto dto = new OrderDto();
        dto.shippingAddress = "Ufa";
        dto.productIds = List.of(1L, 2L);

        CustomerDto cdto = new CustomerDto();
        cdto.email = "a@a.ru";
        cdto.firstName = "A";
        cdto.lastName = "B";
        cdto.contactNumber = "123";
        dto.customer = cdto;

        Customer existing = new Customer();
        existing.setCustomerId(10L);
        existing.setEmail("a@a.ru");

        Product p1 = new Product(); p1.setProductId(1L); p1.setPrice(new BigDecimal("10.00"));
        Product p2 = new Product(); p2.setProductId(2L); p2.setPrice(new BigDecimal("20.00"));

        when(customerRepository.findByEmail("a@a.ru")).thenReturn(Optional.of(existing));
        when(productRepository.findAllById(dto.productIds)).thenReturn(List.of(p1, p2));

        // имитируем save: возвращаем объект с id
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setOrderId(100L);
            return o;
        });

        OrderDto created = orderService.create(dto);

        assertNotNull(created.orderId);
        assertEquals(List.of(1L, 2L), created.productIds);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void create_whenSomeProductsMissing_throwsNotFound() {
        OrderDto dto = new OrderDto();
        dto.shippingAddress = "Ufa";
        dto.productIds = List.of(1L, 2L);

        CustomerDto cdto = new CustomerDto();
        cdto.email = "x@x.ru";
        cdto.firstName = "X";
        cdto.lastName = "Y";
        cdto.contactNumber = "999";
        dto.customer = cdto;

        when(customerRepository.findByEmail("x@x.ru")).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        // вернули только 1 продукт вместо 2
        when(productRepository.findAllById(dto.productIds)).thenReturn(List.of(new Product()));

        assertThrows(NotFoundException.class, () -> orderService.create(dto));
    }
}