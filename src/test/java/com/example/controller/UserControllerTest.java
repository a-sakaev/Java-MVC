package com.example.controller;

import com.example.config.JwtAuthenticationFilter;
import com.example.config.SecurityConfig;
import com.example.exception.GlobalExceptionHandler;
import com.example.model.Order;
import com.example.model.OrderStatus;
import com.example.model.User;
import com.example.service.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = UserController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        },
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = SecurityConfig.class),
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class)
        }
)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    UserServiceImpl userService;

    @Test
    void getAll_usesUserSummaryView_ordersNotPresent() throws Exception {
        User u = new User();
        u.setId(1L);
        u.setName("Иван");
        u.setEmail("ivan@test.com");
        u.setAddress("Уфа");

        Order o = new Order();
        o.setId(100L);
        o.setTotalAmount(new BigDecimal("10.00"));
        o.setStatus(OrderStatus.NEW);
        u.setOrders(List.of(o));

        when(userService.getAll()).thenReturn(List.of(u));

        mockMvc.perform(get("/api/users").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Иван"))
                .andExpect(jsonPath("$[0].email").value("ivan@test.com"))
                .andExpect(jsonPath("$[0].address").doesNotExist())
                .andExpect(jsonPath("$[0].orders").doesNotExist());

        verify(userService).getAll();
    }

    @Test
    void getById_usesUserDetailsView_ordersPresent() throws Exception {
        User u = new User();
        u.setId(1L);
        u.setName("Иван");
        u.setEmail("ivan@test.com");
        u.setAddress("Уфа");

        Order o = new Order();
        o.setId(100L);
        o.setTotalAmount(new BigDecimal("10.00"));
        o.setStatus(OrderStatus.NEW);
        u.setOrders(List.of(o));

        when(userService.getById(1L)).thenReturn(u);

        mockMvc.perform(get("/api/users/1").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.address").value("Уфа"))
                .andExpect(jsonPath("$.orders").isArray())
                .andExpect(jsonPath("$.orders[0].id").value(100))
                .andExpect(jsonPath("$.orders[0].totalAmount").value(10.00))
                .andExpect(jsonPath("$.orders[0].status").value("NEW"));

        verify(userService).getById(1L);
    }

    @Test
    void create_whenInvalid_returns400_withFieldErrors() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors").exists());

        verifyNoInteractions(userService);
    }
}
