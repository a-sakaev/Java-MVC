package com.example.service;

import com.example.exception.BadRequestException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DtoValidator {
    private final Validator validator;

    public DtoValidator(Validator validator) {
        this.validator = validator;
    }

    public <T> void validateOrThrow(T dto) {
        Set<ConstraintViolation<T>> v = validator.validate(dto);
        if (!v.isEmpty()) {
            String msg = v.stream()
                    .map(e -> e.getPropertyPath() + ": " + e.getMessage())
                    .collect(Collectors.joining("; "));
            throw new BadRequestException(msg);
        }
    }
}