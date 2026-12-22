-- =============================================================================
-- HE THONG QUAN LY GARA OTO & DAT LICH SUA CHUA (AUTOGARAGE)
-- Script CSDL chuan cho MySQL 8.0+ / MySQL Workbench
-- =============================================================================
-- Huong dan su dung trong MySQL Workbench:
--   1. Mo MySQL Workbench va ket noi vao Local Instance MySQL80 (user: root)
--   2. Chon File -> Open SQL Script... -> chon file garage_db.sql nay
--   3. Bam bieu tuong Tia set (Execute the selected portion / entire script)
--   4. Bam Refresh o tab Schemas ben trai de thay schema `garage_management`
--   5. De xuat so do ERD (EER Diagram) cho bao cao:
--      Chon Database -> Reverse Engineer... -> chon schema `garage_management`
-- =============================================================================

DROP DATABASE IF EXISTS garage_management;
CREATE DATABASE garage_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE garage_management;

-- =============================================================================
-- 1. BANG NGUOI DUNG (ADMIN / MECHANIC / CUSTOMER)
-- =============================================================================
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL COMMENT 'Mat khau bam SHA-256 (hex 64 ky tu)',
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100) NULL,
    address VARCHAR(255) NULL,
    role ENUM('ADMIN', 'MECHANIC', 'CUSTOMER') NOT NULL DEFAULT 'CUSTOMER',
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_role (role),
    INDEX idx_users_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 2. BANG XE CUA KHACH HANG
