package com.canteenx.model;

/**
 * Represents an admin user in the CanteenX system.
 * Extends {@link User} with no additional fields.
 * Demonstrates inheritance, {@code super}, and {@code @Override}.
 *
 * @author CanteenX Team
 */
public class Admin extends User {

    /** Role constant for admin users. */
    private static final String ROLE = "ADMIN";

    /**
     * No-argument constructor. Sets the role to ADMIN via {@code super}.
     */
    public Admin() {
        super();
        super.setRole(ROLE);
    }

    /**
     * Parameterized constructor.
     *
     * @param id       database id
     * @param name     full name
     * @param email    email address
     * @param password hashed password
     * @param phone    phone number
     */
    public Admin(int id, String name, String email, String password, String phone) {
        super(id, name, email, password, phone, ROLE);
    }

    /**
     * Displays formatted admin information to the console.
     */
    @Override
    public void displayInfo() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║           ADMIN INFORMATION          ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("  Name  : " + getName());
        System.out.println("  Email : " + getEmail());
        System.out.println("  Phone : " + getPhone());
        System.out.println("  Role  : " + getRole());
        System.out.println("╚══════════════════════════════════════╝");
    }

    @Override
    public String toString() {
        return "Admin{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", phone='" + getPhone() + '\'' +
                ", role='" + getRole() + '\'' +
                '}';
    }
}
