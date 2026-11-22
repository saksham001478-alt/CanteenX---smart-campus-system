package com.canteenx.model;

/**
 * Represents a student user in the CanteenX system.
 * Extends {@link User} and adds a student ID field.
 * Demonstrates inheritance, constructor overloading, {@code super}, and {@code @Override}.
 *
 * @author CanteenX Team
 */
public class Student extends User {

    /** The unique student identifier (e.g. STU001). */
    private String studentId;

    /** Role constant for student users. */
    private static final String ROLE = "STUDENT";

    /**
     * No-argument constructor. Sets the role to STUDENT via {@code super}.
     */
    public Student() {
        super();
        super.setRole(ROLE);
    }

    /**
     * Parameterized constructor without database ID.
     */
    public Student(String studentId, String name, String email, String password, String phone) {
        super(0, name, email, password, phone, ROLE);
        this.studentId = studentId;
    }

    /**
     * Parameterized constructor with database ID and studentId.
     */
    public Student(int id, String studentId, String name, String email, String password, String phone) {
        super(id, name, email, password, phone, ROLE);
        this.studentId = studentId;
    }

    /**
     * Displays formatted student information to the console.
     */
    @Override
    public void displayInfo() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║          STUDENT INFORMATION         ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("  Student ID : " + this.studentId);
        System.out.println("  Name       : " + getName());
        System.out.println("  Email      : " + getEmail());
        System.out.println("  Phone      : " + getPhone());
        System.out.println("╚══════════════════════════════════════╝");
    }

    // ==================== Getters & Setters ====================

    public String getStudentId() {
        return this.studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + getId() +
                ", studentId='" + studentId + '\'' +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", phone='" + getPhone() + '\'' +
                ", role='" + getRole() + '\'' +
                '}';
    }
}
