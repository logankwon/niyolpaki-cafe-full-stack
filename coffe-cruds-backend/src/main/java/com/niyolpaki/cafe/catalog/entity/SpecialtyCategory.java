package com.niyolpaki.cafe.catalog.entity;

public enum SpecialtyCategory {
    OLLA("Café de olla tradicional"),
    ESPECIALIDAD("Café de especialidad"),
    REGION("Café mexicano por región");

    private final String label;

    SpecialtyCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
