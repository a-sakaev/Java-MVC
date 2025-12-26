package com.example.service;

import com.example.dto.UserDto;
import com.example.exception.NotFoundException;
import com.example.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.example.model.User;


import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repository;


    @Override
    public List<User> getAll() {
        return repository.findAll();
    }

    @Override
    public User getById(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new NotFoundException("Пользователь с id " + id + " не найден")
        );
    }

    @Override
    public User create(UserDto dto) {
        return repository.save(toEntity(dto));
    }

    @Override
    public User update(Long id, UserDto dto) {
        return repository.save(toEntity(dto));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("User not found: id=" + id);
        }
        repository.deleteById(id);
    }

    private User toEntity(UserDto dto){
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setAddress(dto.getAddress());
        return user;
    }

}


