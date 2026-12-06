package com.niyolpaki.cafe.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FinanceReport(LocalDate from, LocalDate to, List<FinanceIndicator> indicators) {

    public record FinanceIndicator(String code, String label, String formula, BigDecimal value, String unit) {
    }
}
