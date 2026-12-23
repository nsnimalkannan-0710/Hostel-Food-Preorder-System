-- ============================================
-- Hostel Food Pre-Order & Waste Reduction System
-- Database schema
-- ============================================

CREATE DATABASE IF NOT EXISTS hostel_food_db;
USE hostel_food_db;

DROP TABLE IF EXISTS ORDER_ITEM;
DROP TABLE IF EXISTS ORDER_HEADER;
DROP TABLE IF EXISTS MENU_ITEM;
DROP TABLE IF EXISTS BILL;
DROP TABLE IF EXISTS DAILY_MENU;
DROP TABLE IF EXISTS FOOD_ITEM;
DROP TABLE IF EXISTS STUDENT;

-- ---------------------------------------------
-- STUDENT
-- ---------------------------------------------
CREATE TABLE STUDENT (
    student_id     INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    room_no        VARCHAR(20)  NOT NULL,
    mess_balance   DECIMAL(10,2) NOT NULL DEFAULT 0.00
);

-- ---------------------------------------------
-- FOOD_ITEM  (master catalog of ~100 dishes)
-- ---------------------------------------------
CREATE TABLE FOOD_ITEM (
    food_id        INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    category       ENUM('MAIN','SIDE','SWEET','JUICE') NOT NULL,
    cost           DECIMAL(8,2) NOT NULL,
    is_veg         BOOLEAN NOT NULL DEFAULT TRUE
);

-- ---------------------------------------------
-- DAILY_MENU  (kitchen publishes this once per meal slot)
-- ---------------------------------------------
CREATE TABLE DAILY_MENU (
    menu_id        INT AUTO_INCREMENT PRIMARY KEY,
    menu_date      DATE NOT NULL,
    meal_type      ENUM('BREAKFAST','LUNCH','DINNER') NOT NULL,
    UNIQUE KEY uq_date_meal (menu_date, meal_type)
);

-- ---------------------------------------------
-- MENU_ITEM  (bridge: which 30 of 100 foods are listed today)
-- ---------------------------------------------
CREATE TABLE MENU_ITEM (
    menu_id        INT NOT NULL,
    food_id        INT NOT NULL,
    PRIMARY KEY (menu_id, food_id),
    FOREIGN KEY (menu_id) REFERENCES DAILY_MENU(menu_id) ON DELETE CASCADE,
    FOREIGN KEY (food_id) REFERENCES FOOD_ITEM(food_id) ON DELETE CASCADE
);

-- ---------------------------------------------
-- ORDER_HEADER  (one order per student per meal slot)
-- ---------------------------------------------
CREATE TABLE ORDER_HEADER (
    order_id       INT AUTO_INCREMENT PRIMARY KEY,
    student_id     INT NOT NULL,
    menu_id        INT NOT NULL,
    order_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES STUDENT(student_id) ON DELETE CASCADE,
    FOREIGN KEY (menu_id) REFERENCES DAILY_MENU(menu_id) ON DELETE CASCADE,
    CONSTRAINT uq_student_menu UNIQUE (student_id, menu_id)   -- enforces 1 order per meal
);

-- ---------------------------------------------
-- ORDER_ITEM  (dishes + quantity + collection status inside one order)
-- ---------------------------------------------
CREATE TABLE ORDER_ITEM (
    order_item_id  INT AUTO_INCREMENT PRIMARY KEY,
    order_id       INT NOT NULL,
    food_id        INT NOT NULL,
    quantity       INT NOT NULL DEFAULT 1,
    collected      BOOLEAN NOT NULL DEFAULT FALSE,
    collected_time DATETIME NULL,
    FOREIGN KEY (order_id) REFERENCES ORDER_HEADER(order_id) ON DELETE CASCADE,
    FOREIGN KEY (food_id) REFERENCES FOOD_ITEM(food_id)
);

-- ---------------------------------------------
-- BILL  (monthly aggregate per student)
-- ---------------------------------------------
CREATE TABLE BILL (
    bill_id        INT AUTO_INCREMENT PRIMARY KEY,
    student_id     INT NOT NULL,
    month          VARCHAR(7) NOT NULL,      -- format: YYYY-MM
    total_amount   DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    FOREIGN KEY (student_id) REFERENCES STUDENT(student_id) ON DELETE CASCADE,
    UNIQUE KEY uq_student_month (student_id, month)
);

-- ---------------------------------------------
-- Sample seed data (trim/extend to 100 food items as needed)
-- ---------------------------------------------
INSERT INTO STUDENT (name, room_no, mess_balance) VALUES
('Mukil', 'A-101', 1500.00),
('Arun', 'A-102', 1200.00),
('Divya', 'B-201', 1800.00);

INSERT INTO FOOD_ITEM (name, category, cost, is_veg) VALUES
('Veg Biryani', 'MAIN', 45.00, TRUE),
('Chicken Curry', 'MAIN', 60.00, FALSE),
('Curd Rice', 'MAIN', 30.00, TRUE),
('Paneer Butter Masala', 'SIDE', 40.00, TRUE),
('Aloo Gobi', 'SIDE', 25.00, TRUE),
('Gulab Jamun', 'SWEET', 15.00, TRUE),
('Payasam', 'SWEET', 20.00, TRUE),
('Orange Juice', 'JUICE', 20.00, TRUE),
('Grape Juice', 'JUICE', 22.00, TRUE);

INSERT INTO DAILY_MENU (menu_date, meal_type) VALUES
(CURDATE(), 'DINNER');

INSERT INTO MENU_ITEM (menu_id, food_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9);
