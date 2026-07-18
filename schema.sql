-- =========================================================================
-- ECOMMERCE POSTGRESQL DATABASE SCHEMA (DDL) & CRUD REFERENCE
-- Database Name: Ecommerce
-- Password: root
-- =========================================================================

-- 1. DROP TABLES IF THEY EXIST (for clean initialization)
DROP TABLE IF EXISTS reviews CASCADE;
DROP TABLE IF EXISTS payments CASCADE;
DROP TABLE IF EXISTS order_items CASCADE;
DROP TABLE IF EXISTS orders CASCADE;
DROP TABLE IF EXISTS addresses CASCADE;
DROP TABLE IF EXISTS wishlist CASCADE;
DROP TABLE IF EXISTS cart_items CASCADE;
DROP TABLE IF EXISTS carts CASCADE;
DROP TABLE IF EXISTS products CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- 2. CREATE TABLES

-- Table: users
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL -- ROLE_USER, ROLE_ADMIN
);

-- Table: categories
CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Table: products
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    price DECIMAL(19, 2) NOT NULL,
    stock_quantity INTEGER NOT NULL,
    image_url VARCHAR(255),
    category_id BIGINT NOT NULL REFERENCES categories(id) ON DELETE CASCADE
);

-- Table: carts
CREATE TABLE carts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE
);

-- Table: cart_items
CREATE TABLE cart_items (
    id BIGSERIAL PRIMARY KEY,
    cart_id BIGINT NOT NULL REFERENCES carts(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    quantity INTEGER NOT NULL,
    CONSTRAINT uq_cart_product UNIQUE (cart_id, product_id)
);

-- Table: wishlist
CREATE TABLE wishlist (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT uq_user_wishlist UNIQUE (user_id, product_id)
);

-- Table: addresses
CREATE TABLE addresses (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    full_name VARCHAR(255) NOT NULL,
    mobile_number VARCHAR(255) NOT NULL,
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    city VARCHAR(255) NOT NULL,
    state VARCHAR(255) NOT NULL,
    country VARCHAR(255) NOT NULL,
    pincode VARCHAR(255) NOT NULL,
    default_address BOOLEAN NOT NULL DEFAULT FALSE
);

-- Table: orders
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(19, 2) NOT NULL,
    status VARCHAR(50) NOT NULL -- PENDING, COMPLETED, CANCELLED, etc.
);

-- Table: order_items
CREATE TABLE order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    quantity INTEGER NOT NULL,
    price DECIMAL(19, 2) NOT NULL
);

-- Table: payments
CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE REFERENCES orders(id) ON DELETE CASCADE,
    payment_method VARCHAR(50),
    payment_status VARCHAR(50),
    amount DECIMAL(19, 2) NOT NULL,
    payment_date TIMESTAMP
);

-- Table: reviews
CREATE TABLE reviews (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    rating INTEGER NOT NULL CHECK (rating >= 1 AND rating <= 5),
    comment VARCHAR(1000),
    review_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_user_review UNIQUE (user_id, product_id)
);


-- =========================================================================
-- 3. SEED DUMMY / INITIAL DATA
-- =========================================================================

-- Insert Users (Password is BCrypt hashes for 'password' or '123456')
-- Admin Account: admin@mystore.com (password: '123456')
INSERT INTO users (first_name, last_name, email, password, role) 
VALUES ('System', 'Admin', 'admin@mystore.com', '$2a$10$tD1BwD16lM5H7Q7w9h3Kx.aZ9lP4L0eI1t6q.fA7gI7e9d7m2e7uK', 'ROLE_ADMIN');

-- User Account: user@mystore.com (password: '123456')
INSERT INTO users (first_name, last_name, email, password, role) 
VALUES ('John', 'Doe', 'user@mystore.com', '$2a$10$tD1BwD16lM5H7Q7w9h3Kx.aZ9lP4L0eI1t6q.fA7gI7e9d7m2e7uK', 'ROLE_USER');

-- Insert Categories
INSERT INTO categories (name, description) VALUES ('Electronics', 'Smartphones, Laptops, Accessories');
INSERT INTO categories (name, description) VALUES ('Fashion', 'Clothing, Shoes, Accessories');

-- Insert Products
INSERT INTO products (name, description, price, stock_quantity, image_url, category_id) 
VALUES ('iPhone 15', 'Latest iPhone with advanced camera system', 999.99, 50, '/uploads/products/iphone15.jpg', 1);

INSERT INTO products (name, description, price, stock_quantity, image_url, category_id) 
VALUES ('Sleek Running Shoes', 'Lightweight comfortable running shoes', 79.99, 100, '/uploads/products/shoes.jpg', 2);

-- Initialize Cart for User John Doe (id=2)
INSERT INTO carts (user_id) VALUES (2);


-- =========================================================================
-- 4. BASIC CRUD SQL QUERIES REFERENCE (Under the hood)
-- =========================================================================

-- GET Queries (Selects)
-- Get all products with category names
SELECT p.*, c.name AS category_name FROM products p JOIN categories c ON p.category_id = c.id;

-- Get user's cart items
SELECT ci.id AS item_id, p.id AS product_id, p.name AS product_name, p.price, ci.quantity, (p.price * ci.quantity) AS total_price 
FROM cart_items ci 
JOIN products p ON ci.product_id = p.id 
WHERE ci.cart_id = (SELECT id FROM carts WHERE user_id = 2);

-- POST Queries (Inserts)
-- Add item to cart
INSERT INTO cart_items (cart_id, product_id, quantity) 
VALUES ((SELECT id FROM carts WHERE user_id = 2), 1, 2)
ON CONFLICT (cart_id, product_id) DO UPDATE SET quantity = cart_items.quantity + EXCLUDED.quantity;

-- UPDATE Queries
-- Update product stock after purchase
UPDATE products SET stock_quantity = stock_quantity - 2 WHERE id = 1;

-- DELETE Queries
-- Delete item from cart
DELETE FROM cart_items WHERE cart_id = (SELECT id FROM carts WHERE user_id = 2) AND product_id = 1;
