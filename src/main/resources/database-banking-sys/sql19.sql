USE banking_schema_test;

ALTER TABLE transactions
ADD CONSTRAINT chk_different_accounts CHECK (
    source_account_id IS NULL
    OR destination_account_id IS NULL
    OR source_account_id <> destination_account_id
);


SELECT
    tc.TABLE_NAME,
    cc.CONSTRAINT_NAME,
    cc.CHECK_CLAUSE
FROM information_schema.TABLE_CONSTRAINTS tc
JOIN information_schema.CHECK_CONSTRAINTS cc
    ON tc.CONSTRAINT_SCHEMA = cc.CONSTRAINT_SCHEMA
    AND tc.CONSTRAINT_NAME = cc.CONSTRAINT_NAME
WHERE tc.CONSTRAINT_SCHEMA = 'banking_schema_test'
AND tc.CONSTRAINT_TYPE = 'CHECK';