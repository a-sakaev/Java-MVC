package com.example.service;

import com.example.dto.BookDto;
import com.example.exception.ResourceNotFoundException;
import com.example.model.Author;
import com.example.model.Book;
import com.example.repository.AuthorRepository;
import com.example.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookService {
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public Page<BookDto> getAll(Pageable pageable) {
        return bookRepository.findAll(pageable).map(this::toResponse);
    }

    public BookDto getById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
        return toResponse(book);
    }

    @Transactional
    public BookDto create(BookDto req) {
        Author author = authorRepository.findById(req.authorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author not found: " + req.authorId()));

        Book saved = bookRepository.save(Book.builder()
                .title(req.title())
                .year(req.year())
                .author(author)
                .build());

        return toResponse(saved);
    }

    @Transactional
    public BookDto update(Long id, BookDto req) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));

        Author author = authorRepository.findById(req.authorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author not found: " + req.authorId()));

        book.setTitle(req.title());
        book.setYear(req.year());
        book.setAuthor(author);

        return toResponse(book);
    }

    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found: " + id);
        }
        bookRepository.deleteById(id);
    }

    private BookDto toResponse(Book book) {
        return new BookDto(
                book.getId(),
                book.getTitle(),
                book.getYear(),
                book.getAuthor().getId(),
                book.getAuthor().getFullName()
        );
    }
}