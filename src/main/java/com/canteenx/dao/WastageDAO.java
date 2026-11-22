package com.canteenx.dao;

import com.canteenx.database.DBConnection;
import com.canteenx.model.WastageRecord;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WastageDAO {

    public boolean addWastageRecord(WastageRecord record) throws SQLException {
        String sql = "INSERT INTO wastage_records (food_item_name, quantity, wastage_date, reason) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, record.getFoodItemName());
            stmt.setInt(2, record.getQuantity());
            stmt.setDate(3, Date.valueOf(record.getDate()));
            stmt.setString(4, record.getReason());
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public List<WastageRecord> getAllRecords() throws SQLException {
        List<WastageRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM wastage_records ORDER BY wastage_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                records.add(mapResultSetToWastageRecord(rs));
            }
        }
        return records;
    }

    public List<WastageRecord> getRecordsByDateRange(LocalDate start, LocalDate end) throws SQLException {
        List<WastageRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM wastage_records WHERE wastage_date BETWEEN ? AND ? ORDER BY wastage_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(start));
            stmt.setDate(2, Date.valueOf(end));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    records.add(mapResultSetToWastageRecord(rs));
                }
            }
        }
        return records;
    }

    public int getTotalWastageQuantity() throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM wastage_records";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    private WastageRecord mapResultSetToWastageRecord(ResultSet rs) throws SQLException {
        WastageRecord record = new WastageRecord();
        record.setId(rs.getInt("id"));
        record.setFoodItemName(rs.getString("food_item_name"));
        record.setQuantity(rs.getInt("quantity"));
        record.setDate(rs.getDate("wastage_date").toLocalDate());
        record.setReason(rs.getString("reason"));
        return record;
    }
}
