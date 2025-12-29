package com.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookDto(
        Long id,
        @NotBlank String title,
        Integer year,
        @NotNull Long authorId,
        String authorName
) {}