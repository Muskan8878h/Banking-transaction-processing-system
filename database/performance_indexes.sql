-- =============================================================================
-- SkyBank Banking Transaction Processing System
-- Performance Indexes — Justification and Creation Script
-- =============================================================================
-- All indexes here supplement the ones embedded in schema.sql.
-- Run schema.sql FIRST, then run this file.
--
-- Index naming convention:  idx_<table>_<column(s)>
-- Composite index column ordering: most selective / equality first,
-- then range predicates, then ORDER BY / GROUP BY columns.
-- =============================================================================

USE skybank;

-- ===========================================================================
-- TABLE: customer
-- ===========================================================================

/*
 * idx_customer_role_active  (role, is_active)
 * ─────────────────────────────────────────────────────────────────────────
 * WHAT  : Composite index on the two most common filter columns in admin
 *         dashboards and batch jobs.
 * WHY   : Queries like "list all active CUSTOMER-role users" or "count
 *         inactive admins" arrive frequently from the ops portal.
 *         Without this index, MySQL would do a full table scan
 *         (type=ALL) even when is_active=1 AND role='CUSTOMER' selects
 *         < 5% of rows.
 * QUERIES OPTIMISED:
 *   SELECT * FROM customer WHERE role = 'CUSTOMER' AND is_active = 1;
 *   SELECT COUNT(*) FROM customer WHERE is_active = 0;
 */
CREATE INDEX idx_customer_role_active
    ON customer (role, is_active);

/*
 * idx_customer_created_at  (created_at)
 * ─────────────────────────────────────────────────────────────────────────
 * WHAT  : B-Tree index on the customer registration timestamp.
 * WHY   : Time-range queries ("new registrations this month") and
 *         chronological reports would otherwise full-scan the table.
 * QUERIES OPTIMISED:
 *   SELECT * FROM customer WHERE created_at >= '2024-06-01';
 *   SELECT DATE(created_at), COUNT(*) FROM customer GROUP BY 1 ORDER BY 1;
 */
CREATE INDEX idx_customer_created_at
    ON customer (created_at);


-- ===========================================================================
-- TABLE: account
-- ===========================================================================

/*
 * idx_account_customer  (customer_id)
 *   — Already created inline in schema.sql —
 * WHY  : Every "get accounts for customer X" call uses this FK join.
 *        Without it, the foreign-key constraint scan would be O(N) on
 *        the account table.
 */
-- (already defined in schema.sql — documented here for completeness)

/*
 * idx_account_status_type  (status, account_type)
 * ─────────────────────────────────────────────────────────────────────────
 * WHAT  : Composite index for the two most-filtered ENUM columns.
 * WHY   : Portfolio reports ("how many ACTIVE SAVINGS accounts exist?")
 *         and product dashboards filter on both simultaneously.
 * QUERIES OPTIMISED:
 *   SELECT * FROM account WHERE status = 'ACTIVE' AND account_type = 'SAVINGS';
 *   SELECT account_type, SUM(balance) FROM account WHERE status = 'ACTIVE' GROUP BY 1;
 */
CREATE INDEX idx_account_status_type
    ON account (status, account_type);

/*
 * idx_account_balance  (balance)
 * ─────────────────────────────────────────────────────────────────────────
 * WHAT  : B-Tree index on the balance column.
 * WHY   : Risk and compliance queries often scan for accounts with
 *         balance below a floor (dormant detection) or above a ceiling
 *         (large-balance review). Without an index these are range scans
 *         over the full table.
 * QUERIES OPTIMISED:
 *   SELECT * FROM account WHERE balance < 1000.00 AND status = 'ACTIVE';
 *   SELECT * FROM account WHERE balance > 90000.00;
 */
CREATE INDEX idx_account_balance
    ON account (balance);


-- ===========================================================================
-- TABLE: transaction
-- ===========================================================================

/*
 * uq_transaction_id  (transaction_id)  — UNIQUE index, in schema.sql
 * ─────────────────────────────────────────────────────────────────────────
 * WHY  : IDEMPOTENCY GUARD. Before writing any new transaction the
 *        application executes:
 *            SELECT transaction_id FROM transaction
 *            WHERE  transaction_id = ?
 *        A UNIQUE index turns this into a type=const lookup (O(1) in the
 *        B-Tree). Without it every write would require a full scan to detect
 *        duplicates, which is catastrophically slow at scale.
 *        Additionally, the UNIQUE constraint is enforced at storage-engine
 *        level, so even if the application-layer check races under extreme
 *        concurrency, the duplicate INSERT is rejected with a 1062 error.
 */
-- (already defined in schema.sql — documented here for completeness)

