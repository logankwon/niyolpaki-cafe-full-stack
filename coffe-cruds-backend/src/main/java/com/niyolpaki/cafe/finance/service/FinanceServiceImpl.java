package com.niyolpaki.cafe.finance.service;

import com.niyolpaki.cafe.exception.HandledException;
import com.niyolpaki.cafe.finance.FinanceCalculator;
import com.niyolpaki.cafe.finance.dao.FixedExpenseRepository;
import com.niyolpaki.cafe.finance.dto.FinanceReport;
import com.niyolpaki.cafe.finance.dto.FixedExpenseRequest;
import com.niyolpaki.cafe.finance.dto.FixedExpenseView;
import com.niyolpaki.cafe.finance.entity.FixedExpense;
import com.niyolpaki.cafe.utilities.BusinessClock;
import com.niyolpaki.cafe.sales.dao.SalesOrderRepository;
import com.niyolpaki.cafe.sales.entity.OrderStatus;
import com.niyolpaki.cafe.sales.entity.SalesOrder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class FinanceServiceImpl implements FinanceService {

    private final SalesOrderRepository salesOrderRepository;
    private final FixedExpenseRepository fixedExpenseRepository;

    public FinanceServiceImpl(SalesOrderRepository salesOrderRepository, FixedExpenseRepository fixedExpenseRepository) {
        this.salesOrderRepository = salesOrderRepository;
        this.fixedExpenseRepository = fixedExpenseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public FinanceReport indicators(LocalDate from, LocalDate to) {
        LocalDate[] period = normalize(from, to);
        List<SalesOrder> paid = salesOrderRepository.findByStatusAndPeriod(
                OrderStatus.PAGADA,
                BusinessClock.startOf(period[0]),
                BusinessClock.startOf(period[1].plusDays(1))
        );
        BigDecimal sales = paid.stream().map(SalesOrder::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cogs = paid.stream().map(SalesOrder::getCogsAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal taxes = paid.stream().map(SalesOrder::getTaxAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal fixed = fixedExpenseRepository.sumActiveBetween(period[0], period[1]);
        FinanceCalculator.Result result = FinanceCalculator.calculate(sales, cogs, fixed, taxes);
        List<FinanceReport.FinanceIndicator> indicators = List.of(
                indicator("SALES", "Ventas totales", "Suma de ventas", result.sales(), "MXN"),
                indicator("COGS", "Costo de ventas (COGS)", "Materias primas consumidas", result.cogs(), "MXN"),
                indicator("GROSS_PROFIT", "Utilidad bruta", "Ventas − Costo de ventas", result.grossProfit(), "MXN"),
                indicator("GROSS_MARGIN", "Margen bruto (%)", "Utilidad bruta / Ventas × 100", result.grossMargin(), "PERCENT"),
                indicator("FIXED_EXPENSES", "Gastos fijos", "Suma de gastos fijos", result.fixedExpenses(), "MXN"),
                indicator("OPERATING_PROFIT", "Utilidad operativa", "Utilidad bruta − Gastos operativos", result.operatingProfit(), "MXN"),
                indicator("OPERATING_MARGIN", "Margen operativo (%)", "Utilidad operativa / Ventas × 100", result.operatingMargin(), "PERCENT"),
                indicator("NET_PROFIT", "Utilidad neta", "Ingresos − todos los costos y gastos, impuestos incluidos", result.netProfit(), "MXN"),
                indicator("NET_MARGIN", "Margen neto (%)", "Utilidad neta / Ventas × 100", result.netMargin(), "PERCENT")
        );
        return new FinanceReport(period[0], period[1], indicators);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FixedExpenseView> expenses(LocalDate from, LocalDate to) {
        LocalDate[] period = normalize(from, to);
        return fixedExpenseRepository
                .findByActiveTrueAndIncurredOnGreaterThanEqualAndIncurredOnLessThanEqualOrderByIncurredOnDesc(period[0], period[1])
                .stream()
                .map(expense -> new FixedExpenseView(expense.getId(), expense.getName(), expense.getAmount(), expense.getIncurredOn()))
                .toList();
    }

    @Override
    @Transactional
    public FixedExpenseView addExpense(FixedExpenseRequest request) {
        FixedExpense expense = new FixedExpense();
        expense.setName(request.name().trim());
        expense.setAmount(request.amount());
        expense.setIncurredOn(request.incurredOn());
        expense.setActive(true);
        FixedExpense saved = fixedExpenseRepository.save(expense);
        return new FixedExpenseView(saved.getId(), saved.getName(), saved.getAmount(), saved.getIncurredOn());
    }

    private FinanceReport.FinanceIndicator indicator(String code, String label, String formula, BigDecimal value, String unit) {
        return new FinanceReport.FinanceIndicator(code, label, formula, value, unit);
    }

    private LocalDate[] normalize(LocalDate from, LocalDate to) {
        LocalDate start = from == null ? LocalDate.now().withDayOfMonth(1) : from;
        LocalDate end = to == null ? LocalDate.now() : to;
        if (end.isBefore(start)) {
            throw new HandledException("PERIODO_INVALIDO", "La fecha final no puede ser anterior a la inicial");
        }
        return new LocalDate[]{start, end};
    }
}
