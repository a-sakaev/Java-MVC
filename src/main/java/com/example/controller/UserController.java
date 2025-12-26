package com.example.controller;

import com.example.dto.UserDto;
import com.example.model.User;
import com.example.service.UserServiceImpl;
import com.example.views.Views;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserServiceImpl service;

    @GetMapping
    @JsonView(Views.UserSummary.class)
    public List<User> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    @JsonView(Views.UserDetails.class)
    public User getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @JsonView(Views.UserDetails.class)
    public User create(@Valid @RequestBody UserDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    @JsonView(Views.UserDetails.class)
    public User update(@PathVariable Long id, @Valid @RequestBody UserDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