/*
 * idx_txn_source_account  (source_account_id)  — in schema.sql
 * ─────────────────────────────────────────────────────────────────────────
 * WHY  : Debit-side lookups — "all transactions debited from ACC1001" —
 *        are the most common hot path (statement generation, balance
 *        reconciliation). Without this index, every debit-history query
 *        would scan the entire transaction table (type=ALL).
 */

/*
 * idx_txn_destination_account  (destination_account_id)  — in schema.sql
 * ─────────────────────────────────────────────────────────────────────────
 * WHY  : Credit-side lookups — "all inbound transfers to ACC1003" — are
 *        equally common (statement generation, incoming-funds alerts).
 *        Mirror of idx_txn_source_account for the other half of transfers.
 */

/*
 * idx_txn_type_status  (type, status)  — in schema.sql
 * ─────────────────────────────────────────────────────────────────────────
 * WHY  : The most common compound filter pattern in reporting queries and
 *        reconciliation jobs is `WHERE type = ? AND status = ?`.
 *        A composite index with type first (3-value ENUM, low cardinality)
 *        and status second (4-value ENUM) allows the optimizer to skip
 *        all rows that don't match both columns without reading the row.
 */

/*
 * idx_txn_created_at  (created_at)  — in schema.sql
 * ─────────────────────────────────────────────────────────────────────────
 * WHY  : Time-range scans ("transactions today", "last 7 days",
 *        "this month") are the backbone of daily reconciliation.
 *        Without a temporal index, every such query does a full scan.
 */

-- Additional composite index for time-range + status compound queries:
/*
 * idx_txn_status_created  (status, created_at)
 * ─────────────────────────────────────────────────────────────────────────
 * WHAT  : Composite index — equality on status, range on created_at.
 * WHY   : The batch-job that re-processes PENDING transactions executes:
 *             SELECT * FROM transaction
 *             WHERE  status = 'PENDING'
 *               AND  created_at < NOW() - INTERVAL 5 MINUTE
 *         Without this index the query must examine every row of every
 *         status to filter on created_at. With this index, MySQL first
 *         narrows to the PENDING partition of the index (equality), then
 *         applies the range predicate within that partition: O(k) where
 *         k = number of PENDING rows — typically tiny.
 * QUERIES OPTIMISED:
 *   SELECT * FROM transaction WHERE status = 'PENDING' AND created_at < ?;
 *   SELECT * FROM transaction WHERE status = 'FAILED'  AND created_at BETWEEN ? AND ?;
 */
CREATE INDEX idx_txn_status_created
    ON transaction (status, created_at);

/*
 * idx_txn_processed_at  (processed_at)
 * ─────────────────────────────────────────────────────────────────────────
 * WHAT  : B-Tree index on the settlement timestamp.
 * WHY   : SLA-breach reports ("transactions that took more than X seconds
 *         to process") compare processed_at − created_at and must range-
 *         scan processed_at. Also useful for end-of-day reconciliation
 *         that selects all transactions processed within a date window.
 * QUERIES OPTIMISED:
 *   SELECT * FROM transaction WHERE processed_at BETWEEN ? AND ?;
 *   SELECT * FROM transaction WHERE processed_at IS NULL; -- still pending
 */
CREATE INDEX idx_txn_processed_at
    ON transaction (processed_at);


-- ===========================================================================
-- TABLE: transaction_audit
-- ===========================================================================

/*
 * idx_audit_txn_id  (transaction_id)  — in schema.sql
 * ─────────────────────────────────────────────────────────────────────────
 * WHY  : The primary lookup pattern is "fetch all audit steps for txn X".
 *        A non-unique index on transaction_id converts this from a full
 *        table scan (type=ALL) to a ref scan (type=ref) that touches only
 *        the ~6 rows belonging to that transaction.
 */

/*
 * idx_audit_account  (account_id)  — in schema.sql
 * ─────────────────────────────────────────────────────────────────────────
 * WHY  : Account-centric audit queries ("show all operations performed on
 *        ACC1001 this week") are used by customer-service agents in dispute
 *        resolution. Without this index, those queries full-scan the audit
 *        table which grows unboundedly.
 */

/*
 * idx_audit_timestamp  (audit_timestamp)  — in schema.sql
 * ─────────────────────────────────────────────────────────────────────────
 * WHY  : Time-range audit retrieval and monitoring dashboards ("all audit
 *        events in the last hour") require range scans on audit_timestamp.
 */

