package com.niyolpaki.cafe.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FixedExpenseRequest(
        @NotBlank String name,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull LocalDate incurredOn
) {
}
