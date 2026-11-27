-- =============================================================================
-- SkyBank Banking Transaction Processing System
-- Reporting Queries
-- =============================================================================
-- All queries run against the `skybank` schema.
-- Replace placeholder values (marked with <<<) before execution.
-- =============================================================================

USE skybank;

-- ---------------------------------------------------------------------------
-- Report 1: Top 10 Accounts by Transaction Volume
-- ---------------------------------------------------------------------------
-- Purpose  : Identify the most active accounts for capacity planning,
--            fraud monitoring, and VIP customer identification.
-- Indexes  : idx_source_account, idx_destination_account on transaction;
--            PK on account; FK idx_account_customer on account.
-- ---------------------------------------------------------------------------
SELECT
    a.account_id,
    c.name                                                          AS customer_name,
    COUNT(t.id)                                                     AS total_transactions,
    SUM(CASE WHEN t.type = 'DEPOSIT'    THEN t.amount ELSE 0 END)  AS total_deposits,
    SUM(CASE WHEN t.type = 'WITHDRAWAL' THEN t.amount ELSE 0 END)  AS total_withdrawals,
    SUM(CASE WHEN t.type = 'TRANSFER'
             AND t.destination_account_id = a.account_id
             THEN t.amount ELSE 0 END)                             AS total_transfers_in,
    SUM(CASE WHEN t.type = 'TRANSFER'
             AND t.source_account_id = a.account_id
             THEN t.amount ELSE 0 END)                             AS total_transfers_out,
    a.balance                                                       AS current_balance,
    a.status                                                        AS account_status
FROM account a
JOIN customer c ON a.customer_id = c.customer_id
LEFT JOIN transaction t
       ON (   t.source_account_id      = a.account_id
           OR t.destination_account_id = a.account_id)
      AND t.status = 'SUCCESS'
GROUP BY a.account_id, c.name, a.balance, a.status
ORDER BY total_transactions DESC
LIMIT 10;


-- ---------------------------------------------------------------------------
-- Report 2: Failed Transactions Grouped by Error Category
-- ---------------------------------------------------------------------------
-- Purpose  : Operational dashboard for support and engineering teams to
--            triage recurring failure patterns.
-- Indexes  : idx_failed_category, idx_failed_at on failed_transaction.
-- ---------------------------------------------------------------------------
SELECT
    ft.error_category,
    COUNT(*)                     AS failure_count,
    SUM(ft.amount)               AS total_amount_attempted,
    MIN(ft.failed_at)            AS first_occurrence,
    MAX(ft.failed_at)            AS last_occurrence,
    -- spread in hours between first and last failure of this category
    TIMESTAMPDIFF(HOUR, MIN(ft.failed_at), MAX(ft.failed_at)) AS duration_hours,
    -- percentage of all recorded failures
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM failed_transaction), 2) AS pct_of_total
FROM failed_transaction ft
GROUP BY ft.error_category
ORDER BY failure_count DESC;


-- ---------------------------------------------------------------------------
-- Report 3: Daily Transaction Amount by Type
-- ---------------------------------------------------------------------------
-- Purpose  : Time-series revenue and volume report used by finance and
--            operations teams to track daily cash-flow trends.
-- Indexes  : idx_created_at, idx_type_status on transaction.
-- ---------------------------------------------------------------------------
SELECT
    DATE(t.created_at)   AS transaction_date,
    t.type,
    COUNT(*)             AS transaction_count,
    SUM(t.amount)        AS total_amount,
    AVG(t.amount)        AS avg_amount,
    MIN(t.amount)        AS min_amount,
    MAX(t.amount)        AS max_amount
FROM transaction t
WHERE t.status = 'SUCCESS'
GROUP BY DATE(t.created_at), t.type
ORDER BY transaction_date DESC, t.type;


-- ---------------------------------------------------------------------------
-- Report 4: Accounts with More Than N Transactions
-- ---------------------------------------------------------------------------
-- Purpose  : Identify power-users and accounts that may warrant review
--            (e.g., AML / KYC checks). Replace 10 with the desired threshold.
-- Indexes  : idx_source_account, idx_destination_account on transaction.
-- ---------------------------------------------------------------------------
SELECT
    a.account_id,
    c.name             AS customer_name,
    c.email,
    c.phone,
    COUNT(t.id)        AS transaction_count,
    a.balance,
    a.status,
    a.account_type
FROM account a
JOIN customer c ON a.customer_id = c.customer_id
LEFT JOIN transaction t
       ON (   t.source_account_id      = a.account_id
           OR t.destination_account_id = a.account_id)
GROUP BY a.account_id, c.name, c.email, c.phone, a.balance, a.status, a.account_type
HAVING COUNT(t.id) > 10   -- <<< replace 10 with desired threshold
ORDER BY transaction_count DESC;


-- ---------------------------------------------------------------------------
-- Report 5: Complete Transaction History for a Specific Customer
-- ---------------------------------------------------------------------------
-- Purpose  : Full audit history for a given customer — used by customer
--            service, compliance, and dispute resolution.
--            Replace 1 with the target customer_id.
-- Indexes  : UQ on transaction.transaction_id (JOIN key),
--            idx_audit_txn_id on transaction_audit.
-- ---------------------------------------------------------------------------
SELECT
    t.transaction_id,
    t.type,
    t.amount,
    t.status,
    t.reason,
    t.source_account_id,
    t.destination_account_id,
    t.created_at,
    t.processed_at,
    -- Audit columns (NULL if no audit row captured yet)
    ta.thread_name,
    ta.operation         AS last_operation,
    ta.result            AS operation_result,
    ta.duration_ms,
    ta.error_category
FROM transaction t
LEFT JOIN transaction_audit ta
       ON t.transaction_id = ta.transaction_id
WHERE t.source_account_id IN (
        SELECT account_id FROM account WHERE customer_id = 1  -- <<< replace 1 with target customer_id
      )
   OR t.destination_account_id IN (
        SELECT account_id FROM account WHERE customer_id = 1  -- <<< replace 1 with target customer_id
      )
ORDER BY t.created_at DESC, ta.audit_timestamp ASC;


-- ---------------------------------------------------------------------------
-- Report 6: Account Balance Summary by Account Type (Bonus Report)
-- ---------------------------------------------------------------------------
-- Purpose  : Portfolio overview — total and average balances per product tier.
-- ---------------------------------------------------------------------------
SELECT
    a.account_type,
    COUNT(*)           AS account_count,
    SUM(a.balance)     AS total_balance,
    AVG(a.balance)     AS avg_balance,
    MIN(a.balance)     AS min_balance,
    MAX(a.balance)     AS max_balance
FROM account a
WHERE a.status = 'ACTIVE'
GROUP BY a.account_type
ORDER BY total_balance DESC;


-- ---------------------------------------------------------------------------
-- Report 7: Transaction Success Rate by Type (Bonus Report)
-- ---------------------------------------------------------------------------
-- Purpose  : Quality-of-service metric — what fraction of each transaction
--            type succeeds vs. fails/is rejected?
-- ---------------------------------------------------------------------------
SELECT
    type,
    COUNT(*)                                                   AS total,
    SUM(status = 'SUCCESS')                                    AS success_count,
    SUM(status = 'FAILED')                                     AS failed_count,
    SUM(status = 'REJECTED')                                   AS rejected_count,
    SUM(status = 'PENDING')                                    AS pending_count,
    ROUND(SUM(status = 'SUCCESS') * 100.0 / COUNT(*), 2)      AS success_rate_pct
FROM transaction
GROUP BY type
ORDER BY type;

-- =============================================================================
-- END OF REPORTING QUERIES
-- =============================================================================
