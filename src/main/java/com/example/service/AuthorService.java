package com.example.service;

import com.example.dto.AuthorDto;
import com.example.exception.ResourceNotFoundException;
import com.example.model.Author;
import com.example.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private final AuthorRepository authorRepository;

    public List<AuthorDto> getAll() {
        return authorRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public AuthorDto getById(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found: " + id));
        return toDto(author);
    }

    @Transactional
    public AuthorDto create(AuthorDto dto) {
        Author saved = authorRepository.save(
                Author.builder()
                        .fullName(dto.fullName())
                        .build()
        );
        return toDto(saved);
    }

    private AuthorDto toDto(Author a) {
        return new AuthorDto(a.getId(), a.getFullName());
    }
}