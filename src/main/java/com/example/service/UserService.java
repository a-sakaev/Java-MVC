package com.example.service;

import com.example.dto.UserDto;
import com.example.model.User;

import java.util.List;

public interface UserService {

    List<User> getAll();
    User getById(Long id);
    User create(UserDto dto);
    User update(Long id, UserDto dto);
    void delete(Long id);

}
