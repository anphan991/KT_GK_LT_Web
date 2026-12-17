-- Schema MySQL tu phan tich cho website Quan ly tai chinh ca nhan - De 02 (MSSV 24162004)
CREATE DATABASE IF NOT EXISTS de02_finance_24162004
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE de02_finance_24162004;

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    fullname VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(20),
    monthly_budget_limit DECIMAL(15,2) NOT NULL DEFAULT 15000000.00,
    avatar VARCHAR(500),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS financial_wallets (
    wallet_id INT AUTO_INCREMENT PRIMARY KEY,
    wallet_name VARCHAR(100) NOT NULL,
    wallet_type VARCHAR(30) NOT NULL,
    balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    account_ref VARCHAR(50),
    user_id INT NOT NULL,
    CONSTRAINT fk_wallet_user_de02 FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS category (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(120) NOT NULL,
    category_code VARCHAR(60) NOT NULL UNIQUE,
    flow_type VARCHAR(20) NOT NULL,
    icon_color VARCHAR(30) DEFAULT '#2358c4',
    monthly_quota DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    description VARCHAR(300),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    user_id INT,
    CONSTRAINT fk_cat_user_de02 FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tasks (
    task_id INT AUTO_INCREMENT PRIMARY KEY,
    task_code VARCHAR(30) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    flow_type VARCHAR(20) NOT NULL,
    due_date DATE NOT NULL,
    transaction_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    evidence_image VARCHAR(500),
    evidence_note VARCHAR(250),
    description VARCHAR(500),
    category_id INT NOT NULL,
    wallet_id INT,
    user_id INT NOT NULL,
    CONSTRAINT fk_task_cat_de02 FOREIGN KEY (category_id) REFERENCES category(category_id),
    CONSTRAINT fk_task_wallet_de02 FOREIGN KEY (wallet_id) REFERENCES financial_wallets(wallet_id),
    CONSTRAINT fk_task_user_de02 FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;
