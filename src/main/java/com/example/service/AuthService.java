package com.example.service;

import com.example.dto.RegisterRequest;
import com.example.model.Role;
import com.example.model.User;
import com.example.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder encoder;

    @Transactional
    public void register(RegisterRequest request){
        if (repository.existsByUsername(request.username())){
            throw new IllegalArgumentException("Пользователь уже существует");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setPassword(encoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setAccountNonLocked(true);
        user.setName(request.name());
        user.setEmail(request.email());
        user.setAddress(request.address());

        repository.save(user);
    }

}
