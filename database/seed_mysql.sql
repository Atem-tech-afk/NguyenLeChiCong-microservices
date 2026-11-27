-- ==============================================================
-- SEED DATA CHO CÁC SERVICES TRÊN MYSQL (Cổng 3306)
-- Đề tài: Quản lý quán cà phê - Nguyễn Lê Chí Công
-- ==============================================================

-- 1. MENU SERVICE (menu_db)
CREATE DATABASE IF NOT EXISTS menu_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE menu_db;

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS menu_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    description VARCHAR(500),
    image_url VARCHAR(255),
    is_available BOOLEAN DEFAULT TRUE,
    category_id BIGINT,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

INSERT INTO categories (id, name, description) VALUES
(1, 'Cà Phê Truyền Thống', 'Các món cà phê pha phin và pha máy truyền thống Việt Nam'),
(2, 'Trà Trái Cây & Trà Sữa', 'Các món trà thanh nhiệt, trà đào, trà vải, trà sữa'),
(3, 'Đá Xay & Sinh Tố', 'Đồ uống đá xay mát lạnh, sinh tố trái cây tươi'),
(4, 'Bánh & Đồ Ăn Kèm', 'Bánh ngọt, bánh mì và đồ ăn nhẹ')
ON DUPLICATE KEY UPDATE name=VALUES(name);

INSERT INTO menu_items (id, name, price, description, image_url, is_available, category_id) VALUES
(1, 'Cà Phê Đen Đá', 25000, 'Cà phê Robusta Đắk Lắk đậm đà, thơm nồng', 'https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd', 1, 1),
(2, 'Cà Phê Sữa Đá', 29000, 'Cà phê nguyên chất kết hợp sữa đặc ngọt béo hài hòa', 'https://images.unsplash.com/photo-1541167760496-1628856ab772', 1, 1),
(3, 'Bạc Xỉu', 32000, 'Nhiều sữa ít cà phê, béo ngậy thơm ngọt nhẹ nhàng', 'https://images.unsplash.com/photo-1517256064527-09c73fc73e38', 1, 1),
(4, 'Trà Đào Cam Sả', 35000, 'Vị chua ngọt thanh mát của đào kết hợp hương sả tự nhiên', 'https://images.unsplash.com/photo-1556679343-c7306c1976bc', 1, 2),
(5, 'Trà Vải Hoa Hồng', 38000, 'Trà lài thơm nồng cùng trái vải mọng nước và sốt hoa hồng', 'https://images.unsplash.com/photo-1497636577773-f1231844b336', 1, 2),
(6, 'Matcha Đá Xay', 45000, 'Matcha Nhật Bản nguyên chất xay mịn phủ kem whipping béo ngậy', 'https://images.unsplash.com/photo-1536256263959-770b48d82b0a', 1, 3),
(7, 'Bánh Croissant Bơ Tỏi', 28000, 'Bánh sừng bò ngàn lớp giòn rụm thơm lừng sốt bơ tỏi', 'https://images.unsplash.com/photo-1555507036-ab1f4038808a', 1, 4)
ON DUPLICATE KEY UPDATE name=VALUES(name), price=VALUES(price);

-- 2. CUSTOMER SERVICE (customer_db)
CREATE DATABASE IF NOT EXISTS customer_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE customer_db;

CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(100),
    address VARCHAR(255),
    loyalty_points INT NOT NULL DEFAULT 0,
    membership_tier VARCHAR(30) NOT NULL DEFAULT 'BRONZE',
    created_at DATETIME
);

INSERT INTO customers (id, full_name, phone_number, email, address, loyalty_points, membership_tier, created_at) VALUES
(1, 'Nguyễn Văn An', '0901234567', 'an.nguyen@gmail.com', '123 Lê Duẩn, Q.1, TP.HCM', 350, 'SILVER', NOW()),
(2, 'Trần Thị Bích', '0912345678', 'bich.tran@gmail.com', '456 Nguyễn Trãi, Q.5, TP.HCM', 720, 'GOLD', NOW()),
(3, 'Lê Hoàng Nam', '0987654321', 'nam.le@gmail.com', '789 Võ Văn Ngân, TP.Thủ Đức', 1200, 'DIAMOND', NOW()),
(4, 'Phạm Thu Trang', '0933445566', 'trang.pham@gmail.com', '12 Quang Trung, Gò Vấp, TP.HCM', 50, 'BRONZE', NOW())
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name), loyalty_points=VALUES(loyalty_points);

-- 3. INVENTORY SERVICE (inventory_db)
CREATE DATABASE IF NOT EXISTS inventory_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE inventory_db;

