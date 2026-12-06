package com.niyolpaki.cafe.catalog.entity;

public enum IdentityCategory {
    TRADICION("Tradiciones cafetaleras"),
    REGION("Regiones productoras"),
    CULTURA("Cultura del café");

    private final String label;

    IdentityCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
