package com.example.foodbridge.domain.exception;

import com.example.foodbridge.domain.model.FoodStatus;

public class InvalidFoodStateTransitionException extends IllegalStateException {

    public InvalidFoodStateTransitionException(FoodStatus currentStatus, FoodStatus targetStatus) {
        super(String.format("Invalid state transition from %s to %s", currentStatus, targetStatus));
    }
}
