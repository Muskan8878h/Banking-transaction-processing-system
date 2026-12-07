USE banking_db;

SELECT
    user_id,
    username,
    role,
    customer_id,
    is_active
FROM users
WHERE username = 'admin';

DELETE FROM users
WHERE username = 'admin'
AND role = 'ADMIN'
AND customer_id IS NULL;