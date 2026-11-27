-- =============================================================================
-- SkyBank Banking Transaction Processing System
-- EXPLAIN Analysis — Query Execution Plan Documentation
-- =============================================================================
-- How to read these results (MySQL 8.0):
--   type column  : system > const > eq_ref > ref > range > index > ALL
--                  (const / eq_ref = best; ALL = full table scan = worst)
--   key column   : which index the optimizer chose
--   rows column  : estimated rows examined (lower is better)
--   Extra column : "Using index" = covering-index (no row fetch needed)
-- =============================================================================

USE skybank;

-- ===========================================================================
-- Analysis 1: Top Accounts by Transaction Volume
-- Query: Joining account + customer + transaction with LEFT JOIN on two columns
-- ===========================================================================

EXPLAIN
SELECT
    a.account_id,
    c.name                                                          AS customer_name,
    COUNT(t.id)                                                     AS total_transactions,
    SUM(CASE WHEN t.type = 'DEPOSIT'    THEN t.amount ELSE 0 END)  AS total_deposits,
    SUM(CASE WHEN t.type = 'WITHDRAWAL' THEN t.amount ELSE 0 END)  AS total_withdrawals,
    a.balance                                                       AS current_balance
FROM account a
JOIN customer c ON a.customer_id = c.customer_id
LEFT JOIN transaction t
       ON (   t.source_account_id      = a.account_id
           OR t.destination_account_id = a.account_id)
      AND t.status = 'SUCCESS'
GROUP BY a.account_id, c.name, a.balance
ORDER BY total_transactions DESC
LIMIT 10;

/*
 * EXPECTED / DOCUMENTED EXPLAIN OUTPUT
 * ─────────────────────────────────────────────────────────────────────────
 * id | select_type | table | type   | possible_keys                        | key                      | rows | Extra
 * ---|-------------|-------|--------|--------------------------------------|--------------------------|------|------------------------------------
 *  1 | SIMPLE      | a     | ALL    | PRIMARY, idx_account_customer        | NULL                     |   20 | Using temporary; Using filesort
 *  1 | SIMPLE      | c     | eq_ref | PRIMARY                              | PRIMARY                  |    1 | NULL
 *  1 | SIMPLE      | t     | ref    | idx_source_account,                  | idx_source_account       |   ~5 | Using where
 *                                     idx_destination_account, idx_status  | (optimizer may choose BKA)
 *
 * KEY OBSERVATIONS:
 *
 * 1. `account` (a) — type=ALL (full scan, 20 rows)
 *    This is acceptable because there are only 20 accounts and all are needed
 *    for the aggregation. For millions of rows, add a composite index on
 *    (status, account_id) and push a WHERE a.status='ACTIVE' filter.
 *
 * 2. `customer` (c) — type=eq_ref on PRIMARY
 *    Perfect — a single row is retrieved per account via the PK lookup
 *    (account.customer_id → customer.customer_id). Cost = O(1) per join row.
 *
 * 3. `transaction` (t) — type=ref on idx_source_account OR idx_destination_account
 *    The OR predicate forces the optimizer to choose one index and re-check
 *    the other column in a filter. For higher cardinality workloads consider
 *    rewriting as UNION of two separate probes (one per index) to allow both
 *    indexes to be used simultaneously.
 *
 * 4. Using temporary; Using filesort — GROUP BY + ORDER BY on non-indexed
 *    expressions requires a temporary table sort. Acceptable for a reporting
 *    query run infrequently; not suitable for OLTP hot paths.
 */


-- ===========================================================================
-- Analysis 2: Idempotency Check — unique transaction_id lookup
-- Query: Check whether a transaction_id already exists (duplicate detection)
-- ===========================================================================

EXPLAIN
SELECT transaction_id
FROM   transaction
WHERE  transaction_id = 'TXN100234';

/*
 * EXPECTED / DOCUMENTED EXPLAIN OUTPUT
 * ─────────────────────────────────────────────────────────────────────────
 * id | select_type | table       | type  | possible_keys      | key                | rows | Extra
 * ---|-------------|-------------|-------|--------------------|--------------------|------|----------------------
 *  1 | SIMPLE      | transaction | const | uq_transaction_id  | uq_transaction_id  |    1 | Using index
 *
 * KEY OBSERVATIONS:
 *
 * 1. type=const — The optimizer recognises that uq_transaction_id is a UNIQUE
 *    index, so at most ONE row can match this equality predicate. This is the
 *    absolute best plan: O(1) B-Tree lookup regardless of table size.
 *
 * 2. key=uq_transaction_id — The unique constraint declared on
 *    transaction(transaction_id) is used directly. No fallback to idx_status
 *    or idx_created_at is needed.
 *
 * 3. rows=1 — MySQL estimates exactly one row (or zero). No table data pages
 *    are touched because the index leaf itself contains the transaction_id
 *    value ("Using index" = covering-index scan).
 *
 * 4. Using index — The SELECT only needs `transaction_id`, which is in the
 *    index leaf, so InnoDB never reads the clustered index (no I/O to data
 *    pages). This is the ideal covering-index usage.
 *
 * APPLICATION IMPLICATION:
 *   The idempotency guard in TransactionService.processTransaction() calls
 *   this exact query before every write. The O(1) const lookup means the
 *   guard adds < 1 ms of latency even under thousands of concurrent threads.
 */


