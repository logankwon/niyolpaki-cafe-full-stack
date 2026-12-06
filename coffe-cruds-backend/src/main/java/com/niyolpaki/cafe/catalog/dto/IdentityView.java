package com.niyolpaki.cafe.catalog.dto;

public record IdentityView(
        Long id,
        String title,
        String category,
        String categoryLabel,
        String region,
        String summary,
        String body
) {
}
