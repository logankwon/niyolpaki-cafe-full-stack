package com.niyolpaki.cafe.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FixedExpenseView(Long id, String name, BigDecimal amount, LocalDate incurredOn) {
}
