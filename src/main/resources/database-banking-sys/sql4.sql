USE banking_db;

SET @minimum_transactions = 5;

SELECT
    a.account_id,
    a.account_number,
    a.account_type,
    COUNT(t.transaction_id) AS transaction_count
FROM accounts a
JOIN (
    SELECT transaction_id, source_account_id AS account_id
    FROM transactions
    WHERE source_account_id IS NOT NULL

    UNION ALL

    SELECT transaction_id, destination_account_id AS account_id
    FROM transactions
    WHERE destination_account_id IS NOT NULL
) t ON a.account_id = t.account_id
GROUP BY a.account_id, a.account_number, a.account_type
HAVING COUNT(t.transaction_id) > @minimum_transactions
ORDER BY transaction_count DESC;