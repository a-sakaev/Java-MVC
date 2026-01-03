package com.example.service;

import com.example.dto.UserDto;
import com.example.exception.NotFoundException;
import com.example.model.User;
import com.example.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    UserServiceImpl userService;

    @Test
    void getAll_returnsRepositoryList() {
        when(userRepository.findAll()).thenReturn(List.of(new User(), new User()));

        List<User> result = userService.getAll();

        assertThat(result).hasSize(2);
        verify(userRepository).findAll();
    }

    @Test
    void getById_whenMissing_throwsNotFound() {
        when(userRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(10L))
                .isInstanceOf(NotFoundException.class);

        verify(userRepository).findById(10L);
    }

    @Test
    void create_savesMappedEntity() {
        UserDto dto = new UserDto();
        dto.setName("Иван");
        dto.setEmail("ivan@test.com");
        dto.setAddress("Уфа");

        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User created = userService.create(dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        User saved = captor.getValue();
        assertThat(saved.getName()).isEqualTo("Иван");
        assertThat(saved.getEmail()).isEqualTo("ivan@test.com");
        assertThat(saved.getAddress()).isEqualTo("Уфа");

        assertThat(created.getEmail()).isEqualTo("ivan@test.com");
    }
}