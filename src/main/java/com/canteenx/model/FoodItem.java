package com.canteenx.model;

/**
 * Represents a food item on the CanteenX canteen menu.
 * Implements {@link Comparable} for natural ordering by price.
 *
 * @author CanteenX Team
 */
public class FoodItem implements Comparable<FoodItem> {

    private int id;
    private int categoryId;
    private String name;
    private String description;
    private double price;
    private boolean available;
    private int stock = 20;

    /** Transient field used for display purposes only (not persisted). */
    private transient String categoryName;

    /**
     * No-argument constructor.
     */
    public FoodItem() {
        this.available = true;
    }

    /**
     * Parameterized constructor.
     *
     * @param id          food item id
     * @param categoryId  foreign key to categories
     * @param name        item name
     * @param description short description
     * @param price       price in INR
     * @param available   whether the item is currently available
     */
    public FoodItem(int id, int categoryId, String name, String description, double price, boolean available) {
        this.id = id;
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.available = available;
    }

    /**
     * Parameterized constructor including categoryName.
     */
    public FoodItem(int id, int categoryId, String name, String description, double price, boolean available, String categoryName) {
        this(id, categoryId, name, description, price, available);
        this.categoryName = categoryName;
    }

    /**
     * Natural ordering by price (ascending).
     *
     * @param other the other food item
     * @return comparison result
     */
    @Override
    public int compareTo(FoodItem other) {
        return Double.compare(this.price, other.price);
    }

    // ==================== Getters & Setters ====================

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCategoryId() {
        return this.categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return this.price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStock() {
        return this.stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public boolean isAvailable() {
        return this.available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    @Override
    public String toString() {
        return "FoodItem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", available=" + available +
                ", category='" + categoryName + '\'' +
                '}';
    }
}
