package com.example.foodbridge.domain.model;

public enum FoodStatus {
    LISTED("出品中"),
    RESERVED("予約済"),
    PICKED_UP("受取完了"),
    EXPIRED("期限切れ"),
    CANCELLED("キャンセル");

    private final String description;

    FoodStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
