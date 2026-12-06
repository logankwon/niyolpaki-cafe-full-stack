package com.niyolpaki.cafe.catalog.dto;

import java.math.BigDecimal;

public record FoodView(
        Long id,
        String name,
        String category,
        String categoryLabel,
        String description,
        String pairsWith,
        BigDecimal price,
        boolean available
) {
}
