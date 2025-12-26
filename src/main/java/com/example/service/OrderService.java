package com.example.service;

import com.example.dto.OrderDto;
import com.example.model.Order;

import java.util.List;

public interface OrderService {
    List<Order> getAllByUserId(Long userId);
    Order createForUser(Long userId, OrderDto dto);
    void delete(Long orderId);
}
