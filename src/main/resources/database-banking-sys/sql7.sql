USE banking_db;

EXPLAIN
SELECT
    failure_category,
    failure_reason,
    COUNT(*) AS total_failed_transactions
FROM failed_transactions
GROUP BY failure_category, failure_reason
ORDER BY total_failed_transactions DESC;