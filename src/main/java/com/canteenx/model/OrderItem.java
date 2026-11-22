package com.canteenx.model;

/**
 * Represents a single line item within an {@link Order}.
 * The subtotal is auto-calculated as {@code price * quantity}.
 *
 * @author CanteenX Team
 */
public class OrderItem {

    private int id;
    private int orderId;
    private int foodItemId;
    private String foodItemName;
    private int quantity;
    private double price;
    private double subtotal;

    /**
     * No-argument constructor.
     */
    public OrderItem() {
        // default
    }

    /**
     * Parameterized constructor. Automatically calculates subtotal.
     *
     * @param id           order item id
     * @param orderId      parent order id
     * @param foodItemId   food item id
     * @param foodItemName display name of the food item
     * @param quantity     number of units ordered
     * @param price        unit price
     */
    public OrderItem(int id, int orderId, int foodItemId, String foodItemName, int quantity, double price) {
        this.id = id;
        this.orderId = orderId;
        this.foodItemId = foodItemId;
        this.foodItemName = foodItemName;
        this.quantity = quantity;
        this.price = price;
        this.subtotal = price * quantity;
    }

    // ==================== Getters & Setters ====================

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return this.orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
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

    public int getQuantity() {
        return this.quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.subtotal = this.price * quantity;
    }

    public double getPrice() {
        return this.price;
    }

    public void setPrice(double price) {
        this.price = price;
        this.subtotal = price * this.quantity;
    }

    public double getSubtotal() {
        return this.subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "foodItemName='" + foodItemName + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", subtotal=" + subtotal +
                '}';
    }
}
