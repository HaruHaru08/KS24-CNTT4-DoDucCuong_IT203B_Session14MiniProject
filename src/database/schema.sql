CREATE DATABASE IF NOT EXISTS db_flashsale;
USE db_flashsale;

DROP PROCEDURE IF EXISTS SP_GetTopBuyers;
DROP PROCEDURE IF EXISTS SP_GetCategoryRevenue;

DROP TABLE IF EXISTS Order_Details;
DROP TABLE IF EXISTS Orders;
DROP TABLE IF EXISTS Products;
DROP TABLE IF EXISTS Users;

CREATE TABLE Users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE Products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_product_price CHECK (price >= 0),
    CONSTRAINT chk_product_quantity CHECK (quantity >= 0)
);

CREATE TABLE Orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES Users(id),
    CONSTRAINT chk_order_total CHECK (total_amount >= 0)
);

CREATE TABLE Order_Details (
    id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_order_details_order FOREIGN KEY (order_id) REFERENCES Orders(id),
    CONSTRAINT fk_order_details_product FOREIGN KEY (product_id) REFERENCES Products(id),
    CONSTRAINT chk_order_detail_qty CHECK (quantity > 0),
    CONSTRAINT chk_order_detail_price CHECK (unit_price >= 0)
);

DELIMITER $$

CREATE PROCEDURE SP_GetTopBuyers()
BEGIN
    SELECT
        u.username,
        COALESCE(SUM(od.quantity), 0) AS total_items,
        COALESCE(SUM(od.quantity * od.unit_price), 0) AS total_spent
    FROM Users u
    LEFT JOIN Orders o ON u.id = o.user_id
    LEFT JOIN Order_Details od ON o.id = od.order_id
    GROUP BY u.id, u.username
    ORDER BY total_items DESC, total_spent DESC
    LIMIT 5;
END $$

CREATE PROCEDURE SP_GetCategoryRevenue()
BEGIN
    SELECT
        p.category,
        COALESCE(SUM(od.quantity), 0) AS total_units_sold,
        COALESCE(SUM(od.quantity * od.unit_price), 0) AS revenue
    FROM Products p
    LEFT JOIN Order_Details od ON p.id = od.product_id
    GROUP BY p.category
    ORDER BY revenue DESC, total_units_sold DESC;
END $$

DELIMITER ;
