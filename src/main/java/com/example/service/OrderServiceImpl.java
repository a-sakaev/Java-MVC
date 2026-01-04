package com.example.service;

import com.example.dto.OrderDto;
import com.example.exception.NotFoundException;
import com.example.model.User;
import com.example.repository.OrderRepository;
import com.example.repository.UserRepository;
import com.example.model.Order;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Override
    public List<Order> getAllByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found: id=" + userId);
        }
        return orderRepository.findAllByUserId(userId);
    }

    @Override
    public Order createForUser(Long userId, OrderDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: id=" + userId));

        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(dto.getTotalAmount());
        order.setStatus(dto.getStatus());

        return orderRepository.save(order);
    }

    @Override
    public void delete(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new NotFoundException("Order not found: id=" + orderId);
        }
        orderRepository.deleteById(orderId);
    }
}
