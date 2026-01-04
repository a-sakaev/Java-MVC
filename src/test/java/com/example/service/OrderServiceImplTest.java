package com.example.service;

import com.example.dto.OrderDto;
import com.example.exception.NotFoundException;
import com.example.model.Order;
import com.example.model.OrderStatus;
import com.example.model.User;
import com.example.repository.OrderRepository;
import com.example.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    OrderRepository orderRepository;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    OrderServiceImpl orderService;

    @Test
    void getAllByUserId_whenUserMissing_throwsNotFound() {
        when(userRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> orderService.getAllByUserId(1L))
                .isInstanceOf(NotFoundException.class);

        verify(userRepository).existsById(1L);
        verifyNoInteractions(orderRepository);
    }

    @Test
    void getAllByUserId_returnsOrders() {
        when(userRepository.existsById(1L)).thenReturn(true);

        Order o1 = new Order(); o1.setId(10L);
        Order o2 = new Order(); o2.setId(11L);
        when(orderRepository.findAllByUserId(1L)).thenReturn(List.of(o1, o2));

        List<Order> result = orderService.getAllByUserId(1L);

        assertThat(result).hasSize(2);
        verify(orderRepository).findAllByUserId(1L);
    }

    @Test
    void createForUser_savesOrderWithUserAndFields() {
        User user = new User();
        user.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDto dto = new OrderDto();
        dto.setTotalAmount(new BigDecimal("10.00"));
        dto.setStatus(OrderStatus.NEW);

        Order created = orderService.createForUser(1L, dto);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        Order saved = captor.getValue();

        assertThat(saved.getUser()).isSameAs(user);
        assertThat(saved.getTotalAmount()).isEqualByComparingTo("10.00");
        assertThat(saved.getStatus()).isEqualTo(OrderStatus.NEW);

        assertThat(created.getStatus()).isEqualTo(OrderStatus.NEW);
    }
}