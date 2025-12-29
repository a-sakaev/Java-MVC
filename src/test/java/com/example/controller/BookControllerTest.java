package com.example.controller;

import com.example.dto.BookDto;
import com.example.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean BookService service;

    @Test
    void getAll_shouldReturnPage() throws Exception {
        BookDto b1 = new BookDto(1L, "Book 1", 2001, 10L, "Author");
        BookDto b2 = new BookDto(2L, "Book 2", 2002, 10L, "Author");

        Page<BookDto> page = new PageImpl<>(List.of(b1, b2), PageRequest.of(0, 2), 5);
        when(service.getAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/books")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    void getOne_shouldReturnBook() throws Exception {
        BookDto dto = new BookDto(1L, "Book 1", 2001, 10L, "Author");
        when(service.getById(1L)).thenReturn(dto);

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Book 1"));
    }

    @Test
    void create_shouldReturn201() throws Exception {
        BookDto req = new BookDto(null, "New", 2020, 10L, null);
        BookDto created = new BookDto(5L, "New", 2020, 10L, "Author");

        when(service.create(any(BookDto.class))).thenReturn(created);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.title").value("New"));
    }

    @Test
    void update_shouldReturnBook() throws Exception {
        BookDto req = new BookDto(null, "Upd", 2021, 10L, null);
        BookDto updated = new BookDto(1L, "Upd", 2021, 10L, "Author");

        when(service.update(eq(1L), any(BookDto.class))).thenReturn(updated);

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Upd"));
    }

    @Test
    void delete_shouldReturn204() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent());
    }
}