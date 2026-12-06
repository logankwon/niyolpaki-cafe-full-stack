package com.niyolpaki.cafe.menu.entity;

public enum DrinkCategory {
    ESPRESSO("Espresso"),
    AMERICANO("Americano"),
    CAPPUCCINO("Cappuccino"),
    LATTE("Latte"),
    OLLA("Café de olla"),
    OTRO("Otras preparaciones");

    private final String label;

    DrinkCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
