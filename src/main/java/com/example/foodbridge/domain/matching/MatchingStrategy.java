package com.example.foodbridge.domain.matching;

import com.example.foodbridge.domain.model.FoodItem;

public interface MatchingStrategy {

    /**
     * Calculates a matching priority score between 0.0 and 100.0.
     * A score of 0.0 indicates the food item is ineligible or not recommended for matching.
     */
    double calculateScore(FoodItem foodItem, MatchingCriteria criteria);
}
