package com.example.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class OrderDto {

    public Long orderId;

    @NotNull
    @Valid
    public CustomerDto customer;

    @NotEmpty
    public List<Long> productIds;

    @NotBlank
    public String shippingAddress;
}