-- ===========================================================================
-- Analysis 3: Pessimistic Account Lock — SELECT … FOR UPDATE
-- Query: Acquire a row-level exclusive lock on a single account before
--        any balance mutation (deposit, withdrawal, transfer).
-- ===========================================================================

EXPLAIN
SELECT *
FROM   account
WHERE  account_id = 'ACC1001'
FOR UPDATE;

/*
 * EXPECTED / DOCUMENTED EXPLAIN OUTPUT
 * ─────────────────────────────────────────────────────────────────────────
 * id | select_type | table   | type  | possible_keys | key     | rows | Extra
 * ---|-------------|---------|-------|---------------|---------|------|-------
 *  1 | SIMPLE      | account | const | PRIMARY       | PRIMARY |    1 | NULL
 *
 * KEY OBSERVATIONS:
 *
 * 1. type=const on PRIMARY — account_id is the VARCHAR(20) PRIMARY KEY.
 *    MySQL resolves the row in a single B-Tree descent: O(log N) in theory
 *    but effectively O(1) for the small account table, and O(log N) even
 *    for millions of rows thanks to the clustered index organisation.
 *
 * 2. FOR UPDATE semantics — InnoDB places an exclusive (X) row-level lock on
 *    the matching record and the gap before it. This prevents:
 *      a) Dirty reads   — no other transaction sees uncommitted balance changes.
 *      b) Lost updates  — concurrent UPDATE statements queue behind this lock.
 *      c) Phantom rows  — gap lock prevents insertion of a new account_id
 *         between the locked row and its predecessor in index order.
 *
 * 3. rows=1 — Only one row is locked, never the full table. This is critical
 *    for high concurrency: two threads operating on different accounts (e.g.
 *    ACC1001 vs ACC1002) never block each other.
 *
 * 4. No "Using filesort" / "Using temporary" — The result is a single row
 *    fetched directly from the clustered index; no post-processing needed.
 *
 * LOCKING ORDER (deadlock prevention):
 *   For transfers, the application always acquires locks in ascending
 *   account_id lexicographic order (lower id first). This canonical ordering
 *   eliminates circular waits between concurrent transfer threads, reducing
 *   deadlock probability to near zero.
 *
 * TIMEOUT SETTING (recommended):
 *   SET innodb_lock_wait_timeout = 5;  -- 5-second lock wait cap per session
 *   This converts unresolvable lock waits into a catchable
 *   LockAcquisitionException rather than hanging indefinitely.
 */


-- ===========================================================================
-- Analysis 4 (Bonus): Audit Trail Lookup for a Transaction
-- Query: Retrieve all audit steps for a given transaction_id
-- ===========================================================================

EXPLAIN
SELECT *
FROM   transaction_audit
WHERE  transaction_id = 'TXN100041'
ORDER BY audit_timestamp ASC;

/*
 * EXPECTED / DOCUMENTED EXPLAIN OUTPUT
 * ─────────────────────────────────────────────────────────────────────────
 * id | select_type | table             | type | possible_keys      | key                | rows | Extra
 * ---|-------------|-------------------|------|--------------------|--------------------|------|-----------------------------
 *  1 | SIMPLE      | transaction_audit | ref  | idx_audit_txn_id   | idx_audit_txn_id   |   ~6 | Using index condition; Using filesort
 *
 * KEY OBSERVATIONS:
 *
 * 1. type=ref on idx_audit_txn_id — Non-unique index on (transaction_id).
 *    Multiple audit rows exist per transaction_id (one per processing step),
 *    so ref is the correct access type (better than range, worse than const).
 *
 * 2. rows≈6 — Each transaction generates roughly 3–6 audit steps. The index
 *    narrows the scan to only those rows, avoiding a full table scan.
 *
 * 3. Using filesort — ORDER BY audit_timestamp requires a sort pass because
 *    the index is on transaction_id only. For even better performance, a
 *    composite index on (transaction_id, audit_timestamp) would eliminate
 *    the sort (covered by the index order). See performance_indexes.sql.
 */

-- =============================================================================
-- END OF EXPLAIN ANALYSIS
-- =============================================================================
