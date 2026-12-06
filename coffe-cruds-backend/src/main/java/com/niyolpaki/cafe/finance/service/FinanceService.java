package com.niyolpaki.cafe.finance.service;

import com.niyolpaki.cafe.finance.dto.FinanceReport;
import com.niyolpaki.cafe.finance.dto.FixedExpenseRequest;
import com.niyolpaki.cafe.finance.dto.FixedExpenseView;

import java.time.LocalDate;
import java.util.List;

public interface FinanceService {
    FinanceReport indicators(LocalDate from, LocalDate to);
    List<FixedExpenseView> expenses(LocalDate from, LocalDate to);
    FixedExpenseView addExpense(FixedExpenseRequest request);
}
