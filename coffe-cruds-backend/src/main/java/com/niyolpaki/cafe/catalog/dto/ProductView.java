package com.niyolpaki.cafe.catalog.dto;

import java.math.BigDecimal;

public record ProductView(
        Long id,
        String name,
        String category,
        String categoryLabel,
        String description,
        BigDecimal price,
        boolean available
) {
}
