EXPLAIN
SELECT
    c.customer_id,
    c.full_name,
    t.transaction_id,
    t.transaction_type,
    t.amount,
    t.status,
    t.created_at
FROM customers c
JOIN accounts a
    ON a.customer_id = c.customer_id
JOIN transactions t
    ON (
        a.account_id = t.source_account_id
        OR a.account_id = t.destination_account_id
    )
WHERE c.customer_id = 1
ORDER BY t.created_at DESC;