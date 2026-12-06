package com.niyolpaki.cafe.inventory.entity;

public enum InventoryCategory {
    CAFE("Café"),
    LECHE("Leche"),
    DESECHABLE("Desechables"),
    OTRO("Otros");

    private final String label;

    InventoryCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
