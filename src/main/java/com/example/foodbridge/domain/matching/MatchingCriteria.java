package com.example.foodbridge.domain.matching;

import com.example.foodbridge.domain.model.Allergen;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;

public record MatchingCriteria(
        Set<Allergen> restrictedAllergens,
        double distanceKm,
        LocalDateTime desiredPickupAt,
        LocalDateTime evaluatedAt
) {
    public MatchingCriteria {
        Objects.requireNonNull(desiredPickupAt, "desiredPickupAt must not be null");
        Objects.requireNonNull(evaluatedAt, "evaluatedAt must not be null");
        if (distanceKm < 0) {
            throw new IllegalArgumentException("distanceKm must not be negative");
        }
        restrictedAllergens = restrictedAllergens == null ? Set.of() : Set.copyOf(restrictedAllergens);
    }
}
