USE banking_db;

CREATE INDEX idx_failure_category_reason
ON failed_transactions (failure_category, failure_reason);

CREATE INDEX idx_transaction_status_date_type
ON transactions (status, created_at, transaction_type);

SHOW INDEX FROM failed_transactions;

SHOW INDEX FROM transactions;

SHOW INDEX FROM failed_transactions;