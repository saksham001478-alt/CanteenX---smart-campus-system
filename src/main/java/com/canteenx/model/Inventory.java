package com.canteenx.model;

/**
 * Represents the inventory (stock) for a {@link FoodItem} in the CanteenX system.
 * Tracks current stock levels and provides low-stock detection.
 *
 * @author CanteenX Team
 */
public class Inventory {

    private int id;
    private int foodItemId;
    private String foodItemName;
    private int currentStock;
    private int minimumStock;

    /**
     * No-argument constructor.
     */
    public Inventory() {
        this.minimumStock = 5;
    }

    /**
     * Parameterized constructor.
     *
     * @param id           inventory record id
     * @param foodItemId   associated food item id
     * @param foodItemName display name of the food item
     * @param currentStock current stock quantity
     * @param minimumStock minimum stock threshold
     */
    public Inventory(int id, int foodItemId, String foodItemName, int currentStock, int minimumStock) {
        this.id = id;
        this.foodItemId = foodItemId;
        this.foodItemName = foodItemName;
        this.currentStock = currentStock;
        this.minimumStock = minimumStock;
    }

    /**
     * Checks whether the current stock is at or below the minimum threshold.
     *
     * @return {@code true} if stock is low, {@code false} otherwise
     */
    public boolean isLowStock() {
        return this.currentStock <= this.minimumStock;
    }

    // ==================== Getters & Setters ====================

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getFoodItemId() {
        return this.foodItemId;
    }

    public void setFoodItemId(int foodItemId) {
        this.foodItemId = foodItemId;
    }

    public String getFoodItemName() {
        return this.foodItemName;
    }

    public void setFoodItemName(String foodItemName) {
        this.foodItemName = foodItemName;
    }

    public int getCurrentStock() {
        return this.currentStock;
    }

    public void setCurrentStock(int currentStock) {
        this.currentStock = currentStock;
    }

    public int getMinimumStock() {
        return this.minimumStock;
    }

    public void setMinimumStock(int minimumStock) {
        this.minimumStock = minimumStock;
    }

    @Override
    public String toString() {
        return "Inventory{" +
                "foodItemName='" + foodItemName + '\'' +
                ", currentStock=" + currentStock +
                ", minimumStock=" + minimumStock +
                ", lowStock=" + isLowStock() +
                '}';
    }
}
