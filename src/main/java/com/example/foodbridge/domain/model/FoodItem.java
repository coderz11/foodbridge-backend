package com.example.foodbridge.domain.model;

import com.example.foodbridge.domain.exception.InvalidFoodStateTransitionException;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "food_items")
public class FoodItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false, length = 20)
    private String unit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FoodStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StorageType storageType;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "food_item_allergens", joinColumns = @JoinColumn(name = "food_item_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "allergen", nullable = false, length = 30)
    private Set<Allergen> allergens = new HashSet<>();

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private LocalDateTime pickupStartAt;

    @Column(nullable = false)
    private LocalDateTime pickupEndAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected FoodItem() {
    }

    public FoodItem(
            String name,
            int quantity,
            String unit,
            StorageType storageType,
            Set<Allergen> allergens,
            LocalDateTime expiresAt,
            LocalDateTime pickupStartAt,
            LocalDateTime pickupEndAt) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        if (pickupEndAt.isBefore(pickupStartAt)) {
            throw new IllegalArgumentException("Pickup end time must be after start time");
        }
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.status = FoodStatus.LISTED;
        this.storageType = storageType;
        this.allergens = allergens != null ? new HashSet<>(allergens) : new HashSet<>();
        this.expiresAt = expiresAt;
        this.pickupStartAt = pickupStartAt;
        this.pickupEndAt = pickupEndAt;
        this.createdAt = LocalDateTime.now();
    }

    public void reserve() {
        transitionTo(FoodStatus.RESERVED);
    }

    public void pickUp() {
        transitionTo(FoodStatus.PICKED_UP);
    }

    public void cancel() {
        transitionTo(FoodStatus.CANCELLED);
    }

    public void expire() {
        transitionTo(FoodStatus.EXPIRED);
    }

    private void transitionTo(FoodStatus targetStatus) {
        if (!this.status.canTransitionTo(targetStatus)) {
            throw new InvalidFoodStateTransitionException(this.status, targetStatus);
        }
        this.status = targetStatus;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public String getUnit() { return unit; }
    public FoodStatus getStatus() { return status; }
    public StorageType getStorageType() { return storageType; }
    public Set<Allergen> getAllergens() { return Collections.unmodifiableSet(allergens); }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public LocalDateTime getPickupStartAt() { return pickupStartAt; }
    public LocalDateTime getPickupEndAt() { return pickupEndAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
