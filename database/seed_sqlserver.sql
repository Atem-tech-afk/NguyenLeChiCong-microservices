-- ==============================================================
-- SEED DATA CHO CÁC SERVICES TRÊN SQL SERVER (Cổng 1434 / 1433)
-- Đề tài: Quản lý quán cà phê - Nguyễn Lê Chí Công
-- ==============================================================

-- 1. ORDER SERVICE (order_db)
IF DB_ID('order_db') IS NULL
    CREATE DATABASE order_db;
GO
USE order_db;
GO

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'orders')
BEGIN
    CREATE TABLE orders (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        order_code VARCHAR(50) NOT NULL UNIQUE,
        customer_name NVARCHAR(100) NOT NULL,
        customer_phone VARCHAR(20),
        order_date DATETIME2 DEFAULT GETDATE(),
        status VARCHAR(30) DEFAULT 'PENDING',
        total_amount DECIMAL(12,2) DEFAULT 0
    );
END;

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'order_items')
BEGIN
    CREATE TABLE order_items (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        menu_item_id BIGINT,
        item_name NVARCHAR(150) NOT NULL,
        quantity INT NOT NULL,
        unit_price DECIMAL(12,2) NOT NULL,
        subtotal DECIMAL(12,2),
        order_id BIGINT FOREIGN KEY REFERENCES orders(id) ON DELETE CASCADE
    );
END;

IF NOT EXISTS (SELECT 1 FROM orders WHERE order_code = 'ORD-2026112701')
BEGIN
    INSERT INTO orders (order_code, customer_name, customer_phone, order_date, status, total_amount)
    VALUES ('ORD-2026112701', N'Nguyễn Văn An', '0901234567', GETDATE(), 'PAID', 58000);

    DECLARE @Order1Id BIGINT = SCOPE_IDENTITY();
    INSERT INTO order_items (menu_item_id, item_name, quantity, unit_price, subtotal, order_id) VALUES
    (2, N'Cà Phê Sữa Đá', 2, 29000, 58000, @Order1Id);
END;

IF NOT EXISTS (SELECT 1 FROM orders WHERE order_code = 'ORD-2026112702')
BEGIN
    INSERT INTO orders (order_code, customer_name, customer_phone, order_date, status, total_amount)
    VALUES ('ORD-2026112702', N'Trần Thị Bích', '0912345678', GETDATE(), 'BREWING_QUEUED', 70000);

    DECLARE @Order2Id BIGINT = SCOPE_IDENTITY();
    INSERT INTO order_items (menu_item_id, item_name, quantity, unit_price, subtotal, order_id) VALUES
    (4, N'Trà Đào Cam Sả', 2, 35000, 70000, @Order2Id);
END;

IF NOT EXISTS (SELECT 1 FROM orders WHERE order_code = 'ORD-2026112703')
BEGIN
    INSERT INTO orders (order_code, customer_name, customer_phone, order_date, status, total_amount)
    VALUES ('ORD-2026112703', N'Lê Hoàng Nam', '0987654321', GETDATE(), 'PENDING', 105000);

    DECLARE @Order3Id BIGINT = SCOPE_IDENTITY();
    INSERT INTO order_items (menu_item_id, item_name, quantity, unit_price, subtotal, order_id) VALUES
    (5, N'Trà Vải Hoa Hồng', 1, 38000, 38000, @Order3Id),
    (6, N'Matcha Đá Xay', 1, 45000, 45000, @Order3Id),
    (1, N'Cà Phê Đen Đá', 1, 22000, 22000, @Order3Id);
END;
GO

-- 2. PREPARATION SERVICE (preparation_db)
IF DB_ID('preparation_db') IS NULL
    CREATE DATABASE preparation_db;
GO
USE preparation_db;
GO

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'preparation_tickets')
BEGIN
    CREATE TABLE preparation_tickets (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        order_id BIGINT NOT NULL,
        order_code VARCHAR(50) NOT NULL,
        items_summary NVARCHAR(2000),
        status VARCHAR(30) NOT NULL DEFAULT 'WAITING',
        barista_id BIGINT,
        barista_name NVARCHAR(100),
        note NVARCHAR(255),
        received_time DATETIME2 DEFAULT GETDATE(),
        start_time DATETIME2,
        completed_time DATETIME2
    );
END;

