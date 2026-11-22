package com.canteenx.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a customer order in the CanteenX system.
 * Contains a list of {@link OrderItem}s and supports total calculation via streams.
 *
 * @author CanteenX Team
 */
public class Order {

    private int id;
    private int userId;
    private String studentName;
    private String orderToken;
    private double totalAmount;
    private String status;
    private LocalDateTime orderDate;

    /** Line items belonging to this order. */
    private List<OrderItem> items = new ArrayList<>();

    /**
     * No-argument constructor.
     */
    public Order() {
        this.status = "PLACED";
        this.orderDate = LocalDateTime.now();
    }

    /**
     * Parameterized constructor.
     *
     * @param id          order id
     * @param userId      user who placed the order
     * @param studentName display name of the student
     * @param orderToken  unique order token
     * @param totalAmount total order amount
     * @param status      order status
     * @param orderDate   date/time of the order
     */
    public Order(int id, int userId, String studentName, String orderToken,
                 double totalAmount, String status, LocalDateTime orderDate) {
        this.id = id;
        this.userId = userId;
        this.studentName = studentName;
        this.orderToken = orderToken;
        this.totalAmount = totalAmount;
        this.status = status;
        this.orderDate = orderDate;
    }

    /**
     * Adds an {@link OrderItem} to this order.
     *
     * @param item the item to add
     */
    public void addItem(OrderItem item) {
        this.items.add(item);
    }

    /**
     * Calculates the total amount by summing subtotals of all order items using streams.
     *
     * @return total amount
     */
    public double calculateTotal() {
        this.totalAmount = items.stream()
                .mapToDouble(OrderItem::getSubtotal)
                .sum();
        return this.totalAmount;
    }

    // ==================== Getters & Setters ====================

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return this.userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getStudentName() {
        return this.studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getOrderToken() {
        return this.orderToken;
    }

    public void setOrderToken(String orderToken) {
        this.orderToken = orderToken;
    }

    public double getTotalAmount() {
        return this.totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getOrderDate() {
        return this.orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public List<OrderItem> getItems() {
        return this.items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", orderToken='" + orderToken + '\'' +
                ", studentName='" + studentName + '\'' +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                ", orderDate=" + orderDate +
                ", itemCount=" + items.size() +
                '}';
    }
}
