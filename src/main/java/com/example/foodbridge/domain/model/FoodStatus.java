package com.example.foodbridge.domain.model;

import java.util.Set;

public enum FoodStatus {
    LISTED,
    RESERVED,
    PICKED_UP,
    EXPIRED,
    CANCELLED;

    public boolean canTransitionTo(FoodStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case LISTED -> Set.of(RESERVED, CANCELLED, EXPIRED).contains(target);
            case RESERVED -> Set.of(PICKED_UP, CANCELLED, EXPIRED).contains(target);
            case PICKED_UP, EXPIRED, CANCELLED -> false;
        };
    }
}
