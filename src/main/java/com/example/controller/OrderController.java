package com.example.controller;

import com.example.dto.OrderDto;
import com.example.service.OrderService;
import com.example.views.Views;
import com.fasterxml.jackson.annotation.JsonView;
import com.example.model.Order;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/{userId}/orders")
public class OrderController {

    private final OrderService service;

    @PreAuthorize("hasAnyRole('USER','MODERATOR','SUPER_ADMIN')")
    @GetMapping
    @JsonView(Views.UserDetails.class)
    public List<Order> getUserOrders(@PathVariable Long userId) {
        return service.getAllByUserId(userId);
    }

    @PreAuthorize("hasAnyRole('USER','MODERATOR','SUPER_ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @JsonView(Views.UserDetails.class)
    public Order createOrder(@PathVariable Long userId, @Valid @RequestBody OrderDto dto) {
        return service.createForUser(userId, dto);
    }

    @PreAuthorize("hasAnyRole('MODERATOR','SUPER_ADMIN')")
    @DeleteMapping("/{orderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrder(@PathVariable Long userId, @PathVariable Long orderId) {
        service.delete(orderId);
    }
    
}
