package com.canteenx.model;

import java.time.LocalDate;

/**
 * Represents a food wastage record in the CanteenX system.
 * Used for tracking and analysing food waste.
 *
 * @author CanteenX Team
 */
public class WastageRecord {

    private int id;
    private String foodItemName;
    private int quantity;
    private LocalDate date;
    private String reason;

    /**
     * No-argument constructor.
     */
    public WastageRecord() {
        this.date = LocalDate.now();
    }

    /**
     * Parameterized constructor.
     *
     * @param id           record id
     * @param foodItemName name of the wasted food item
     * @param quantity     quantity wasted
     * @param date         date of wastage
     * @param reason       reason for wastage
     */
    public WastageRecord(int id, String foodItemName, int quantity, LocalDate date, String reason) {
        this.id = id;
        this.foodItemName = foodItemName;
        this.quantity = quantity;
        this.date = date;
        this.reason = reason;
    }

    // ==================== Getters & Setters ====================

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFoodItemName() {
        return this.foodItemName;
    }

    public void setFoodItemName(String foodItemName) {
        this.foodItemName = foodItemName;
    }

    public int getQuantity() {
        return this.quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getDate() {
        return this.date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getReason() {
        return this.reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    @Override
    public String toString() {
        return "WastageRecord{" +
                "id=" + id +
                ", foodItemName='" + foodItemName + '\'' +
                ", quantity=" + quantity +
                ", date=" + date +
                ", reason='" + reason + '\'' +
                '}';
    }
}
