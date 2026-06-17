-- Restaurant Management System Database Schema
-- Author: Yassine
-- Database: MariaDB

CREATE DATABASE IF NOT EXISTS restaurant_db;
USE restaurant_db;

-- Drop tables in reverse dependency order (if they exist)
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS restaurant_tables;
DROP TABLE IF EXISTS menu_items;

-- Table: menu_items
-- Stores all menu items (both food and drink)
-- The 'type' column distinguishes between FOOD and DRINK
CREATE TABLE menu_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    price DOUBLE NOT NULL,
    description VARCHAR(255),
    type ENUM('FOOD', 'DRINK') NOT NULL,
    is_vegetarian BOOLEAN DEFAULT FALSE,
    size VARCHAR(20),
    is_alcoholic BOOLEAN DEFAULT FALSE
);

-- Table: restaurant_tables
-- Represents physical tables in the restaurant
CREATE TABLE restaurant_tables (
    id INT AUTO_INCREMENT PRIMARY KEY,
    table_number INT NOT NULL UNIQUE,
    capacity INT NOT NULL,
    is_occupied BOOLEAN DEFAULT FALSE
);

-- Table: orders
-- Each order is linked to a restaurant table via foreign key
CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    table_id INT NOT NULL,
    total_amount DOUBLE DEFAULT 0.0,
    status ENUM('OPEN', 'CLOSED') DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (table_id) REFERENCES restaurant_tables(id)
);

-- Table: order_items
-- Links an order to menu items with a quantity
-- Each order can have many order_items
CREATE TABLE order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    menu_item_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(id)
);

-- Sample data for testing
INSERT INTO menu_items (name, price, description, type, is_vegetarian, size, is_alcoholic) VALUES
('Burger', 12.99, 'Classic beef burger with fries', 'FOOD', FALSE, NULL, FALSE),
('Caesar Salad', 9.99, 'Fresh romaine with caesar dressing', 'FOOD', TRUE, NULL, FALSE),
('Grilled Chicken', 15.99, 'Herb-grilled chicken breast', 'FOOD', FALSE, NULL, FALSE),
('Veggie Wrap', 10.99, 'Mixed vegetables in a tortilla wrap', 'FOOD', TRUE, NULL, FALSE),
('Coca-Cola', 2.99, 'Classic Coca-Cola', 'DRINK', FALSE, 'MEDIUM', FALSE),
('Orange Juice', 3.99, 'Freshly squeezed orange juice', 'DRINK', FALSE, 'LARGE', FALSE),
('Beer', 5.99, 'Draft beer', 'DRINK', FALSE, 'MEDIUM', TRUE),
('Red Wine', 8.99, 'House red wine', 'DRINK', FALSE, 'SMALL', TRUE);

INSERT INTO restaurant_tables (table_number, capacity, is_occupied) VALUES
(1, 4, FALSE),
(2, 2, FALSE),
(3, 6, FALSE),
(4, 4, FALSE),
(5, 8, FALSE);
