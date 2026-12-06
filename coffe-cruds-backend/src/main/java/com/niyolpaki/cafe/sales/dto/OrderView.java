package com.niyolpaki.cafe.sales.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderView(
        Long id,
        String folio,
        String status,
        String createdAt,
        String staffUsername,
        String paymentMethod,
        BigDecimal subtotal,
        BigDecimal taxAmount,
        BigDecimal total,
        BigDecimal cogsAmount,
        List<LineView> lines
) {
    public record LineView(
            String kind,
            String itemName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal,
            BigDecimal lineCogs
    ) {
    }
}
