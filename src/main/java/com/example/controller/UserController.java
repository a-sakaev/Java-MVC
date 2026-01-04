package com.example.controller;

import com.example.dto.UserDto;
import com.example.model.User;
import com.example.service.UserServiceImpl;
import com.example.views.Views;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserServiceImpl service;

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping
    @JsonView(Views.UserSummary.class)
    public List<User> getAll() {
        return service.getAll();
    }

    @PreAuthorize("hasAnyRole('USER','MODERATOR','SUPER_ADMIN')")
    @GetMapping("/{id}")
    @JsonView(Views.UserDetails.class)
    public User getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @JsonView(Views.UserDetails.class)
    public User create(@Valid @RequestBody UserDto dto) {
        return service.create(dto);
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PutMapping("/{id}")
    @JsonView(Views.UserDetails.class)
    public User update(@PathVariable Long id, @Valid @RequestBody UserDto dto) {
        return service.update(id, dto);
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PatchMapping("/{id}/unlock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlock(@PathVariable Long id) {
        service.unlock(id);
    }

}
