-- Seed data for Vegetable Shop
-- This script runs after Hibernate schema creation

-- Users (password_hash is a placeholder - in production, use proper bcrypt hashes)
INSERT INTO users (id, email, name, password_hash, role, created_at, updated_at) VALUES
(1, 'admin@vegetableshop.com', 'Admin User', '$2a$10$dummyhashforadminuser000000000000000000000000000000', 'ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'john.doe@example.com', 'John Doe', '$2a$10$dummyhashforjohndoe00000000000000000000000000000000', 'CUSTOMER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'jane.smith@example.com', 'Jane Smith', '$2a$10$dummyhashforjanesmith000000000000000000000000000000', 'CUSTOMER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Categories
INSERT INTO categories (id, name, description, created_at, updated_at) VALUES
(1, 'Leafy Greens', 'Fresh leafy vegetables', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Root Vegetables', 'Vegetables that grow underground', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Cruciferous', 'Vegetables from the cabbage family', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Nightshades', 'Vegetables from the nightshade family', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Vegetables (10 items across categories)
INSERT INTO vegetables (id, name, description, price, stock_quantity, category_id, created_at, updated_at) VALUES
-- Leafy Greens (category_id = 1)
(1, 'Spinach', 'Fresh organic spinach leaves', 2.99, 100, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Kale', 'Curly green kale', 3.49, 75, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Lettuce', 'Crisp romaine lettuce', 1.99, 120, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
-- Root Vegetables (category_id = 2)
(4, 'Carrot', 'Organic orange carrots', 1.49, 200, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'Potato', 'Russet potatoes', 0.99, 300, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'Beet', 'Fresh red beets', 2.29, 80, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
-- Cruciferous (category_id = 3)
(7, 'Broccoli', 'Fresh broccoli crowns', 2.79, 90, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(8, 'Cauliflower', 'White cauliflower head', 3.29, 60, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
-- Nightshades (category_id = 4)
(9, 'Tomato', 'Vine-ripened tomatoes', 3.99, 150, 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 'Bell Pepper', 'Mixed color bell peppers', 4.49, 85, 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Orders
INSERT INTO orders (id, user_id, status, created_at, updated_at) VALUES
(1, 2, 'CONFIRMED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 3, 'PENDING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 2, 'SHIPPED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Order Items
-- Order 1 (John Doe - CONFIRMED): Spinach, Carrots, Tomatoes
INSERT INTO order_items (id, order_id, vegetable_id, vegetable_name, quantity, unit_price) VALUES
(1, 1, 1, 'Spinach', 2, 2.99),
(2, 1, 4, 'Carrot', 3, 1.49),
(3, 1, 9, 'Tomato', 1, 3.99);

-- Order 2 (Jane Smith - PENDING): Kale, Broccoli
INSERT INTO order_items (id, order_id, vegetable_id, vegetable_name, quantity, unit_price) VALUES
(4, 2, 2, 'Kale', 1, 3.49),
(5, 2, 7, 'Broccoli', 2, 2.79);

-- Order 3 (John Doe - SHIPPED): Potatoes, Bell Peppers, Lettuce
INSERT INTO order_items (id, order_id, vegetable_id, vegetable_name, quantity, unit_price) VALUES
(6, 3, 5, 'Potato', 5, 0.99),
(7, 3, 10, 'Bell Pepper', 2, 4.49),
(8, 3, 3, 'Lettuce', 1, 1.99);
