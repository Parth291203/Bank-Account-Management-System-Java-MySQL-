-- --------------------------------------------------
-- 1. Create Database
-- --------------------------------------------------
CREATE DATABASE IF NOT EXISTS bankdb;
USE bankdb;

-- --------------------------------------------------
-- 2. Drop Tables in Correct Order
-- --------------------------------------------------
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;

-- --------------------------------------------------
-- 3. Create Accounts Table
-- --------------------------------------------------
CREATE TABLE accounts (
    account_number INT PRIMARY KEY,
    owner VARCHAR(100) NOT NULL,
    balance DOUBLE NOT NULL
);

-- --------------------------------------------------
-- 4. Create Transactions Table
-- --------------------------------------------------
CREATE TABLE transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    account_number INT NOT NULL,
    detail VARCHAR(255) NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON DELETE CASCADE
);

-- --------------------------------------------------
-- 5. Insert Sample Data
-- --------------------------------------------------
INSERT IGNORE INTO accounts (account_number, owner, balance) VALUES 
(1001, 'Alice', 5000.00),
(1002, 'Bob', 3000.00),
(1003, 'Charlie', 7000.50);

-- --------------------------------------------------
-- 6. Verify Tables
-- --------------------------------------------------
SELECT * FROM accounts;
SELECT * FROM transactions;
