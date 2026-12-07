EXPLAIN
SELECT
    t.transaction_id,
    t.transaction_type,
    t.amount,
    t.status,
    t.created_at
FROM transactions t
JOIN accounts a
    ON a.account_id = t.source_account_id
WHERE a.customer_id = 1

UNION ALL

SELECT
    t.transaction_id,
    t.transaction_type,
    t.amount,
    t.status,
    t.created_at
FROM transactions t
JOIN accounts a
    ON a.account_id = t.destination_account_id
WHERE a.customer_id = 1;