-- =============================================================================
CREATE TABLE vehicles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    license_plate VARCHAR(20) NOT NULL UNIQUE COMMENT 'Bien so xe, vd: 37A-123.45',
    brand VARCHAR(50) NOT NULL COMMENT 'Hang xe: Toyota, Honda, Hyundai...',
    model VARCHAR(60) NOT NULL COMMENT 'Dong xe: Vios, CR-V, Accent...',
    manufacture_year INT NOT NULL,
    color VARCHAR(30) NULL,
    mileage INT NOT NULL DEFAULT 0 COMMENT 'So km hien tai',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_vehicles_customer
        FOREIGN KEY (customer_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_vehicles_customer (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 3. BANG DANH MUC DICH VU SUA CHUA & BAO DUONG
-- =============================================================================
CREATE TABLE services (
    id INT AUTO_INCREMENT PRIMARY KEY,
    service_code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL COMMENT 'Bao duong, Dong co, Dien - Dieu hoa, Gam - Phanh, Dong son...',
    description TEXT NULL,
    price DECIMAL(12, 0) NOT NULL DEFAULT 0,
    estimated_minutes INT NOT NULL DEFAULT 60,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    INDEX idx_services_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 4. BANG KHO PHU TUNG / VAT TU THAY THE
-- =============================================================================
CREATE TABLE parts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    part_code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    brand VARCHAR(60) NULL,
    unit VARCHAR(20) NOT NULL DEFAULT 'Cái',
    unit_price DECIMAL(12, 0) NOT NULL DEFAULT 0,
    stock_quantity INT NOT NULL DEFAULT 0,
    min_stock INT NOT NULL DEFAULT 5 COMMENT 'Nguong canh bao sap het hang',
    description TEXT NULL,
    INDEX idx_parts_stock (stock_quantity, min_stock)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 5. BANG LICH HEN SUA CHUA
-- =============================================================================
CREATE TABLE appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    appointment_code VARCHAR(20) NOT NULL UNIQUE,
    customer_id INT NOT NULL,
    vehicle_id INT NOT NULL,
    appointment_date DATE NOT NULL,
    time_slot VARCHAR(20) NOT NULL COMMENT '08:00, 09:30, 11:00, 13:30, 15:00, 16:30',
    notes TEXT NULL COMMENT 'Mo ta trieu chung / yeu cau cua khach hang',
    status ENUM('PENDING', 'CONFIRMED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointments_customer
        FOREIGN KEY (customer_id) REFERENCES users(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_appointments_vehicle
        FOREIGN KEY (vehicle_id) REFERENCES vehicles(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_appointments_slot (appointment_date, time_slot, status),
    INDEX idx_appointments_customer (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 6. BANG CHI TIET DICH VU TRONG LICH HEN (N-N)
-- =============================================================================
CREATE TABLE appointment_services (
    appointment_id INT NOT NULL,
    service_id INT NOT NULL,
    PRIMARY KEY (appointment_id, service_id),
    CONSTRAINT fk_app_srv_appointment
        FOREIGN KEY (appointment_id) REFERENCES appointments(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_app_srv_service
        FOREIGN KEY (service_id) REFERENCES services(id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 7. BANG PHIEU SUA CHUA (REPAIR ORDERS)
-- =============================================================================
CREATE TABLE repair_orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_code VARCHAR(20) NOT NULL UNIQUE,
    appointment_id INT NULL UNIQUE COMMENT 'Lien ket lich hen (NULL neu khach vang lai)',
    customer_id INT NOT NULL,
    vehicle_id INT NOT NULL,
    mechanic_id INT NULL COMMENT 'Ky thuat vien phu trach',
    diagnosis TEXT NULL COMMENT 'Ket qua kiem tra & chan doan ky thuat',
    status ENUM('RECEIVED', 'DIAGNOSING', 'REPAIRING', 'COMPLETED', 'PAID') NOT NULL DEFAULT 'RECEIVED',
    total_service_cost DECIMAL(12, 0) NOT NULL DEFAULT 0,
    total_part_cost DECIMAL(12, 0) NOT NULL DEFAULT 0,
    total_amount DECIMAL(12, 0) NOT NULL DEFAULT 0,
    received_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    CONSTRAINT fk_ro_appointment
        FOREIGN KEY (appointment_id) REFERENCES appointments(id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_ro_customer
        FOREIGN KEY (customer_id) REFERENCES users(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_ro_vehicle
        FOREIGN KEY (vehicle_id) REFERENCES vehicles(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_ro_mechanic
        FOREIGN KEY (mechanic_id) REFERENCES users(id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX idx_ro_status (status),
    INDEX idx_ro_mechanic (mechanic_id),
    INDEX idx_ro_customer (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 8. BANG CHI TIET DICH VU THUC HIEN TRONG PHIEU SUA CHUA
-- =============================================================================
CREATE TABLE repair_order_services (
    id INT AUTO_INCREMENT PRIMARY KEY,
    repair_order_id INT NOT NULL,
    service_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(12, 0) NOT NULL,
    subtotal DECIMAL(12, 0) NOT NULL,
    CONSTRAINT fk_ros_order
        FOREIGN KEY (repair_order_id) REFERENCES repair_orders(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_ros_service
        FOREIGN KEY (service_id) REFERENCES services(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_ros_order (repair_order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 9. BANG CHI TIET PHU TUNG THAY THE TRONG PHIEU SUA CHUA
-- =============================================================================
CREATE TABLE repair_order_parts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    repair_order_id INT NOT NULL,
    part_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(12, 0) NOT NULL,
    subtotal DECIMAL(12, 0) NOT NULL,
    CONSTRAINT fk_rop_order
        FOREIGN KEY (repair_order_id) REFERENCES repair_orders(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_rop_part
        FOREIGN KEY (part_id) REFERENCES parts(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_rop_order (repair_order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- 10. BANG HOA DON THANH TOAN
-- =============================================================================
CREATE TABLE invoices (
    id INT AUTO_INCREMENT PRIMARY KEY,
    invoice_code VARCHAR(20) NOT NULL UNIQUE,
    repair_order_id INT NOT NULL UNIQUE,
    payment_method ENUM('CASH', 'BANK_TRANSFER', 'CARD') NOT NULL DEFAULT 'CASH',
    payment_status ENUM('UNPAID', 'PAID') NOT NULL DEFAULT 'PAID',
    discount DECIMAL(12, 0) NOT NULL DEFAULT 0,
    total_amount DECIMAL(12, 0) NOT NULL DEFAULT 0,
    paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by INT NULL,
    CONSTRAINT fk_inv_order
        FOREIGN KEY (repair_order_id) REFERENCES repair_orders(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_inv_creator
        FOREIGN KEY (created_by) REFERENCES users(id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX idx_inv_paid_at (paid_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- VIEWS HO TRO THONG KE & KIEM TRA TRONG MYSQL WORKBENCH
-- =============================================================================
CREATE OR REPLACE VIEW vw_low_stock_parts AS
SELECT id, part_code, name, brand, unit, unit_price, stock_quantity, min_stock
FROM parts
WHERE stock_quantity <= min_stock
ORDER BY stock_quantity ASC;

CREATE OR REPLACE VIEW vw_repair_order_summary AS
SELECT
    ro.id,
    ro.order_code,
    ro.status,
    c.full_name AS customer_name,
    c.phone AS customer_phone,
    v.license_plate,
    CONCAT(v.brand, ' ', v.model) AS vehicle_name,
    m.full_name AS mechanic_name,
    ro.total_service_cost,
    ro.total_part_cost,
    ro.total_amount,
    ro.received_at,
    ro.completed_at
FROM repair_orders ro
JOIN users c ON ro.customer_id = c.id
JOIN vehicles v ON ro.vehicle_id = v.id
LEFT JOIN users m ON ro.mechanic_id = m.id;

-- =============================================================================
-- DU LIEU MAU (SEED DATA)
-- Tai khoan mac dinh:
--   Admin     : admin  / admin123
--   Ky thuat  : tho1   / 123456  (va tho2, tho3)
--   Khach hang: khach1 / 123456  (va khach2, khach3)
-- =============================================================================

INSERT INTO users (username, password_hash, full_name, phone, email, address, role, is_active) VALUES
('admin',  '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Nguyễn Văn Quản Trị', '0901000001', 'admin@autogarage.vn', '182 Lê Duẩn, TP. Vinh, Nghệ An', 'ADMIN', 1),
('tho1',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Trần Minh Tuấn',       '0912000002', 'tuan.ktv@autogarage.vn', 'TP. Vinh, Nghệ An', 'MECHANIC', 1),
('tho2',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Lê Hoàng Nam',         '0912000003', 'nam.ktv@autogarage.vn',  'TP. Vinh, Nghệ An', 'MECHANIC', 1),
('tho3',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Phạm Đức Hùng',        '0912000004', 'hung.ktv@autogarage.vn', 'TP. Vinh, Nghệ An', 'MECHANIC', 1),
('khach1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Nguyễn Thị Lan Anh',   '0983111222', 'lananh@gmail.com',       'Phường Trường Thi, TP. Vinh', 'CUSTOMER', 1),
('khach2', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Hoàng Văn Bình',       '0983333444', 'binh.hv@gmail.com',      'Phường Hưng Phúc, TP. Vinh',  'CUSTOMER', 1),
('khach3', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 'Đặng Quốc Cường',      '0983555666', 'cuong.dq@gmail.com',     'Phường Hà Huy Tập, TP. Vinh', 'CUSTOMER', 1);

INSERT INTO vehicles (customer_id, license_plate, brand, model, manufacture_year, color, mileage) VALUES
(5, '37A-567.89', 'Toyota',  'Vios 1.5G',      2021, 'Trắng ngọc trai', 42000),
(5, '37A-889.12', 'Mazda',   'CX-5 2.0',       2023, 'Đỏ pha lê',       18500),
(6, '37K-234.56', 'Honda',   'CR-V L',         2020, 'Đen ánh kim',     65000),
(6, '37A-991.02', 'Hyundai', 'Accent AT',      2022, 'Bạc',             31000),
(7, '37C-412.78', 'Ford',    'Ranger Wildtrak',2021, 'Cam',             54000);

INSERT INTO services (service_code, name, category, description, price, estimated_minutes, is_active) VALUES
('DV01', 'Bảo dưỡng định kỳ cấp 5.000 km',      'Bảo dưỡng',       'Thay dầu động cơ, kiểm tra lọc gió, áp suất lốp, nước làm mát và hệ thống đèn.', 450000,  60,  1),
('DV02', 'Bảo dưỡng định kỳ cấp 40.000 km',     'Bảo dưỡng',       'Kiểm tra toàn diện hệ thống gầm, phanh, bugi, dầu hộp số, lọc nhiên liệu và cân chỉnh thước lái.', 1800000, 180, 1),
('DV03', 'Kiểm tra & bảo dưỡng hệ thống phanh', 'Gầm - Phanh',     'Vệ sinh cụm phanh 4 bánh, kiểm tra độ dày má phanh, láng đĩa phanh nếu cần.', 500000,  90,  1),
('DV04', 'Vệ sinh & nạp gas điều hòa ô tô',     'Điện - Điều hòa', 'Vệ sinh giàn lạnh nội soi, thay lọc gió điều hòa, bổ sung gas lạnh R134a.', 750000,  90,  1),
('DV05', 'Chẩn đoán lỗi động cơ bằng máy OBD-II','Động cơ',        'Đọc & xóa mã lỗi ECU, kiểm tra cảm biến, kim phun và hiệu suất đốt nhiên liệu.', 350000,  45,  1),
('DV06', 'Cân bằng động & chỉnh độ chụm 4 bánh','Gầm - Phanh',     'Cân bằng động 4 bánh xe, căn chỉnh góc đặt bánh xe bằng thiết bị laser 3D.', 600000,  75,  1),
('DV07', 'Thay ắc quy & kiểm tra máy phát điện','Điện - Điều hòa', 'Đo dòng sạc máy phát, kiểm tra rò điện và lắp đặt ắc quy mới đúng thông số.', 250000,  40,  1),
('DV08', 'Sơn dặm & đánh bóng phục hồi thân vỏ','Đồng sơn',        'Xử lý vết trầy xước, sơn dặm chuẩn màu hãng và đánh bóng phủ bảo vệ.', 1200000, 240, 1);

INSERT INTO parts (part_code, name, brand, unit, unit_price, stock_quantity, min_stock, description) VALUES
('PT01', 'Dầu động cơ tổng hợp 5W-30 (Can 4L)', 'Castrol Magnatec', 'Can', 680000,  28, 8,  'Dầu nhớt tổng hợp toàn phần cho xe xăng/diesel đời mới'),
('PT02', 'Lọc dầu động cơ chính hãng',          'Toyota / Denso',   'Cái', 185000,  35, 10, 'Lọc cặn dầu bôi trơn, thay mỗi 10.000 km'),
('PT03', 'Lọc gió động cơ',                     'Bosch',            'Cái', 240000,  20, 6,  'Lọc bụi không khí nạp vào buồng đốt'),
('PT04', 'Lọc gió điều hòa than hoạt tính',     'Denso',            'Cái', 290000,  16, 6,  'Khử mùi và lọc bụi mịn PM2.5 cho cabin'),
('PT05', 'Bộ má phanh trước (4 miếng)',         'Brembo',           'Bộ',  1250000, 10, 4,  'Má phanh gốm ít bụi, giảm tiếng ồn'),
('PT06', 'Bugi Iridium cao cấp',                'NGK',              'Cái', 320000,  24, 8,  'Đánh lửa ổn định, tuổi thọ 80.000 - 100.000 km'),
('PT07', 'Ắc quy khô 12V - 60Ah',               'Varta',            'Bình',1850000, 3,  5,  'Ắc quy miễn bảo dưỡng - Sắp hết tồn kho'),
('PT08', 'Nước làm mát động cơ màu đỏ (4L)',    'Toyota LLC',       'Can', 380000,  14, 5,  'Chống sôi, chống ăn mòn két nước'),
('PT09', 'Gạt mưa silicon không xương (Cặp)',   'Bosch AeroTwin',   'Cặp', 450000,  18, 5,  'Gạt sạch êm, chịu nắng mưa tốt'),
('PT10', 'Gas lạnh điều hòa R134a (Lon)',       'Honeywell',        'Lon', 220000,  4,  6,  'Gas lạnh tinh khiết cho hệ thống điều hòa - Sắp hết tồn kho');

-- Lich hen mau
INSERT INTO appointments (appointment_code, customer_id, vehicle_id, appointment_date, time_slot, notes, status) VALUES
('LH-20261205-001', 5, 1, CURDATE(),                     '08:00', 'Xe đến mốc 42.000km, cần bảo dưỡng và kiểm tra phanh có tiếng kêu nhẹ.', 'COMPLETED'),
('LH-20261205-002', 6, 3, CURDATE(),                     '09:30', 'Điều hòa làm mát chậm vào buổi trưa, nhờ kiểm tra nạp gas.',             'IN_PROGRESS'),
('LH-20261205-003', 7, 5, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:30', 'Đèn Check Engine báo sáng, cần quét lỗi động cơ.',                 'CONFIRMED'),
('LH-20261205-004', 5, 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '13:30', 'Bảo dưỡng định kỳ 20.000km và cân bằng động 4 bánh.',              'PENDING');

INSERT INTO appointment_services (appointment_id, service_id) VALUES
(1, 1), (1, 3),
(2, 4),
(3, 5),
(4, 1), (4, 6);

-- Phieu sua chua mau
INSERT INTO repair_orders (order_code, appointment_id, customer_id, vehicle_id, mechanic_id, diagnosis, status, total_service_cost, total_part_cost, total_amount, received_at, completed_at) VALUES
('RO-20261205-001', 1, 5, 1, 2, 'Dầu động cơ đã đen, má phanh trước mòn 80%, đã thay dầu, lọc dầu và bộ má phanh trước.', 'PAID', 950000, 2115000, 3065000, DATE_SUB(NOW(), INTERVAL 4 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR)),
('RO-20261205-002', 2, 6, 3, 3, 'Lọc gió điều hòa bám nhiều bụi, áp suất gas thấp. Đang vệ sinh giàn lạnh và nạp bổ sung gas.', 'REPAIRING', 750000, 510000, 1260000, DATE_SUB(NOW(), INTERVAL 1 HOUR), NULL),
('RO-20261205-003', NULL, 6, 4, 4, 'Khách vãng lai vào kiểm tra đề yếu buổi sáng. Ắc quy sụt áp dưới 11.5V, đề xuất thay bình mới.', 'COMPLETED', 250000, 1850000, 2100000, DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_SUB(NOW(), INTERVAL 30 MINUTE));

INSERT INTO repair_order_services (repair_order_id, service_id, quantity, unit_price, subtotal) VALUES
(1, 1, 1, 450000, 450000),
(1, 3, 1, 500000, 500000),
(2, 4, 1, 750000, 750000),
(3, 7, 1, 250000, 250000);

INSERT INTO repair_order_parts (repair_order_id, part_id, quantity, unit_price, subtotal) VALUES
(1, 1, 1, 680000,  680000),
(1, 2, 1, 185000,  185000),
(1, 5, 1, 1250000, 1250000),
(2, 4, 1, 290000,  290000),
(2, 10, 1, 220000, 220000),
(3, 7, 1, 1850000, 1850000);

-- Hoa don mau cho phieu 1 (da thanh toan)
INSERT INTO invoices (invoice_code, repair_order_id, payment_method, payment_status, discount, total_amount, paid_at, created_by) VALUES
('HD-20261205-001', 1, 'BANK_TRANSFER', 'PAID', 65000, 3000000, DATE_SUB(NOW(), INTERVAL 2 HOUR), 1);

-- ===== Bang bo sung v2: duyet phat sinh, suc khoe xe, danh gia sao =====
CREATE TABLE IF NOT EXISTS repair_order_approvals ( id INT AUTO_INCREMENT PRIMARY KEY, repair_order_id INT NOT NULL, title VARCHAR(200) NOT NULL, reason TEXT NULL, estimated_cost DECIMAL(12, 0) NOT NULL DEFAULT 0, status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING', created_by INT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, responded_at TIMESTAMP NULL, customer_note VARCHAR(255) NULL, CONSTRAINT fk_approval_order FOREIGN KEY (repair_order_id) REFERENCES repair_orders(id) ON DELETE CASCADE, CONSTRAINT fk_approval_user FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS inspection_items ( id INT AUTO_INCREMENT PRIMARY KEY, repair_order_id INT NOT NULL, item_name VARCHAR(100) NOT NULL, status ENUM('GOOD', 'WARNING', 'CRITICAL') NOT NULL DEFAULT 'GOOD', note VARCHAR(255) NULL, image_url VARCHAR(255) NULL, UNIQUE KEY uq_inspection_item (repair_order_id, item_name), CONSTRAINT fk_inspection_order FOREIGN KEY (repair_order_id) REFERENCES repair_orders(id) ON DELETE CASCADE) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS reviews ( id INT AUTO_INCREMENT PRIMARY KEY, repair_order_id INT NOT NULL UNIQUE, customer_id INT NOT NULL, rating TINYINT NOT NULL, comment TEXT NULL, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, CONSTRAINT fk_review_order FOREIGN KEY (repair_order_id) REFERENCES repair_orders(id) ON DELETE CASCADE, CONSTRAINT fk_review_customer FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
