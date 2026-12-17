package com.example.foodbridge.domain.model;

import com.example.foodbridge.domain.exception.InvalidFoodStateTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FoodItemStateTransitionTest {

    private FoodItem foodItem;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.now();
        foodItem = new FoodItem(
                "Fresh Bread",
                10,
                "loaves",
                StorageType.ROOM_TEMPERATURE,
                Set.of(Allergen.WHEAT),
                now.plusDays(1),
                now.plusHours(1),
                now.plusHours(3)
        );
    }

    @Test
    @DisplayName("Initial status should be LISTED")
    void initialStatusIsListed() {
        assertEquals(FoodStatus.LISTED, foodItem.getStatus());
    }

    @Nested
    @DisplayName("Transitions from LISTED")
    class FromListed {

        @Test
        @DisplayName("LISTED -> RESERVED succeeds")
        void canReserve() {
            foodItem.reserve();
            assertEquals(FoodStatus.RESERVED, foodItem.getStatus());
        }

        @Test
        @DisplayName("LISTED -> CANCELLED succeeds")
        void canCancel() {
            foodItem.cancel();
            assertEquals(FoodStatus.CANCELLED, foodItem.getStatus());
        }

        @Test
        @DisplayName("LISTED -> EXPIRED succeeds")
        void canExpire() {
            foodItem.expire();
            assertEquals(FoodStatus.EXPIRED, foodItem.getStatus());
        }

        @Test
        @DisplayName("LISTED -> PICKED_UP throws exception")
        void cannotPickUpDirectly() {
            assertThrows(InvalidFoodStateTransitionException.class, () -> foodItem.pickUp());
        }
    }

    @Nested
    @DisplayName("Transitions from RESERVED")
    class FromReserved {

        @BeforeEach
        void reserveItem() {
            foodItem.reserve();
        }

        @Test
        @DisplayName("RESERVED -> PICKED_UP succeeds")
        void canPickUp() {
            foodItem.pickUp();
            assertEquals(FoodStatus.PICKED_UP, foodItem.getStatus());
        }

        @Test
        @DisplayName("RESERVED -> CANCELLED succeeds")
        void canCancel() {
            foodItem.cancel();
            assertEquals(FoodStatus.CANCELLED, foodItem.getStatus());
        }

        @Test
        @DisplayName("RESERVED -> EXPIRED succeeds")
        void canExpire() {
            foodItem.expire();
            assertEquals(FoodStatus.EXPIRED, foodItem.getStatus());
        }

        @Test
        @DisplayName("RESERVED -> RESERVED throws exception (double reservation)")
        void cannotReserveAgain() {
            assertThrows(InvalidFoodStateTransitionException.class, () -> foodItem.reserve());
        }
    }

    @Nested
    @DisplayName("Transitions from terminal states")
    class FromTerminalStates {

        @Test
        @DisplayName("Cannot transition from PICKED_UP")
        void cannotTransitionFromPickedUp() {
            foodItem.reserve();
            foodItem.pickUp();

            assertAll(
                    () -> assertThrows(InvalidFoodStateTransitionException.class, () -> foodItem.reserve()),
                    () -> assertThrows(InvalidFoodStateTransitionException.class, () -> foodItem.cancel()),
                    () -> assertThrows(InvalidFoodStateTransitionException.class, () -> foodItem.expire())
            );
        }

        @Test
        @DisplayName("Cannot transition from EXPIRED")
        void cannotTransitionFromExpired() {
            foodItem.expire();

            assertAll(
                    () -> assertThrows(InvalidFoodStateTransitionException.class, () -> foodItem.reserve()),
                    () -> assertThrows(InvalidFoodStateTransitionException.class, () -> foodItem.pickUp()),
                    () -> assertThrows(InvalidFoodStateTransitionException.class, () -> foodItem.cancel())
            );
        }

        @Test
        @DisplayName("Cannot transition from CANCELLED")
        void cannotTransitionFromCancelled() {
            foodItem.cancel();

            assertAll(
                    () -> assertThrows(InvalidFoodStateTransitionException.class, () -> foodItem.reserve()),
                    () -> assertThrows(InvalidFoodStateTransitionException.class, () -> foodItem.pickUp()),
                    () -> assertThrows(InvalidFoodStateTransitionException.class, () -> foodItem.expire())
            );
        }
    }
}
