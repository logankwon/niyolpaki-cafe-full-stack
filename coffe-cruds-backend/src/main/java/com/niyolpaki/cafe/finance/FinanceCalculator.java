package com.niyolpaki.cafe.finance;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Indicadores del periodo. Los gastos operativos del margen operativo
 * son los gastos fijos del mismo periodo. La utilidad neta resta también el impuesto.
 */
public final class FinanceCalculator {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private FinanceCalculator() {
    }

    public record Result(
            BigDecimal sales,
            BigDecimal cogs,
            BigDecimal grossProfit,
            BigDecimal grossMargin,
            BigDecimal fixedExpenses,
            BigDecimal operatingProfit,
            BigDecimal operatingMargin,
            BigDecimal taxes,
            BigDecimal netProfit,
            BigDecimal netMargin
    ) {
    }

    public static Result calculate(BigDecimal sales, BigDecimal cogs, BigDecimal fixedExpenses, BigDecimal taxes) {
        BigDecimal safeSales = money(sales);
        BigDecimal safeCogs = money(cogs);
        BigDecimal safeFixed = money(fixedExpenses);
        BigDecimal safeTaxes = money(taxes);
        BigDecimal gross = safeSales.subtract(safeCogs);
        BigDecimal operating = gross.subtract(safeFixed);
        BigDecimal net = safeSales.subtract(safeCogs).subtract(safeFixed).subtract(safeTaxes);
        return new Result(
                safeSales,
                safeCogs,
                gross,
                percent(gross, safeSales),
                safeFixed,
                operating,
                percent(operating, safeSales),
                safeTaxes,
                net,
                percent(net, safeSales)
        );
    }

    private static BigDecimal money(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal percent(BigDecimal part, BigDecimal sales) {
        if (sales.signum() == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return part.multiply(HUNDRED).divide(sales, 2, RoundingMode.HALF_UP);
    }
}
