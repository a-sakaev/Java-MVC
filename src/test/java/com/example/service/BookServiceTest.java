package com.example.service;

import com.example.dto.BookDto;
import com.example.exception.ResourceNotFoundException;
import com.example.model.Author;
import com.example.model.Book;
import com.example.repository.AuthorRepository;
import com.example.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    BookRepository bookRepository;
    @Mock
    AuthorRepository authorRepository;
    @InjectMocks
    BookService service;

    @Test
    void create_whenAuthorNotFound_shouldThrow() {
        BookDto req = new BookDto(null, "Книга", 2020, 10L, null);
        when(authorRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.create(req));

        verify(authorRepository).findById(10L);
        verifyNoInteractions(bookRepository);
    }

    @Test
    void create_whenOk_shouldSave() {
        Author a = Author.builder().id(10L).fullName("Автор").build();
        BookDto req = new BookDto(null, "Книга", 2020, 10L, null);

        when(authorRepository.findById(10L)).thenReturn(Optional.of(a));

        // bookRepository.save(...) вернёт Book уже с id
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            b.setId(5L);
            return b;
        });

        BookDto created = service.create(req);

        assertThat(created.id()).isEqualTo(5L);
        assertThat(created.authorName()).isEqualTo("Автор");

        verify(authorRepository).findById(10L);
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void update_whenBookNotFound_shouldThrow() {
        BookDto req = new BookDto(null, "Новая книга", 2021, 10L, null);
        when(bookRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.update(1L, req));

        verify(bookRepository).findById(1L);
        verifyNoInteractions(authorRepository);
    }

    @Test
    void update_whenAuthorNotFound_shouldThrow() {
        Author existingAuthor = Author.builder().id(99L).fullName("Старая книга").build();
        Book book = Book.builder().id(1L).title("Старая книга").year(2000).author(existingAuthor).build();
        BookDto req = new BookDto(null, "Новая книга", 2021, 10L, null);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(authorRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.update(1L, req));

        verify(bookRepository).findById(1L);
        verify(authorRepository).findById(10L);
        verify(bookRepository, never()).save(any()); // в твоём update save не вызывается
    }

    @Test
    void delete_whenNotExists_shouldThrowAndNotDelete() {
        when(bookRepository.existsById(1L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.delete(1L));

        verify(bookRepository).existsById(1L);
        verify(bookRepository, never()).deleteById(anyLong());
    }

    @Test
    void delete_whenExists_shouldDelete() {
        when(bookRepository.existsById(1L)).thenReturn(true);
        doNothing().when(bookRepository).deleteById(1L);

        service.delete(1L);

        verify(bookRepository).existsById(1L);
        verify(bookRepository).deleteById(1L);
    }

    @Test
    void getAll_shouldMapToDto() {
        Author a = Author.builder().id(10L).fullName("Автор").build();
        Book b = Book.builder().id(1L).title("Книга 1").year(2001).author(a).build();

        Pageable pageable = PageRequest.of(0, 2);
        when(bookRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(b), pageable, 1));

        Page<BookDto> result = service.getAll(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).authorName()).isEqualTo("Автор");
        verify(bookRepository).findAll(pageable);
    }
}