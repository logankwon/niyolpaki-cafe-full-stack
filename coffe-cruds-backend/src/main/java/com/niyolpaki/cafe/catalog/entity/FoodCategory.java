package com.niyolpaki.cafe.catalog.entity;

public enum FoodCategory {
    PASTEL("Mini pasteles y muffins"),
    EMPANADA("Empanadas"),
    PROMOCION("Promociones");

    private final String label;

    FoodCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
