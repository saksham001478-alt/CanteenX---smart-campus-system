package com.canteenx.model;

/**
 * Represents a food category in the CanteenX canteen menu.
 * Implements {@link Comparable} for natural ordering by category name.
 *
 * @author CanteenX Team
 */
public class Category implements Comparable<Category> {

    private int id;
    private String name;
    private String description;
    private boolean active;

    /**
     * No-argument constructor.
     */
    public Category() {
        this.active = true;
    }

    /**
     * Parameterized constructor.
     *
     * @param id          category id
     * @param name        category name
     * @param description short description
     * @param active      whether the category is active
     */
    public Category(int id, String name, String description, boolean active) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.active = active;
    }

    /**
     * Natural ordering by category name (alphabetical, case-insensitive).
     *
     * @param other the other category
     * @return comparison result
     */
    @Override
    public int compareTo(Category other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    // ==================== Getters & Setters ====================

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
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

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", active=" + active +
                '}';
    }
}
