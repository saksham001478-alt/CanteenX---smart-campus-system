package com.canteenx.model;

/**
 * Abstract base class representing a user in the CanteenX system.
 * Demonstrates abstract classes, encapsulation, and the use of {@code this} keyword.
 * Subclassed by {@link Student} and {@link Admin}.
 *
 * @author CanteenX Team
 */
public abstract class User {

    private int id;
    private String name;
    private String email;
    private String password;
    private String phone;
    private String role;

    /**
     * No-argument constructor.
     */
    public User() {
        // default
    }

    /**
     * Parameterized constructor using {@code this} to resolve field shadowing.
     *
     * @param id       user id
     * @param name     full name
     * @param email    email address
     * @param password hashed password
     * @param phone    phone number
     * @param role     STUDENT or ADMIN
     */
    public User(int id, String name, String email, String password, String phone, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.role = role;
    }

    /**
     * Display formatted user information to the console.
     * Must be implemented by every concrete subclass.
     */
    public abstract void displayInfo();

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

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return this.phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return this.role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
