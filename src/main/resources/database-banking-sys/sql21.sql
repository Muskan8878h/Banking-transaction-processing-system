USE banking_db;

SELECT user_id, username, role, is_active, created_at
FROM users;

SELECT user_id, username, role, customer_id, is_active
FROM users
WHERE username = 'testcustomer';