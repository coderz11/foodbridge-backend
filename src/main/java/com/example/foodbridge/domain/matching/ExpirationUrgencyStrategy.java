package com.example.foodbridge.domain.matching;

import com.example.foodbridge.domain.model.FoodItem;
import com.example.foodbridge.domain.model.FoodStatus;
import java.time.Duration;
import java.util.Objects;

public class ExpirationUrgencyStrategy implements MatchingStrategy {

    private static final long MAX_WINDOW_HOURS = 72L;

    @Override
    public double calculateScore(FoodItem foodItem, MatchingCriteria criteria) {
        Objects.requireNonNull(foodItem, "foodItem must not be null");
        Objects.requireNonNull(criteria, "criteria must not be null");

        if (foodItem.getStatus() != FoodStatus.LISTED) {
            return 0.0;
        }

        long minutesRemaining = Duration.between(criteria.evaluatedAt(), foodItem.getExpiresAt()).toMinutes();
        if (minutesRemaining <= 0) {
            return 0.0;
        }

        double maxMinutes = MAX_WINDOW_HOURS * 60.0;
        if (minutesRemaining >= maxMinutes) {
            return 10.0;
        }

        double urgencyRatio = 1.0 - (minutesRemaining / maxMinutes);
        return Math.round((10.0 + urgencyRatio * 90.0) * 10.0) / 10.0;
    }
}
