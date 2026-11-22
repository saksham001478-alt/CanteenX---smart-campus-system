package com.canteenx.service;

import com.canteenx.dao.WastageDAO;
import com.canteenx.model.WastageRecord;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class WastageService {

    private final WastageDAO wastageDAO = new WastageDAO();

    public boolean recordWastage(String foodName, int quantity, String reason) throws SQLException {
        if (foodName == null || foodName.trim().isEmpty()) {
            throw new IllegalArgumentException("Food item name cannot be empty.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Wastage quantity must be greater than zero.");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Wastage reason cannot be empty.");
        }

        WastageRecord record = new WastageRecord();
        record.setFoodItemName(foodName);
        record.setQuantity(quantity);
        record.setDate(LocalDate.now());
        record.setReason(reason);

        return wastageDAO.addWastageRecord(record);
    }

    public List<WastageRecord> getAllWastageRecords() throws SQLException {
        return wastageDAO.getAllRecords();
    }

    public int getTotalWastage() throws SQLException {
        return wastageDAO.getTotalWastageQuantity();
    }

    public List<WastageRecord> getWastageByDateRange(LocalDate start, LocalDate end) throws SQLException {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates cannot be null.");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start date cannot be after end date.");
        }
        return wastageDAO.getRecordsByDateRange(start, end);
    }
}
