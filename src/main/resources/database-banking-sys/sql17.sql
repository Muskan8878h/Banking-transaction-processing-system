USE banking_db;

-- Check for negative account balances
SELECT COUNT(*) AS negative_balances
FROM accounts
WHERE balance < 0;

-- Check for invalid transaction amounts
SELECT COUNT(*) AS invalid_amounts
FROM transactions
WHERE amount <= 0;