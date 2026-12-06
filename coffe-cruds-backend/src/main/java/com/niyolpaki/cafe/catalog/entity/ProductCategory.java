package com.niyolpaki.cafe.catalog.entity;

public enum ProductCategory {
    MIEL_CHOCOLATE("Miel y chocolate"),
    GRANO_MOLIDO("Café en grano o molido"),
    TAZA_UTENSILIO("Tazas y utensilios artesanales");

    private final String label;

    ProductCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
