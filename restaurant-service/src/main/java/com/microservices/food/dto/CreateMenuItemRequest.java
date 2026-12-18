package com.microservices.food.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import org.antlr.v4.runtime.misc.NotNull;

import java.math.BigDecimal;

public record CreateMenuItemRequest(
            @NotBlank String name,
            @NotNull @DecimalMin("1.00") BigDecimal unitPrice
    ) {}