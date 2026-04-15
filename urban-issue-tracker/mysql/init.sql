CREATE DATABASE IF NOT EXISTS urban_issue_db

    CHARACTER SET utf8mb4

    COLLATE utf8mb4_unicode_ci;
 
USE urban_issue_db;
 
CREATE TABLE IF NOT EXISTS wards (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    name VARCHAR(100) NOT NULL UNIQUE,

    district VARCHAR(100),

    state VARCHAR(100),

    created_at DATETIME DEFAULT CURRENT_TIMESTAMP

);
 
CREATE TABLE IF NOT EXISTS users (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    name VARCHAR(100) NOT NULL,

    email VARCHAR(150) NOT NULL UNIQUE,

    password VARCHAR(255) NOT NULL,

    phone VARCHAR(20),

    address VARCHAR(255),

    role ENUM('ADMIN','MUNICIPALITY','ENGINEER','CITIZEN') NOT NULL,

    status ENUM('ACTIVE','INACTIVE') DEFAULT 'ACTIVE',

    ward_id BIGINT,

    email_verified BOOLEAN DEFAULT FALSE,

    must_change_password BOOLEAN DEFAULT FALSE,

    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (ward_id) REFERENCES wards(id)

);
 
CREATE TABLE IF NOT EXISTS categories (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    name VARCHAR(100) NOT NULL UNIQUE,

    description VARCHAR(255)

);
 
CREATE TABLE IF NOT EXISTS issues (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    title VARCHAR(200) NOT NULL,

    description TEXT NOT NULL,

    category_id BIGINT NOT NULL,

    status ENUM('REPORTED','ASSIGNED','IN_PROGRESS','RESOLVED','CLOSED','ESCALATED','SENT_BACK') DEFAULT 'REPORTED',

    latitude DOUBLE,

    longitude DOUBLE,

    address VARCHAR(255),

    ward_id BIGINT,

    citizen_id BIGINT NOT NULL,

    engineer_id BIGINT,

    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    closed_at DATETIME,

    FOREIGN KEY (category_id) REFERENCES categories(id),

    FOREIGN KEY (ward_id) REFERENCES wards(id),

    FOREIGN KEY (citizen_id) REFERENCES users(id),

    FOREIGN KEY (engineer_id) REFERENCES users(id)

);
 
CREATE TABLE IF NOT EXISTS issue_photos (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    issue_id BIGINT NOT NULL,

    photo_url VARCHAR(500) NOT NULL,

    photo_type ENUM('REPORT','RESOLUTION'),

    uploaded_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (issue_id) REFERENCES issues(id) ON DELETE CASCADE

);
 
CREATE TABLE IF NOT EXISTS issue_status_history (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    issue_id BIGINT NOT NULL,

    previous_status VARCHAR(50),

    new_status VARCHAR(50) NOT NULL,

    changed_by BIGINT,

    remarks TEXT,

    changed_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (issue_id) REFERENCES issues(id) ON DELETE CASCADE,

    FOREIGN KEY (changed_by) REFERENCES users(id)

);
 
CREATE TABLE IF NOT EXISTS notifications (

    id BIGINT AUTO_INCREMENT PRIMARY KEY,

    user_id BIGINT NOT NULL,

    message TEXT NOT NULL,

    is_read BOOLEAN DEFAULT FALSE,

    issue_id BIGINT,

    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE

);
 
-- Seed Wards

INSERT IGNORE INTO wards (name, district, state) VALUES

    ('Ward 1 - Anna Nagar', 'Chennai', 'Tamil Nadu'),

    ('Ward 2 - Adyar', 'Chennai', 'Tamil Nadu'),

    ('Ward 3 - Velachery', 'Chennai', 'Tamil Nadu'),

    ('Ward 4 - Tambaram', 'Chennai', 'Tamil Nadu');
 
-- Seed Categories

INSERT IGNORE INTO categories (name, description) VALUES

    ('Pothole', 'Road surface damage and potholes'),

    ('Streetlight', 'Broken or non-functional streetlights'),

    ('Water Leak', 'Water pipe leakage or waterlogging'),

    ('Garbage', 'Uncollected garbage or illegal dumping'),

    ('Sewage', 'Sewage overflow or blocked drains'),

    ('Tree Fall', 'Fallen trees blocking roads');
 