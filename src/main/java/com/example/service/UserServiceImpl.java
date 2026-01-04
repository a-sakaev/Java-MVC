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
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final org.slf4j.Logger log =
            org.slf4j.LoggerFactory.getLogger(UserServiceImpl.class);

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
        User user = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + id + " не найден"));
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setAddress(dto.getAddress());
        return repository.save(user);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Пользователь с id " + id + " не найден");
        }
        repository.deleteById(id);
    }

    public void unlock(Long id){
        User user = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь с id " + id + " не найден"));
        user.setAccountNonLocked(true);
        user.setFailedAttempts(0);
    }

    public void resetFailedAttempts(String username) {
        User user = repository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Пользователь с логином " + username + " не найден"));
        user.setFailedAttempts(0);
        user.setAccountNonLocked(true);
    }

    public void increaseFailedAttemptsAndLockIfNeeded(String username) {
        User user = repository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found: username=" + username));

        int newCount = user.getFailedAttempts() + 1;
        user.setFailedAttempts(newCount);

        if (newCount >= MAX_FAILED_ATTEMPTS) {
            user.setAccountNonLocked(false);
            log.warn("ACCOUNT LOCKED username={} failedAttempts={}", username, newCount);
        }
    }

    private User toEntity(UserDto dto){
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setAddress(dto.getAddress());
        return user;
    }

}


