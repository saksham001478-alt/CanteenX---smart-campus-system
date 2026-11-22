-- ============================================
-- CanteenX Sample Data
-- University Canteen Management System
-- ============================================

USE canteenx_db;

-- ========================
-- Categories
-- ========================
INSERT INTO categories (name, description, is_active) VALUES
('Breakfast', 'Morning breakfast items served from 8 AM to 11 AM', TRUE),
('Lunch', 'Full meal options available from 12 PM to 3 PM', TRUE),
('Snacks', 'Light bites and quick snacks available all day', TRUE),
('Beverages', 'Hot and cold drinks available throughout the day', TRUE);

-- ========================
-- Food Items
-- ========================
-- Breakfast (category_id = 1)
INSERT INTO food_items (category_id, name, description, price, is_available) VALUES
(1, 'Idli', 'Steamed rice cakes served with sambar and chutney', 40.00, TRUE),
(1, 'Dosa', 'Crispy rice crepe served with sambar and coconut chutney', 50.00, TRUE),
(1, 'Paratha', 'Stuffed whole wheat flatbread with curd and pickle', 60.00, TRUE);

-- Lunch (category_id = 2)
INSERT INTO food_items (category_id, name, description, price, is_available) VALUES
(2, 'Rice Plate', 'Steamed rice with dal, sabzi, salad, and papad', 80.00, TRUE),
(2, 'Paneer Curry', 'Rich and creamy paneer curry with roti', 90.00, TRUE);

-- Snacks (category_id = 3)
INSERT INTO food_items (category_id, name, description, price, is_available) VALUES
(3, 'Samosa', 'Crispy fried pastry filled with spiced potatoes and peas', 20.00, TRUE),
(3, 'Sandwich', 'Grilled vegetable sandwich with cheese and herbs', 50.00, TRUE),
(3, 'Veg Burger', 'Vegetable patty burger with lettuce and mayo', 70.00, TRUE);

-- Beverages (category_id = 4)
INSERT INTO food_items (category_id, name, description, price, is_available) VALUES
(4, 'Chai', 'Traditional Indian masala tea', 15.00, TRUE),
(4, 'Coffee', 'Hot brewed filter coffee with milk', 25.00, TRUE);

-- ========================
-- Inventory (stock for all 10 food items)
-- ========================
INSERT INTO inventory (food_item_id, current_stock, minimum_stock) VALUES
(1, 50, 5),   -- Idli
(2, 40, 5),   -- Dosa
(3, 35, 5),   -- Paratha
(4, 30, 5),   -- Rice Plate
(5, 25, 5),   -- Paneer Curry
(6, 50, 5),   -- Samosa
(7, 30, 5),   -- Sandwich
(8, 20, 5),   -- Veg Burger
(9, 45, 5),   -- Chai
(10, 40, 5);  -- Coffee

-- ========================
-- Sample Students (password: password123 -> SHA-256)
-- ========================
INSERT INTO users (student_id, name, email, password, phone, role) VALUES
('STU001', 'Rahul Sharma', 'rahul.sharma@chitkara.edu.in', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '9876543210', 'STUDENT'),
('STU002', 'Priya Gupta', 'priya.gupta@chitkara.edu.in', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '9876543211', 'STUDENT');