IF NOT EXISTS (SELECT 1 FROM preparation_tickets WHERE order_code = 'ORD-2026112701')
BEGIN
    INSERT INTO preparation_tickets (order_id, order_code, items_summary, status, barista_id, barista_name, note, received_time, start_time, completed_time)
    VALUES (1, 'ORD-2026112701', N'2x Cà Phê Sữa Đá (Ít ngọt, nhiều đá)', 'COMPLETED', 3, N'Trần Hữu Phước', N'Khách tại bàn số 04', DATEADD(MINUTE, -20, GETDATE()), DATEADD(MINUTE, -18, GETDATE()), DATEADD(MINUTE, -10, GETDATE()));
END;

IF NOT EXISTS (SELECT 1 FROM preparation_tickets WHERE order_code = 'ORD-2026112702')
BEGIN
    INSERT INTO preparation_tickets (order_id, order_code, items_summary, status, barista_id, barista_name, note, received_time, start_time, completed_time)
    VALUES (2, 'ORD-2026112702', N'2x Trà Đào Cam Sả (1 ly ít đá)', 'BREWING', 3, N'Trần Hữu Phước', N'Khách mang đi', DATEADD(MINUTE, -5, GETDATE()), DATEADD(MINUTE, -3, GETDATE()), NULL);
END;

IF NOT EXISTS (SELECT 1 FROM preparation_tickets WHERE order_code = 'ORD-2026112703')
BEGIN
    INSERT INTO preparation_tickets (order_id, order_code, items_summary, status, barista_id, barista_name, note, received_time, start_time, completed_time)
    VALUES (3, 'ORD-2026112703', N'1x Trà Vải Hoa Hồng; 1x Matcha Đá Xay; 1x Cà Phê Đen Đá', 'WAITING', NULL, NULL, N'Bàn VIP 01', GETDATE(), NULL, NULL);
END;
GO

-- 3. PAYMENT SERVICE (payment_db)
IF DB_ID('payment_db') IS NULL
    CREATE DATABASE payment_db;
GO
USE payment_db;
GO

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'payments')
BEGIN
    CREATE TABLE payments (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        payment_code VARCHAR(50) NOT NULL UNIQUE,
        order_id BIGINT NOT NULL,
        order_code VARCHAR(50),
        amount DECIMAL(12,2) NOT NULL,
        payment_method VARCHAR(30) NOT NULL,
        status VARCHAR(30) NOT NULL DEFAULT 'SUCCESS',
        transaction_reference NVARCHAR(100),
        cashier_id BIGINT,
        created_at DATETIME2 DEFAULT GETDATE()
    );
END;

IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'shift_closings')
BEGIN
    CREATE TABLE shift_closings (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        cashier_id BIGINT NOT NULL,
        cashier_name NVARCHAR(100),
        shift_date DATE NOT NULL,
        total_orders INT DEFAULT 0,
        total_cash DECIMAL(12,2) DEFAULT 0,
        total_banking DECIMAL(12,2) DEFAULT 0,
        total_amount DECIMAL(12,2) DEFAULT 0,
        closing_note NVARCHAR(255),
        closed_at DATETIME2 DEFAULT GETDATE()
    );
END;

IF NOT EXISTS (SELECT 1 FROM payments WHERE payment_code = 'PAY-2026112701')
BEGIN
    INSERT INTO payments (payment_code, order_id, order_code, amount, payment_method, status, transaction_reference, cashier_id, created_at)
    VALUES ('PAY-2026112701', 1, 'ORD-2026112701', 58000, 'BANK_TRANSFER', 'SUCCESS', 'VNPAY-99882233', 2, DATEADD(MINUTE, -25, GETDATE()));
END;

IF NOT EXISTS (SELECT 1 FROM payments WHERE payment_code = 'PAY-2026112702')
BEGIN
    INSERT INTO payments (payment_code, order_id, order_code, amount, payment_method, status, transaction_reference, cashier_id, created_at)
    VALUES ('PAY-2026112702', 2, 'ORD-2026112702', 70000, 'CASH', 'SUCCESS', 'TIEN_MAT_QUAY', 2, DATEADD(MINUTE, -7, GETDATE()));
END;

IF NOT EXISTS (SELECT 1 FROM shift_closings WHERE cashier_id = 2 AND shift_date = CAST(GETDATE() AS DATE))
BEGIN
    INSERT INTO shift_closings (cashier_id, cashier_name, shift_date, total_orders, total_cash, total_banking, total_amount, closing_note, closed_at)
    VALUES (2, N'Lê Quỳnh Nga', CAST(GETDATE() AS DATE), 18, 450000, 680000, 1130000, N'Chốt ca sáng - Tiền mặt khớp két', GETDATE());
END;
GO
