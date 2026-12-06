package com.niyolpaki.cafe.menu.dto;

import java.math.BigDecimal;

public record MenuDrinkView(
        Long id,
        String name,
        String category,
        String categoryLabel,
        String description,
        BigDecimal price,
        boolean available
) {
}
