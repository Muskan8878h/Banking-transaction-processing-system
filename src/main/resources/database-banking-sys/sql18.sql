USE banking_db;

SELECT COUNT(*) AS negative_balances
FROM accounts
WHERE balance < 0;


USE banking_db;

ALTER TABLE accounts
ADD CONSTRAINT chk_account_balance
CHECK (balance >= 0);

ALTER TABLE transactions
ADD CONSTRAINT chk_transaction_amount
CHECK (amount > 0);

SELECT
    tc.TABLE_NAME,
    cc.CONSTRAINT_NAME,
    cc.CHECK_CLAUSE
FROM information_schema.TABLE_CONSTRAINTS tc
JOIN information_schema.CHECK_CONSTRAINTS cc
    ON tc.CONSTRAINT_SCHEMA = cc.CONSTRAINT_SCHEMA
    AND tc.CONSTRAINT_NAME = cc.CONSTRAINT_NAME
WHERE tc.CONSTRAINT_SCHEMA = 'banking_db'
AND tc.CONSTRAINT_TYPE = 'CHECK';