package com.canteenx.service;

import com.canteenx.dao.CategoryDAO;
import com.canteenx.dao.FoodDAO;
import com.canteenx.exceptions.FoodNotFoundException;
import com.canteenx.model.Category;
import com.canteenx.model.FoodItem;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class FoodService {

    private final FoodDAO foodDAO = new FoodDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    // ==================== Category Operations ====================

    public boolean addCategory(Category category) throws SQLException {
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        return categoryDAO.addCategory(category);
    }

    public List<Category> getAllCategories() throws SQLException {
        return categoryDAO.getAllCategories();
    }

    public boolean updateCategory(Category category) throws SQLException {
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        return categoryDAO.updateCategory(category);
    }

    public boolean deleteCategory(int categoryId) throws SQLException {
        return categoryDAO.deleteCategory(categoryId);
    }

    // ==================== Food Item Operations ====================

    public boolean addFoodItem(FoodItem item) throws SQLException {
        if (item.getName() == null || item.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Food item name cannot be empty.");
        }
        if (item.getPrice() <= 0) {
            throw new IllegalArgumentException("Food item price must be greater than zero.");
        }
        return foodDAO.addFoodItem(item);
    }

    public List<FoodItem> getAvailableFoodItems() throws SQLException {
        return foodDAO.getAvailableFoodItems();
    }

    public List<FoodItem> getAllFoodItems() throws SQLException {
        return foodDAO.getAllFoodItems();
    }

    public FoodItem getFoodItemById(int id) throws FoodNotFoundException, SQLException {
        FoodItem item = foodDAO.getFoodItemById(id);
        if (item == null) {
            throw new FoodNotFoundException("Food item with ID " + id + " not found.");
        }
        return item;
    }

    public List<FoodItem> searchFoodByName(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Search keyword cannot be empty.");
        }
        return foodDAO.searchByName(keyword.trim());
    }

    public List<FoodItem> getFoodByCategory(int categoryId) throws SQLException {
        return foodDAO.getByCategoryId(categoryId);
    }

    public List<FoodItem> sortFoodByPrice(List<FoodItem> items, boolean ascending) {
        Comparator<FoodItem> comparator = Comparator.comparingDouble(FoodItem::getPrice);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        return items.stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    public boolean updateFoodItem(FoodItem item) throws FoodNotFoundException, SQLException {
        FoodItem existing = foodDAO.getFoodItemById(item.getId());
        if (existing == null) {
            throw new FoodNotFoundException("Food item with ID " + item.getId() + " not found.");
        }
        return foodDAO.updateFoodItem(item);
    }

    public boolean deleteFoodItem(int id) throws FoodNotFoundException, SQLException {
        FoodItem existing = foodDAO.getFoodItemById(id);
        if (existing == null) {
            throw new FoodNotFoundException("Food item with ID " + id + " not found.");
        }
        return foodDAO.deleteFoodItem(id);
    }
}
