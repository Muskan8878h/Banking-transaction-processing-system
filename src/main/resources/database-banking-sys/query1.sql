CREATE DATABASE banking_db;
DROP DATABASE banking_db;
USE banking_db;

SELECT DATABASE();


USE banking_db;

CREATE TABLE customers (
    customer_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL UNIQUE,
    address VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

SHOW TABLES;

DESCRIBE customers;


USE banking_db;

CREATE TABLE users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,

    username VARCHAR(50) NOT NULL UNIQUE,

    password VARCHAR(255) NOT NULL,

    role ENUM('ADMIN', 'CUSTOMER') NOT NULL,

    customer_id BIGINT UNIQUE,

    is_active BOOLEAN DEFAULT TRUE,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_user_customer
    FOREIGN KEY (customer_id)
    REFERENCES customers(customer_id)
);

SHOW TABLES;

DESCRIBE users;



USE banking_db;

CREATE TABLE accounts (

    account_id BIGINT AUTO_INCREMENT PRIMARY KEY,

    account_number VARCHAR(30) NOT NULL UNIQUE,

    customer_id BIGINT NOT NULL,

    account_type ENUM('SAVINGS', 'CURRENT') NOT NULL,

    balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,

    status ENUM('ACTIVE', 'INACTIVE', 'BLOCKED') NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_account_customer
    FOREIGN KEY (customer_id)
    REFERENCES customers(customer_id),

    CONSTRAINT chk_account_balance
    CHECK (balance >= 0)

);


SHOW TABLES;

DESCRIBE accounts;


USE banking_db;

CREATE TABLE transactions (

    transaction_id VARCHAR(50) PRIMARY KEY,

    source_account_id BIGINT,

    destination_account_id BIGINT,

    amount DECIMAL(15,2) NOT NULL,

    transaction_type ENUM(
        'DEPOSIT',
        'WITHDRAWAL',
        'TRANSFER'
    ) NOT NULL,

    status ENUM(
        'PROCESSING',
        'SUCCESS',
        'FAILED',
        'REJECTED'
    ) NOT NULL DEFAULT 'PROCESSING',

    failure_reason VARCHAR(255),

    channel ENUM(
        'ATM',
        'INTERNET_BANKING',
        'MOBILE_BANKING',
        'BRANCH'
    ),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    processed_at TIMESTAMP NULL,

    CONSTRAINT fk_transaction_source
    FOREIGN KEY (source_account_id)
    REFERENCES accounts(account_id),

    CONSTRAINT fk_transaction_destination
    FOREIGN KEY (destination_account_id)
    REFERENCES accounts(account_id),

    CONSTRAINT chk_transaction_amount
    CHECK (amount > 0),

    CONSTRAINT chk_different_accounts
    CHECK (
        source_account_id IS NULL
        OR destination_account_id IS NULL
        OR source_account_id <> destination_account_id
    )

);

CREATE INDEX idx_transaction_source
ON transactions(source_account_id);

CREATE INDEX idx_transaction_destination
ON transactions(destination_account_id);

CREATE INDEX idx_transaction_status
ON transactions(status);

CREATE INDEX idx_transaction_created
ON transactions(created_at);

SHOW TABLES;

DESCRIBE transactions;



USE banking_db;

CREATE TABLE transaction_audit (
    audit_id BIGINT AUTO_INCREMENT PRIMARY KEY,

    transaction_id VARCHAR(50) NOT NULL,

    account_id BIGINT,

    action VARCHAR(50) NOT NULL,

    result ENUM('PROCESSING', 'SUCCESS', 'FAILED', 'REJECTED') NOT NULL,

    reason VARCHAR(255),

    thread_name VARCHAR(100),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_audit_transaction
    FOREIGN KEY (transaction_id)
    REFERENCES transactions(transaction_id),

    CONSTRAINT fk_audit_account
    FOREIGN KEY (account_id)
    REFERENCES accounts(account_id)
);

CREATE INDEX idx_audit_transaction
ON transaction_audit(transaction_id);

CREATE INDEX idx_audit_created
ON transaction_audit(created_at);


USE banking_db;

SHOW TABLES;

DESCRIBE transaction_audit;


USE banking_db;

CREATE TABLE failed_transactions (
    failure_id BIGINT AUTO_INCREMENT PRIMARY KEY,

    transaction_id VARCHAR(50) NOT NULL UNIQUE,

    account_id BIGINT,

    failure_category VARCHAR(80) NOT NULL,

    failure_reason VARCHAR(255) NOT NULL,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_failure_transaction
    FOREIGN KEY (transaction_id)
    REFERENCES transactions(transaction_id),

    CONSTRAINT fk_failure_account
    FOREIGN KEY (account_id)
    REFERENCES accounts(account_id)
);

CREATE INDEX idx_failure_category
ON failed_transactions(failure_category);

CREATE INDEX idx_failure_created
ON failed_transactions(created_at);


USE banking_db;

SHOW TABLES;

DESCRIBE failed_transactions;

USE banking_db;

SELECT DATABASE();

