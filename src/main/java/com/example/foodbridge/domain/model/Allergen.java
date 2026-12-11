package com.example.foodbridge.domain.model;

public enum Allergen {
    EGG("卵"),
    MILK("乳"),
    WHEAT("小麦"),
    BUCKWHEAT("そば"),
    PEANUT("落花生"),
    SHRIMP("えび"),
    CRAB("かに"),
    WALNUT("くるみ");

    private final String label;

    Allergen(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
