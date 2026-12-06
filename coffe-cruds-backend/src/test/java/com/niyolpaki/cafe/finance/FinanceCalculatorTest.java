package com.niyolpaki.cafe.finance;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FinanceCalculatorTest {

    @Test
    void aplicaLasFormulasDelPeriodo() {
        FinanceCalculator.Result result = FinanceCalculator.calculate(
                new BigDecimal("1000.00"),
                new BigDecimal("400.00"),
                new BigDecimal("150.00"),
                new BigDecimal("160.00")
        );

        assertEquals(new BigDecimal("600.00"), result.grossProfit());
        assertEquals(new BigDecimal("60.00"), result.grossMargin());
        assertEquals(new BigDecimal("450.00"), result.operatingProfit());
        assertEquals(new BigDecimal("45.00"), result.operatingMargin());
        assertEquals(new BigDecimal("290.00"), result.netProfit());
        assertEquals(new BigDecimal("29.00"), result.netMargin());
    }

    @Test
    void margenEnCeroCuandoNoHayVentas() {
        FinanceCalculator.Result result = FinanceCalculator.calculate(
                BigDecimal.ZERO,
                new BigDecimal("10"),
                new BigDecimal("5"),
                BigDecimal.ZERO
        );
        assertEquals(new BigDecimal("0.00"), result.grossMargin());
        assertEquals(new BigDecimal("0.00"), result.netMargin());
        assertEquals(new BigDecimal("-15.00"), result.netProfit());
    }
}
