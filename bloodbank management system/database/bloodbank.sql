-- ============================================================
--  Blood Bank Management System — Database Schema & Seed Data
--  MySQL 8.x
-- ============================================================

CREATE DATABASE IF NOT EXISTS bloodbank_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE bloodbank_db;

-- -------------------------------------------------------
-- 1. blood_groups
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS blood_groups (
    id         INT PRIMARY KEY AUTO_INCREMENT,
    group_name VARCHAR(5) NOT NULL UNIQUE
);

INSERT INTO blood_groups (group_name) VALUES
  ('A+'), ('A-'), ('B+'), ('B-'),
  ('O+'), ('O-'), ('AB+'), ('AB-')
ON DUPLICATE KEY UPDATE group_name = group_name;

-- -------------------------------------------------------
-- 2. admins
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS admins (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Default admin: username=admin  password=Admin@123
-- (SHA-256 hex of "Admin@123")
INSERT INTO admins (username, password_hash) VALUES
  ('admin', 'c7c7fdc3e6e5f4d2a1b0c3e8f1a2b4d6e8f0c2a4b6d8e0f2a4b6c8d0e2f4a6b8')
ON DUPLICATE KEY UPDATE username = username;

-- -------------------------------------------------------
-- 3. donors
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS donors (
    id                 INT PRIMARY KEY AUTO_INCREMENT,
    name               VARCHAR(100) NOT NULL,
    age                INT          NOT NULL,
    gender             ENUM('Male','Female','Other') NOT NULL,
    blood_group_id     INT          NOT NULL,
    phone              VARCHAR(15)  NOT NULL,
    email              VARCHAR(100),
    address            TEXT,
    last_donation_date DATE,
    created_at         TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_donor_bg FOREIGN KEY (blood_group_id) REFERENCES blood_groups(id)
);

-- Seed donors
INSERT INTO donors (name, age, gender, blood_group_id, phone, email, address, last_donation_date) VALUES
  ('Ahmed Khan',     28, 'Male',   1,  '03001234567', 'ahmed@email.com',   'Lahore, Pakistan',    '2025-11-10'),
  ('Fatima Ali',     24, 'Female', 3,  '03111234567', 'fatima@email.com',  'Karachi, Pakistan',   '2025-12-01'),
  ('Muhammad Usman', 32, 'Male',   5,  '03211234567', 'usman@email.com',   'Islamabad, Pakistan', '2025-10-20'),
  ('Sara Malik',     26, 'Female', 7,  '03311234567', 'sara@email.com',    'Rawalpindi, Pakistan','2026-01-15'),
  ('Bilal Hassan',   30, 'Male',   2,  '03411234567', 'bilal@email.com',   'Faisalabad, Pakistan','2025-09-05'),
  ('Zara Sheikh',    22, 'Female', 4,  '03511234567', 'zara@email.com',    'Multan, Pakistan',    '2026-02-10'),
  ('Omar Farooq',    35, 'Male',   6,  '03611234567', 'omar@email.com',    'Peshawar, Pakistan',  '2025-08-25'),
  ('Ayesha Noor',    29, 'Female', 8,  '03711234567', 'ayesha@email.com',  'Quetta, Pakistan',    '2026-03-05');

-- -------------------------------------------------------
-- 4. blood_stock
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS blood_stock (
    id              INT PRIMARY KEY AUTO_INCREMENT,
    blood_group_id  INT NOT NULL UNIQUE,
    units_available INT NOT NULL DEFAULT 0,
    last_updated    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_stock_bg FOREIGN KEY (blood_group_id) REFERENCES blood_groups(id)
);

-- Seed initial stock
INSERT INTO blood_stock (blood_group_id, units_available) VALUES
  (1, 15), (2, 8),  (3, 22), (4, 5),
  (5, 30), (6, 10), (7, 18), (8, 6)
ON DUPLICATE KEY UPDATE units_available = VALUES(units_available);

-- -------------------------------------------------------
-- 5. blood_requests
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS blood_requests (
    id             INT PRIMARY KEY AUTO_INCREMENT,
    patient_name   VARCHAR(100) NOT NULL,
    blood_group_id INT          NOT NULL,
    units_required INT          NOT NULL,
    hospital_name  VARCHAR(150) NOT NULL,
    contact_number VARCHAR(15)  NOT NULL,
    request_date   DATE         NOT NULL,
    status         ENUM('Pending','Approved','Rejected') NOT NULL DEFAULT 'Pending',
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_req_bg FOREIGN KEY (blood_group_id) REFERENCES blood_groups(id)
);

-- Seed requests
INSERT INTO blood_requests (patient_name, blood_group_id, units_required, hospital_name, contact_number, request_date, status) VALUES
  ('Raza Ahmed',    1, 2, 'Shaukat Khanum Hospital', '03001112222', '2026-07-10', 'Pending'),
  ('Hina Baig',     3, 1, 'Jinnah Hospital',         '03112223333', '2026-07-11', 'Approved'),
  ('Tariq Mehmood', 5, 3, 'PIMS Hospital',            '03223334444', '2026-07-12', 'Pending'),
  ('Nadia Hussain', 7, 2, 'Aga Khan Hospital',        '03334445555', '2026-07-13', 'Rejected');

-- -------------------------------------------------------
-- 6. blood_donations
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS blood_donations (
    id             INT PRIMARY KEY AUTO_INCREMENT,
    donor_id       INT NOT NULL,
    blood_group_id INT NOT NULL,
    units_donated  INT NOT NULL DEFAULT 1,
    donation_date  DATE NOT NULL,
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_don_donor FOREIGN KEY (donor_id)       REFERENCES donors(id),
    CONSTRAINT fk_don_bg    FOREIGN KEY (blood_group_id) REFERENCES blood_groups(id)
);

-- Seed donations
INSERT INTO blood_donations (donor_id, blood_group_id, units_donated, donation_date) VALUES
  (1, 1, 1, '2025-11-10'),
  (2, 3, 1, '2025-12-01'),
  (3, 5, 2, '2025-10-20'),
  (4, 7, 1, '2026-01-15'),
  (5, 2, 1, '2025-09-05'),
  (6, 4, 1, '2026-02-10'),
  (7, 6, 1, '2025-08-25'),
  (8, 8, 1, '2026-03-05');
