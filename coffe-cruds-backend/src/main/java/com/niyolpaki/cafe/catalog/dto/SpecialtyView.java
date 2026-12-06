package com.niyolpaki.cafe.catalog.dto;

import java.math.BigDecimal;

public record SpecialtyView(
        Long id,
        String name,
        String category,
        String categoryLabel,
        String region,
        String description,
        String tastingNotes,
        BigDecimal price,
        boolean available
) {
}