USE banking_db;

INSERT INTO customers (full_name, email, phone, address)
VALUES
('Rahul Sharma', 'rahul@gmail.com', '9876543210', 'Ludhiana'),
('Priya Verma', 'priya@gmail.com', '9876543211', 'Chandigarh'),
('Aman Singh', 'aman@gmail.com', '9876543212', 'Patiala');

SELECT * FROM customers;



USE banking_db;

INSERT INTO accounts
(account_number, customer_id, account_type, balance, status)
VALUES
('BANK100001', 1, 'SAVINGS', 10000.00, 'ACTIVE'),
('BANK100002', 2, 'SAVINGS', 15000.00, 'ACTIVE'),
('BANK100003', 3, 'SAVINGS', 20000.00, 'ACTIVE');


SELECT * FROM accounts;


USE banking_db;

INSERT INTO users
(username, password, role, customer_id, is_active)
VALUES
('admin', 'TEMP_ADMIN_PASSWORD', 'ADMIN', NULL, TRUE),
('rahul', 'TEMP_RAHUL_PASSWORD', 'CUSTOMER', 1, TRUE),
('priya', 'TEMP_PRIYA_PASSWORD', 'CUSTOMER', 2, TRUE),
('aman', 'TEMP_AMAN_PASSWORD', 'CUSTOMER', 3, TRUE);


SELECT * FROM users;


USE banking_db;

SELECT account_number, balance
FROM accounts
WHERE account_id = 1;

USE banking_db;

SELECT account_id, account_number, balance
FROM accounts
WHERE account_id = 1;

USE banking_db;

SELECT *
FROM transactions
WHERE source_account_id = 1
   OR destination_account_id = 1
ORDER BY created_at DESC;


USE banking_db;

DESCRIBE transactions;

USE banking_db;

SELECT COUNT(*) AS total_transactions
FROM transactions;

SELECT COUNT(*) AS total_transactions
FROM transactions;

SELECT * FROM transactions;

SELECT DATABASE();

SELECT COUNT(*) AS total_transactions
FROM banking_db.transactions;

SELECT *
FROM banking_db.transactions;

USE banking_db;

SELECT COUNT(*) AS total_transactions
FROM transactions;

USE banking_db;

SELECT *
FROM transactions
ORDER BY created_at DESC;

SELECT COUNT(*) AS total_transactions
FROM transactions;

SELECT
    transaction_id,
    source_account_id,
    destination_account_id,
    amount,
    transaction_type,
    status,
    channel,
    created_at,
    processed_at
FROM transactions;

USE banking_db;

SELECT *
FROM transaction_audit
ORDER BY audit_id DESC;

USE banking_db;

SELECT transaction_id, transaction_type, amount, status, failure_reason
FROM transactions
ORDER BY processed_at DESC
LIMIT 5;

SELECT * 
FROM failed_transactions
ORDER BY created_at DESC
LIMIT 5;

SELECT account_id, account_number, balance, status
FROM accounts
WHERE account_id = 3;

DESCRIBE accounts;

SELECT account_id, account_number, balance, status
FROM accounts
WHERE account_id = 3;

SELECT account_id, balance, status
FROM accounts
WHERE account_id = 3;

SELECT *
FROM transactions
ORDER BY processed_at DESC
LIMIT 5;

USE banking_db;

SELECT * FROM transaction_audit;

DESCRIBE transaction_audit;

SELECT
    audit_id,
    transaction_id,
    account_id,
    action,
    result,
    reason,
    created_at
FROM transaction_audit
ORDER BY audit_id DESC
LIMIT 10;

SELECT *
FROM transaction_audit
WHERE transaction_id = 'TXN-d811a634-0426-41f6-8006-1e7ca2789a90';

USE banking_db;

SELECT account_id, account_number, balance, status
FROM accounts
ORDER BY account_id;

SELECT account_id, account_number, balance, status
FROM accounts
WHERE account_id IN (2, 3)
ORDER BY account_id;

SELECT *
FROM transactions
WHERE transaction_type = 'TRANSFER'
ORDER BY processed_at DESC;

SELECT *
FROM transaction_audit
ORDER BY audit_id DESC
LIMIT 10;

SELECT *
FROM failed_transactions
ORDER BY created_at DESC
LIMIT 5;
SELECT *
FROM transactions
ORDER BY processed_at DESC
LIMIT 5;

SELECT *
FROM transaction_audit
ORDER BY created_at DESC
LIMIT 5;

SELECT *
FROM transaction_audit
ORDER BY created_at DESC
LIMIT 5;

SELECT account_id, account_number, balance
FROM accounts
WHERE account_id IN (2, 3);

USE banking_db;

SELECT *
FROM transactions
WHERE transaction_id = 'TXN-97d7bd74-3e4b-498a-a82a-e0188553ab09';

USE banking_db;

SHOW TABLES;

DESCRIBE customers;

USE banking_db;

DESCRIBE accounts;

SELECT account_id, account_number, customer_id, balance, status
FROM accounts;


SELECT * FROM customers WHERE customer_id = 1;