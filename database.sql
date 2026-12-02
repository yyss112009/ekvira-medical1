-- ==========================================================
-- NEW EKVIRA MEDICAL AND GENERAL STORES, CHOPDA
-- Database Schema and Sample Data for MySQL
-- Developer: Yogesh Gokul Chitte
-- ==========================================================

CREATE DATABASE IF NOT EXISTS `ekvira_medical_db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ekvira_medical_db`;

-- 1. Users Table (Admin & Employee logins)
CREATE TABLE IF NOT EXISTS `users` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `full_name` VARCHAR(100) NOT NULL,
    `role` VARCHAR(20) NOT NULL, -- 'ROLE_ADMIN' or 'ROLE_EMPLOYEE'
    `profile_photo` VARCHAR(255) DEFAULT '/images/default-avatar.svg',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 2. Medicines Table
CREATE TABLE IF NOT EXISTS `medicines` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(150) NOT NULL,
    `type` VARCHAR(50) NOT NULL, -- Tablet, Syrup, Capsule, Injection, General, Generic
    `company` VARCHAR(100),
    `description` TEXT
);

-- 3. Stock Table (Batch, Expiry, Qty, Price)
CREATE TABLE IF NOT EXISTS `stock` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `medicine_name` VARCHAR(150) NOT NULL,
    `batch_number` VARCHAR(50) NOT NULL,
    `expiry_date` VARCHAR(20) NOT NULL, -- MM/YYYY
    `quantity` INT NOT NULL DEFAULT 0,
    `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 4. Agencies Table
CREATE TABLE IF NOT EXISTS `agencies` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `agency_name` VARCHAR(150) NOT NULL,
    `city` VARCHAR(100) NOT NULL,
    `district` VARCHAR(100) NOT NULL,
    `mobile_number` VARCHAR(20) NOT NULL,
    `email_id` VARCHAR(100),
    `agent_name` VARCHAR(100),
    `agent_mobile` VARCHAR(20),
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 5. Agency Bills Table (Bill no, amount, dates, status, paid date)
CREATE TABLE IF NOT EXISTS `agency_bills` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `agency_id` BIGINT NOT NULL,
    `bill_number` VARCHAR(50) NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL,
    `bill_date` VARCHAR(20) NOT NULL,
    `due_date` VARCHAR(20) NOT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'Pending', -- 'Pending' or 'Paid'
    `paid_date` VARCHAR(20) DEFAULT NULL,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`agency_id`) REFERENCES `agencies`(`id`) ON DELETE CASCADE
);

-- 6. Employees Table
CREATE TABLE IF NOT EXISTS `employees` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT UNIQUE,
    `name` VARCHAR(100) NOT NULL,
    `address` TEXT NOT NULL,
    `mobile` VARCHAR(20) NOT NULL,
    `email` VARCHAR(100),
    `monthly_salary` DECIMAL(10,2) NOT NULL,
    `joining_date` VARCHAR(20) NOT NULL,
    `photo_path` VARCHAR(255) DEFAULT '/images/default-avatar.svg',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE SET NULL
);

-- 7. Attendance Table
CREATE TABLE IF NOT EXISTS `attendance` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `employee_id` BIGINT NOT NULL,
    `attendance_date` DATE NOT NULL,
    `status` VARCHAR(20) NOT NULL, -- 'PRESENT', 'ABSENT', 'HOLIDAY'
    `scan_time` TIME,
    FOREIGN KEY (`employee_id`) REFERENCES `employees`(`id`) ON DELETE CASCADE
);

-- 8. Salary Records Table
CREATE TABLE IF NOT EXISTS `salary_records` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `employee_id` BIGINT NOT NULL,
    `salary_month` VARCHAR(20) NOT NULL, -- e.g. 'October 2026'
    `working_days` INT NOT NULL,
    `present_days` INT NOT NULL,
    `absent_days` INT NOT NULL,
    `total_salary` DECIMAL(10,2) NOT NULL,
    `per_day_salary` DECIMAL(10,2) NOT NULL,
    `salary_cut` DECIMAL(10,2) NOT NULL,
    `net_salary` DECIMAL(10,2) NOT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'Pending', -- 'Pending' or 'Paid'
    `payment_mode` VARCHAR(20), -- 'Online' or 'Offline'
    `paid_date` VARCHAR(20),
    `receipt_pdf_path` VARCHAR(255),
    FOREIGN KEY (`employee_id`) REFERENCES `employees`(`id`) ON DELETE CASCADE
);

-- 9. Short List Table
CREATE TABLE IF NOT EXISTS `short_list` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `item_name` VARCHAR(150) NOT NULL,
    `type_option` VARCHAR(50) NOT NULL, -- Tablet, Syrup, General item, Generic medicine
    `quantity` INT NOT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'Pending', -- Pending, Accepted, Ordered
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 10. Customer Bills Table
CREATE TABLE IF NOT EXISTS `bills` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `bill_number` VARCHAR(50) NOT NULL UNIQUE,
    `customer_name` VARCHAR(100) NOT NULL,
    `doctor_name` VARCHAR(100),
    `bill_date` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `total_amount` DECIMAL(10,2) NOT NULL,
    `payment_mode` VARCHAR(20) DEFAULT 'Cash',
    `pdf_path` VARCHAR(255)
);

-- 11. Bill Items Table
CREATE TABLE IF NOT EXISTS `bill_items` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `bill_id` BIGINT NOT NULL,
    `medicine_name` VARCHAR(150) NOT NULL,
    `batch_number` VARCHAR(50) NOT NULL,
    `expiry_date` VARCHAR(20) NOT NULL,
    `quantity` INT NOT NULL,
    `unit_price` DECIMAL(10,2) NOT NULL,
    `total_price` DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (`bill_id`) REFERENCES `bills`(`id`) ON DELETE CASCADE
);

-- 12. Borrowings (Udhar) Table
CREATE TABLE IF NOT EXISTS `borrowings` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `customer_name` VARCHAR(100) NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL,
    `address` TEXT NOT NULL,
    `mobile_number` VARCHAR(20),
    `status` VARCHAR(20) NOT NULL DEFAULT 'Unpaid', -- 'Unpaid' or 'Paid'
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `paid_date` DATETIME
);

-- 13. Licence Table
CREATE TABLE IF NOT EXISTS `licence` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `licence_number` VARCHAR(100) NOT NULL,
    `issue_date` VARCHAR(20),
    `expiry_date` VARCHAR(20),
    `file_path` VARCHAR(255),
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ==========================================================
-- Starter Demo Data (BCrypt hashed password for 'admin123')
-- ==========================================================
-- Passwords:
-- admin / admin123
-- yogesh / yogesh123

INSERT INTO `users` (`username`, `password`, `full_name`, `role`) VALUES
('admin', '$2a$10$wKz0b3U7bQZ.g0pB0V.PVOxQW4sBqvK8E71pUsm0pW12zRfgk/B2W', 'Owner Admin (New Ekvira)', 'ROLE_ADMIN');

-- Sample stock from presentation slides
INSERT INTO `stock` (`medicine_name`, `batch_number`, `expiry_date`, `quantity`, `price`) VALUES
('Paracetamol 500', 'B101', '12/2027', 120, 20.00),
('Paracip 650', 'B207', '08/2027', 8, 32.00),
('Parafast Syrup', 'S330', '05/2027', 40, 65.00),
('Para Kids Drop', 'K412', '03/2027', 25, 48.00),
('Cetirizine 10mg', 'C902', '09/2027', 6, 25.00),
('Amoxicillin 500', 'A551', '11/2026', 85, 95.00),
('Azithromycin 500', 'AZ10', '04/2027', 5, 115.00),
('Pantocid 40', 'P773', '01/2028', 150, 110.00),
('Dolo 650', 'DL44', '10/2027', 90, 31.00),
('Cough Syrup Honitus', 'H119', '07/2027', 30, 95.00);

-- Sample Agencies
INSERT INTO `agencies` (`id`, `agency_name`, `city`, `district`, `mobile_number`, `email_id`, `agent_name`, `agent_mobile`) VALUES
(1, 'A Agency Pharma Distributors', 'Jalgaon', 'Jalgaon', '9822011223', 'aagency@gmail.com', 'Ramesh Patil', '9423011223'),
(2, 'Shree Ganesh Medico', 'Chopda', 'Jalgaon', '9890123456', 'sgmedico@gmail.com', 'Suresh Jain', '9890987654'),
(3, 'Maharashtra Medical Suppliers', 'Dhule', 'Dhule', '9765432100', 'mahmed@gmail.com', 'Pravin Pawar', '9850123456');

-- Sample Agency Bills (Slide 13)
INSERT INTO `agency_bills` (`agency_id`, `bill_number`, `amount`, `bill_date`, `due_date`, `status`, `paid_date`) VALUES
(1, 'A-101', 25000.00, '20/10/2026', '05/11/2026', 'Pending', NULL),
(1, 'A-102', 18000.00, '02/10/2026', '17/10/2026', 'Paid 15/10', '15/10/2026'),
(1, 'A-103', 9500.00, '25/09/2026', '10/10/2026', 'Paid 08/10', '08/10/2026'),
(2, 'SG-501', 12400.00, '18/10/2026', '02/11/2026', 'Pending', NULL),
(3, 'MM-889', 31500.00, '15/10/2026', '30/10/2026', 'Pending', NULL);

-- Sample Short List (Slide 18)
INSERT INTO `short_list` (`item_name`, `type_option`, `quantity`, `status`) VALUES
('Cetirizine', 'Tablet', 100, 'Pending'),
('Cough Syrup', 'Syrup', 30, 'Pending'),
('Glucose Bottle', 'General item', 20, 'Pending'),
('Paracip 650', 'Tablet', 50, 'Pending');

-- Sample Borrowing (Udhar - Slide 21)
INSERT INTO `borrowings` (`customer_name`, `amount`, `address`, `mobile_number`, `status`) VALUES
('Customer A', 450.00, 'Chopda', '9890112233', 'Unpaid'),
('Bapu Patil', 820.00, 'Hingone, Chopda', '9422001122', 'Unpaid'),
('Vikas Chaudhari', 310.00, 'Station Road, Chopda', '9881122334', 'Unpaid');
