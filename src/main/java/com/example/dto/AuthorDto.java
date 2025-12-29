package com.example.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthorDto(
        Long id, @NotBlank String fullName
) {
}
