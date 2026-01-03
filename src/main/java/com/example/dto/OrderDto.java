package com.example.dto;

import com.example.model.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderDto {

    @NotNull
    @Positive
    private BigDecimal totalAmount;

    @NotNull
    private OrderStatus status;

}
