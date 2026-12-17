package com.example.foodbridge.domain.matching;

import com.example.foodbridge.domain.model.FoodItem;
import com.example.foodbridge.domain.model.FoodStatus;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Objects;

public class CompositeMatchingStrategy implements MatchingStrategy {

    private static final double MAX_DISTANCE_KM = 30.0;
    private final ExpirationUrgencyStrategy urgencyStrategy = new ExpirationUrgencyStrategy();

    @Override
    public double calculateScore(FoodItem foodItem, MatchingCriteria criteria) {
        Objects.requireNonNull(foodItem, "foodItem must not be null");
        Objects.requireNonNull(criteria, "criteria must not be null");

        if (foodItem.getStatus() != FoodStatus.LISTED) {
            return 0.0;
        }

        if (!foodItem.getExpiresAt().isAfter(criteria.evaluatedAt())) {
            return 0.0;
        }

        // Hard safety filter: 0.0 if any restricted allergen is present
        boolean hasRestrictedAllergen = !Collections.disjoint(
                foodItem.getAllergens(),
                criteria.restrictedAllergens()
        );
        if (hasRestrictedAllergen) {
            return 0.0;
        }

        // 1. Expiration urgency (up to 40 points)
        double urgencyScore = (urgencyStrategy.calculateScore(foodItem, criteria) / 100.0) * 40.0;

        // 2. Distance proximity (up to 30 points)
        double clampedDistance = Math.min(criteria.distanceKm(), MAX_DISTANCE_KM);
        double distanceScore = (1.0 - (clampedDistance / MAX_DISTANCE_KM)) * 30.0;

        // 3. Pickup time window alignment (30 points if within window, 0 otherwise)
        LocalDateTime desired = criteria.desiredPickupAt();
        boolean withinPickupWindow = !desired.isBefore(foodItem.getPickupStartAt())
                && !desired.isAfter(foodItem.getPickupEndAt());
        double pickupScore = withinPickupWindow ? 30.0 : 0.0;

        return Math.round((urgencyScore + distanceScore + pickupScore) * 10.0) / 10.0;
    }
}
