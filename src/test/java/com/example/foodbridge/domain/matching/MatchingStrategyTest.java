package com.example.foodbridge.domain.matching;

import com.example.foodbridge.domain.model.Allergen;
import com.example.foodbridge.domain.model.FoodItem;
import com.example.foodbridge.domain.model.StorageType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MatchingStrategyTest {

    private final LocalDateTime baseTime = LocalDateTime.of(2026, 12, 17, 10, 0);

    private FoodItem createSampleFood(Set<Allergen> allergens, LocalDateTime expiresAt) {
        return new FoodItem(
                "Fresh Bento Boxes",
                10,
                "boxes",
                StorageType.REFRIGERATED,
                allergens,
                expiresAt,
                baseTime.plusHours(1), // 11:00
                baseTime.plusHours(4)  // 14:00
        );
    }

    @Test
    @DisplayName("ExpirationUrgencyStrategy: gives higher score to items closer to expiration")
    void expirationUrgencyPrioritizesSoonToExpire() {
        MatchingStrategy strategy = new ExpirationUrgencyStrategy();
        FoodItem urgentFood = createSampleFood(Set.of(), baseTime.plusHours(2));
        FoodItem lessUrgentFood = createSampleFood(Set.of(), baseTime.plusHours(48));

        MatchingCriteria criteria = new MatchingCriteria(Set.of(), 5.0, baseTime.plusHours(2), baseTime);

        double urgentScore = strategy.calculateScore(urgentFood, criteria);
        double lessUrgentScore = strategy.calculateScore(lessUrgentFood, criteria);

        assertTrue(urgentScore > lessUrgentScore);
        assertTrue(urgentScore > 90.0);
    }

    @Test
    @DisplayName("ExpirationUrgencyStrategy: returns 0.0 for expired or non-LISTED items")
    void expirationUrgencyReturnsZeroWhenExpiredOrReserved() {
        MatchingStrategy strategy = new ExpirationUrgencyStrategy();
        FoodItem expiredFood = createSampleFood(Set.of(), baseTime);
        FoodItem reservedFood = createSampleFood(Set.of(), baseTime.plusHours(5));
        reservedFood.reserve();

        MatchingCriteria criteria = new MatchingCriteria(Set.of(), 5.0, baseTime.plusHours(2), baseTime);

        assertEquals(0.0, strategy.calculateScore(expiredFood, criteria));
        assertEquals(0.0, strategy.calculateScore(reservedFood, criteria));
    }

    @Test
    @DisplayName("CompositeMatchingStrategy: returns 0.0 immediately if restricted allergen is present")
    void compositeReturnsZeroOnAllergenConflict() {
        MatchingStrategy strategy = new CompositeMatchingStrategy();
        FoodItem foodWithEgg = createSampleFood(Set.of(Allergen.EGG, Allergen.WHEAT), baseTime.plusHours(2));

        MatchingCriteria criteria = new MatchingCriteria(
                Set.of(Allergen.EGG),
                0.5,
                baseTime.plusHours(2),
                baseTime
        );

        assertEquals(0.0, strategy.calculateScore(foodWithEgg, criteria));
    }

    @Test
    @DisplayName("CompositeMatchingStrategy: calculates full composite score when safe, close, urgent, and within pickup window")
    void compositeCalculatesHighScoreForIdealMatch() {
        MatchingStrategy strategy = new CompositeMatchingStrategy();
        FoodItem idealFood = createSampleFood(Set.of(Allergen.SOY), baseTime.plusHours(1));

        // No egg allergy, 0 km distance, desired pickup at 12:00 (within 11:00-14:00)
        MatchingCriteria criteria = new MatchingCriteria(
                Set.of(Allergen.EGG),
                0.0,
                baseTime.plusHours(2),
                baseTime
        );

        double score = strategy.calculateScore(idealFood, criteria);
        assertTrue(score >= 95.0 && score <= 100.0, "Expected near-perfect score, got: " + score);
    }

    @Test
    @DisplayName("CompositeMatchingStrategy: deducts pickup score when desired pickup is outside window")
    void compositeDeductsScoreOutsidePickupWindow() {
        MatchingStrategy strategy = new CompositeMatchingStrategy();
        FoodItem food = createSampleFood(Set.of(), baseTime.plusHours(10));

        MatchingCriteria insideWindow = new MatchingCriteria(Set.of(), 0.0, baseTime.plusHours(2), baseTime);
        MatchingCriteria outsideWindow = new MatchingCriteria(Set.of(), 0.0, baseTime.plusHours(5), baseTime);

        double insideScore = strategy.calculateScore(food, insideWindow);
        double outsideScore = strategy.calculateScore(food, outsideWindow);

        assertEquals(30.0, insideScore - outsideScore, 0.01);
    }
}