CREATE TABLE IF NOT EXISTS ingredients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    unit VARCHAR(30) NOT NULL,
    stock_quantity DECIMAL(12,2) NOT NULL DEFAULT 0,
    min_stock_alert DECIMAL(12,2) NOT NULL DEFAULT 0,
    cost_price DECIMAL(12,2),
    last_updated DATETIME
);

CREATE TABLE IF NOT EXISTS inventory_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ingredient_id BIGINT NOT NULL,
    ingredient_name VARCHAR(150) NOT NULL,
    type VARCHAR(30) NOT NULL,
    quantity DECIMAL(12,2) NOT NULL,
    order_id BIGINT,
    reason VARCHAR(255),
    created_at DATETIME
);

INSERT INTO ingredients (id, name, unit, stock_quantity, min_stock_alert, cost_price, last_updated) VALUES
(1, 'Hạt Cà Phê Robusta Mộc', 'kg', 25.50, 5.00, 150000, NOW()),
(2, 'Sữa Đặc Ông Thọ', 'hộp', 40.00, 10.00, 24000, NOW()),
(3, 'Sữa Tươi Thanh Trùng', 'hộp', 15.00, 8.00, 32000, NOW()),
(4, 'Trà Đen Phúc Long', 'g', 3500.00, 1000.00, 120, NOW()),
(5, 'Đào Ngâm Hộp Kronos', 'hộp', 18.00, 5.00, 65000, NOW()),
(6, 'Bột Matcha Nhật Uji', 'g', 1200.00, 500.00, 950, NOW()),
(7, 'Đường Cát Trắng', 'kg', 45.00, 10.00, 22000, NOW())
ON DUPLICATE KEY UPDATE stock_quantity=VALUES(stock_quantity);

INSERT INTO inventory_transactions (id, ingredient_id, ingredient_name, type, quantity, order_id, reason, created_at) VALUES
(1, 1, 'Hạt Cà Phê Robusta Mộc', 'IMPORT', 30.00, NULL, 'Nhập đầu tháng từ nhà cung cấp Đắk Lắk', NOW()),
(2, 2, 'Sữa Đặc Ông Thọ', 'IMPORT', 50.00, NULL, 'Nhập kho siêu thị', NOW()),
(3, 1, 'Hạt Cà Phê Robusta Mộc', 'EXPORT', 4.50, NULL, 'Xuất quầy bar sử dụng trong ngày', NOW());

-- 4. EMPLOYEE SERVICE (employee_db)
CREATE DATABASE IF NOT EXISTS employee_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE employee_db;

CREATE TABLE IF NOT EXISTS employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_code VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    role VARCHAR(30) NOT NULL DEFAULT 'BARISTA',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    hourly_salary DECIMAL(12,2),
    joined_date DATE
);

CREATE TABLE IF NOT EXISTS work_shifts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    employee_name VARCHAR(100),
    shift_date DATE NOT NULL,
    shift_type VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
    note VARCHAR(255)
);

INSERT INTO employees (id, employee_code, full_name, phone_number, email, role, status, hourly_salary, joined_date) VALUES
(1, 'EMP-001', 'Nguyễn Lê Chí Công', '0911223344', 'chicong@coffeeshop.com', 'MANAGER', 'ACTIVE', 50000, '2026-01-01'),
(2, 'EMP-002', 'Lê Quỳnh Nga', '0922334455', 'quynhnga@coffeeshop.com', 'CASHIER', 'ACTIVE', 28000, '2026-02-15'),
(3, 'EMP-003', 'Trần Hữu Phước', '0933556677', 'huuphuoc@coffeeshop.com', 'BARISTA', 'ACTIVE', 32000, '2026-02-10'),
(4, 'EMP-004', 'Đặng Mỹ Tiên', '0944667788', 'mytien@coffeeshop.com', 'BARISTA', 'ACTIVE', 30000, '2026-03-01')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name), role=VALUES(role);

INSERT INTO work_shifts (id, employee_id, employee_name, shift_date, shift_type, status, note) VALUES
(1, 2, 'Lê Quỳnh Nga', CURDATE(), 'MORNING', 'PRESENT', 'Ca sáng 06:30 - 12:00'),
(2, 3, 'Trần Hữu Phước', CURDATE(), 'MORNING', 'PRESENT', 'Pha chế chính ca sáng'),
(3, 4, 'Đặng Mỹ Tiên', CURDATE(), 'AFTERNOON', 'SCHEDULED', 'Ca chiều 12:00 - 17:30');
