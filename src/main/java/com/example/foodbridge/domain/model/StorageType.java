package com.example.foodbridge.domain.model;

public enum StorageType {
    ROOM_TEMPERATURE("常温"),
    REFRIGERATED("冷蔵"),
    FROZEN("冷凍");

    private final String label;

    StorageType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
