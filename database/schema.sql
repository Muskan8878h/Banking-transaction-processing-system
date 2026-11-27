-- =============================================================================
-- SkyBank Banking Transaction Processing System
-- Database Schema - Complete DDL
-- =============================================================================
-- Author      : SkyBank Engineering Team
-- Version     : 1.0.0
-- Description : Full schema definition for SkyBank core banking tables.
--               Uses pessimistic locking (SELECT FOR UPDATE) for concurrent
--               balance updates and optimistic locking (version column) as
--               a fallback / conflict-detection mechanism.
-- =============================================================================

CREATE DATABASE IF NOT EXISTS skybank
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE skybank;

-- ---------------------------------------------------------------------------
-- TABLE: customer
-- Stores registered users of the banking application.
-- Roles: CUSTOMER (retail user), ADMIN (back-office operations)
-- ---------------------------------------------------------------------------
CREATE TABLE customer (
    customer_id BIGINT          AUTO_INCREMENT PRIMARY KEY COMMENT 'Surrogate PK, auto-incremented',
    name        VARCHAR(100)    NOT NULL                   COMMENT 'Full legal name of the customer',
    email       VARCHAR(150)    NOT NULL                   COMMENT 'Unique e-mail used for login/notifications',
    phone       VARCHAR(20)                                COMMENT 'Mobile number with country code, nullable',
    username    VARCHAR(50)     NOT NULL                   COMMENT 'Unique login handle',
    password    VARCHAR(255)    NOT NULL                   COMMENT 'BCrypt-hashed password (cost factor 10)',
    role        ENUM('CUSTOMER','ADMIN')
                                NOT NULL DEFAULT 'CUSTOMER' COMMENT 'Access-control role',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'UTC wall-clock of account creation',
    is_active   TINYINT(1)      NOT NULL DEFAULT 1         COMMENT '1 = active, 0 = soft-deleted / disabled',

    CONSTRAINT uq_customer_email    UNIQUE (email),
    CONSTRAINT uq_customer_username UNIQUE (username),
    CONSTRAINT chk_email            CHECK  (email LIKE '%@%.%')
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Core user/customer registry';


-- ---------------------------------------------------------------------------
-- TABLE: account
-- Each customer may hold multiple bank accounts.
-- Locking strategy:
--   Primary  : Pessimistic — SELECT … FOR UPDATE before every balance mutation.
--   Fallback : Optimistic  — `version` column for OCC conflict detection.
-- ---------------------------------------------------------------------------
CREATE TABLE account (
    account_id   VARCHAR(20)   PRIMARY KEY                        COMMENT 'Human-readable ID, e.g. ACC1001',
    customer_id  BIGINT        NOT NULL                           COMMENT 'FK → customer.customer_id',
    account_type ENUM('SAVINGS','CURRENT','FIXED')
                               NOT NULL DEFAULT 'SAVINGS'         COMMENT 'Product type of the account',
    balance      DECIMAL(15,2) NOT NULL DEFAULT 0.00              COMMENT 'Current cleared balance in INR',
    status       ENUM('ACTIVE','INACTIVE','FROZEN','CLOSED')
                               NOT NULL DEFAULT 'ACTIVE'          COMMENT 'Operational status of the account',
    version      BIGINT        NOT NULL DEFAULT 0                 COMMENT 'OCC version counter; incremented on every update',
    created_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'UTC timestamp of account opening',

    CONSTRAINT chk_balance          CHECK  (balance >= 0.00),
    CONSTRAINT fk_account_customer  FOREIGN KEY (customer_id)
        REFERENCES customer(customer_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    INDEX idx_account_customer (customer_id),
    INDEX idx_account_status   (status),
    INDEX idx_account_type     (account_type)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Bank accounts owned by customers';


-- ---------------------------------------------------------------------------
-- TABLE: transaction
-- Immutable ledger entry for every financial event.
-- ---------------------------------------------------------------------------
CREATE TABLE transaction (
    id                     BIGINT        AUTO_INCREMENT PRIMARY KEY COMMENT 'Internal surrogate PK',
    transaction_id         VARCHAR(50)   NOT NULL                   COMMENT 'Business-visible UUID/nano-id; idempotency key',
    source_account_id      VARCHAR(20)                              COMMENT 'Debit account; NULL for deposits',
    destination_account_id VARCHAR(20)                              COMMENT 'Credit account; NULL for withdrawals',
    amount                 DECIMAL(15,2) NOT NULL                   COMMENT 'Absolute value of the transaction in INR',
    type                   ENUM('DEPOSIT','WITHDRAWAL','TRANSFER')
                                         NOT NULL                   COMMENT 'Semantic type of the transaction',
    status                 ENUM('SUCCESS','FAILED','REJECTED','PENDING')
                                         NOT NULL DEFAULT 'PENDING' COMMENT 'Processing outcome',
    reason                 VARCHAR(500)                             COMMENT 'Human-readable description or rejection reason',
    created_at             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'UTC time request was received',
    processed_at           DATETIME                                 COMMENT 'UTC time processing completed (NULL if still pending)',

    CONSTRAINT uq_transaction_id UNIQUE  (transaction_id),
    CONSTRAINT chk_amount        CHECK   (amount > 0),

    -- Covering indexes for the most common access patterns
    INDEX idx_source_account      (source_account_id),
    INDEX idx_destination_account (destination_account_id),
    INDEX idx_status              (status),
    INDEX idx_created_at          (created_at),
    INDEX idx_type_status         (type, status)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Immutable transaction ledger; one row per financial event';


-- ---------------------------------------------------------------------------
-- TABLE: transaction_audit
-- Structured audit trail for every processing step (observability layer).
-- ---------------------------------------------------------------------------
CREATE TABLE transaction_audit (
    id              BIGINT       AUTO_INCREMENT PRIMARY KEY COMMENT 'Surrogate PK',
    transaction_id  VARCHAR(50)  NOT NULL                   COMMENT 'FK to transaction.transaction_id (soft ref)',
    account_id      VARCHAR(20)                             COMMENT 'Account involved in this audit step',
    thread_name     VARCHAR(100)                            COMMENT 'JVM thread that processed this step',
    operation       VARCHAR(100)                            COMMENT 'Business operation name, e.g. DEBIT_BALANCE',
    result          VARCHAR(50)                             COMMENT 'PASS / FAIL / PARTIAL etc.',
    duration_ms     BIGINT                                  COMMENT 'Wall-clock duration of the operation in milliseconds',
    error_category  VARCHAR(100)                            COMMENT 'Structured error code if result = FAIL',
    audit_timestamp DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'UTC time this audit row was written',

    INDEX idx_audit_txn_id    (transaction_id),
    INDEX idx_audit_account   (account_id),
    INDEX idx_audit_timestamp (audit_timestamp),
    INDEX idx_audit_result    (result)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Step-level audit trail for every transaction processing run';


-- ---------------------------------------------------------------------------
-- TABLE: failed_transaction
-- Detailed post-mortem record for every transaction that could not complete.
-- ---------------------------------------------------------------------------
CREATE TABLE failed_transaction (
    id              BIGINT         AUTO_INCREMENT PRIMARY KEY COMMENT 'Surrogate PK',
    transaction_id  VARCHAR(50)    NOT NULL                   COMMENT 'Links to transaction.transaction_id',
    error_category  VARCHAR(100)   NOT NULL                   COMMENT 'Structured error bucket, e.g. INSUFFICIENT_FUNDS',
    reason          VARCHAR(1000)                             COMMENT 'Human-readable failure description',
    account_id      VARCHAR(20)                               COMMENT 'Primary account implicated in the failure',
    amount          DECIMAL(15,2)                             COMMENT 'Amount that was attempted',
    type            VARCHAR(20)                               COMMENT 'Transaction type at time of failure',
    failed_at       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'UTC time of failure capture',
    stack_trace     TEXT                                      COMMENT 'Application stack trace (truncated to 65 KB)',

    INDEX idx_failed_category (error_category),
    INDEX idx_failed_account  (account_id),
    INDEX idx_failed_at       (failed_at),
    INDEX idx_failed_txn_id   (transaction_id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Post-mortem details for every failed / rejected transaction';

-- =============================================================================
-- END OF SCHEMA
-- =============================================================================