-- Composite index to eliminate filesort from the most common audit query:
/*
 * idx_audit_txn_id_ts  (transaction_id, audit_timestamp)
 * ─────────────────────────────────────────────────────────────────────────
 * WHAT  : Covering composite index — equality on transaction_id, ordered
 *         by audit_timestamp.
 * WHY   : The standard audit retrieval query:
 *             SELECT * FROM transaction_audit
 *             WHERE  transaction_id = ?
 *             ORDER BY audit_timestamp ASC
 *         uses idx_audit_txn_id for the WHERE clause but then must do an
 *         additional filesort for ORDER BY (documented in explain_analysis.sql
 *         Analysis 4). Adding audit_timestamp as a trailing column eliminates
 *         the sort entirely — MySQL reads the matching rows in index order,
 *         which IS ascending audit_timestamp order already.
 * QUERIES OPTIMISED:
 *   SELECT * FROM transaction_audit WHERE transaction_id = ? ORDER BY audit_timestamp;
 *   SELECT * FROM transaction_audit WHERE transaction_id = ? AND result = 'FAIL';
 */
CREATE INDEX idx_audit_txn_id_ts
    ON transaction_audit (transaction_id, audit_timestamp);

/*
 * idx_audit_result_ts  (result, audit_timestamp)
 * ─────────────────────────────────────────────────────────────────────────
 * WHAT  : Composite index for failure-monitoring queries.
 * WHY   : The monitoring daemon polls for recent FAIL audit steps:
 *             SELECT * FROM transaction_audit
 *             WHERE  result = 'FAIL'
 *               AND  audit_timestamp >= NOW() - INTERVAL 10 MINUTE
 *         Without this index the daemon full-scans the audit table every
 *         10 seconds. With it, the query uses equality on `result` to
 *         narrow to the FAIL partition, then applies the timestamp range.
 */
CREATE INDEX idx_audit_result_ts
    ON transaction_audit (result, audit_timestamp);


-- ===========================================================================
-- TABLE: failed_transaction
-- ===========================================================================

/*
 * idx_failed_category  (error_category)  — in schema.sql
 * ─────────────────────────────────────────────────────────────────────────
 * WHY  : Report 2 (failed transactions grouped by category) is the primary
 *        driver here. GROUP BY error_category is served by this index via
 *        a "loose index scan" if the query also carries a range on failed_at.
 *        Without it the grouping query does a full table scan.
 */

/*
 * idx_failed_account  (account_id)  — in schema.sql
 * ─────────────────────────────────────────────────────────────────────────
 * WHY  : Customer-service lookup: "show all failures for account X".
 *        Analogous to idx_audit_account — prevents full scans on a table
 *        that can grow quickly when systemic failures occur.
 */

/*
 * idx_failed_at  (failed_at)  — in schema.sql
 * ─────────────────────────────────────────────────────────────────────────
 * WHY  : Time-range queries for incident analysis ("all failures in the
 *        last 2 hours") and SLA reporting.
 */

-- Composite index for the common admin dashboard pattern:
/*
 * idx_failed_cat_at  (error_category, failed_at)
 * ─────────────────────────────────────────────────────────────────────────
 * WHAT  : Composite index to serve "recent failures of category X".
 * WHY   : Ops dashboards frequently filter on both category and time window:
 *             SELECT * FROM failed_transaction
 *             WHERE  error_category = 'DEADLOCK_DETECTED'
 *               AND  failed_at >= NOW() - INTERVAL 1 HOUR
 *         Equality on error_category + range on failed_at = textbook case
 *         for a composite index. The single-column idx_failed_category
 *         would still require a row-by-row failed_at filter pass.
 */
CREATE INDEX idx_failed_cat_at
    ON failed_transaction (error_category, failed_at);


-- ===========================================================================
-- Index Maintenance Notes
-- ===========================================================================
/*
 * 1. ANALYZE TABLE
 *    Run after bulk data loads to refresh index cardinality statistics:
 *        ANALYZE TABLE customer, account, transaction,
 *                      transaction_audit, failed_transaction;
 *
 * 2. SHOW INDEX FROM <table>
 *    Use to verify cardinality and confirm the optimizer's choices match
 *    the documented plans above.
 *
 * 3. pt-duplicate-key-checker (Percona Toolkit)
 *    Periodically run to detect redundant or overlapping indexes as the
 *    schema evolves.
 *
 * 4. innodb_stats_persistent = ON (default in MySQL 8)
 *    Persistent statistics survive server restarts — cardinality estimates
 *    remain stable and query plans do not change unexpectedly after restart.
 *
 * 5. Index overhead on write-heavy tables
 *    Every INSERT/UPDATE/DELETE must maintain all secondary indexes.
 *    The transaction and transaction_audit tables are append-heavy (mostly
 *    INSERTs). InnoDB's change-buffer batches secondary-index writes
 *    asynchronously, keeping write latency low even with many indexes.
 *    However, if write throughput becomes a bottleneck, evaluate whether
 *    low-selectivity indexes (e.g., idx_txn_type_status) can be removed and
 *    their queries rewritten to use more selective indexes + post-filter.
 */

-- =============================================================================
-- END OF PERFORMANCE INDEXES
-- =============================================================================
