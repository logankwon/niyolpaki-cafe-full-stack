package com.niyolpaki.cafe.finance.controller;

import com.niyolpaki.cafe.finance.dto.FinanceReport;
import com.niyolpaki.cafe.finance.dto.FixedExpenseRequest;
import com.niyolpaki.cafe.finance.dto.FixedExpenseView;
import com.niyolpaki.cafe.finance.service.FinanceService;
import com.niyolpaki.cafe.utilities.ApiEnvelope;
import com.niyolpaki.cafe.utilities.ResponseHandler;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/coffeecore/finance")
@PreAuthorize("@access.allow('FINANZAS')")
public class FinanceController {

    private final FinanceService financeService;
    private final ResponseHandler responseHandler;

    public FinanceController(FinanceService financeService, ResponseHandler responseHandler) {
        this.financeService = financeService;
        this.responseHandler = responseHandler;
    }

    @GetMapping("/indicators")
    public ResponseEntity<ApiEnvelope<FinanceReport>> indicators(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return responseHandler.ok(financeService.indicators(from, to));
    }

    @GetMapping("/expenses")
    public ResponseEntity<ApiEnvelope<List<FixedExpenseView>>> expenses(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return responseHandler.ok(financeService.expenses(from, to));
    }

    @PostMapping("/expenses")
    public ResponseEntity<ApiEnvelope<FixedExpenseView>> addExpense(@Valid @RequestBody FixedExpenseRequest request) {
        return responseHandler.ok("Gasto fijo registrado", financeService.addExpense(request));
    }
}
