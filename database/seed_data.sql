-- =============================================================================
-- SkyBank Banking Transaction Processing System
-- Seed Data — Development / Demo Dataset
-- =============================================================================
-- Hashes used:
--   "admin123"    → $2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HEyfFUv/3EX1uDs2lhqS
--   "password123" → $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa
-- =============================================================================

USE skybank;

-- Disable FK checks during bulk inserts for speed
SET FOREIGN_KEY_CHECKS = 0;
SET SQL_SAFE_UPDATES    = 0;

-- ============================================================
-- SECTION 1 : CUSTOMERS  (1 admin + 15 customers)
-- ============================================================
INSERT INTO customer
    (customer_id, name, email, phone, username, password, role, created_at, is_active)
VALUES
-- Admin -------------------------------------------------------
(1,  'Suresh Admin',       'admin@skybank.in',          '+919000000001', 'admin',
     '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HEyfFUv/3EX1uDs2lhqS', 'ADMIN',
     '2024-01-01 00:00:00', 1),

-- Customers ---------------------------------------------------
(2,  'Aarav Sharma',       'aarav.sharma@email.com',    '+919812345601', 'customer1',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-01-15 10:00:00', 1),
(3,  'Priya Patel',        'priya.patel@email.com',     '+919812345602', 'customer2',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-01-20 11:30:00', 1),
(4,  'Rahul Gupta',        'rahul.gupta@email.com',     '+919812345603', 'customer3',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-02-01 09:00:00', 1),
(5,  'Sneha Iyer',         'sneha.iyer@email.com',      '+919812345604', 'customer4',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-02-10 14:00:00', 1),
(6,  'Vikram Nair',        'vikram.nair@email.com',     '+919812345605', 'customer5',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-02-15 16:30:00', 1),
(7,  'Ananya Singh',       'ananya.singh@email.com',    '+919812345606', 'customer6',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-03-01 08:00:00', 1),
(8,  'Karthik Reddy',      'karthik.reddy@email.com',   '+919812345607', 'customer7',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-03-10 12:00:00', 1),
(9,  'Meera Krishnan',     'meera.krishnan@email.com',  '+919812345608', 'customer8',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-03-20 15:00:00', 1),
(10, 'Rohit Verma',        'rohit.verma@email.com',     '+919812345609', 'customer9',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-04-01 10:30:00', 1),
(11, 'Divya Pillai',       'divya.pillai@email.com',    '+919812345610', 'customer10',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-04-05 09:45:00', 1),
(12, 'Arjun Mehta',        'arjun.mehta@email.com',     '+919812345611', 'customer11',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-04-15 13:00:00', 1),
(13, 'Pooja Desai',        'pooja.desai@email.com',     '+919812345612', 'customer12',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-05-01 11:00:00', 1),
(14, 'Sanjay Kulkarni',    'sanjay.kulkarni@email.com', '+919812345613', 'customer13',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-05-10 14:30:00', 1),
(15, 'Lakshmi Subramaniam','lakshmi.sub@email.com',     '+919812345614', 'customer14',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-05-20 08:30:00', 1),
(16, 'Nikhil Joshi',       'nikhil.joshi@email.com',    '+919812345615', 'customer15',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnYAfBMUMa', 'CUSTOMER',
     '2024-06-01 10:00:00', 1);


-- ============================================================
-- SECTION 2 : ACCOUNTS  (20 accounts)
-- Balances are realistic INR amounts: ₹1,000 – ₹1,00,000
-- ============================================================
INSERT INTO account
    (account_id, customer_id, account_type, balance, status, version, created_at)
VALUES
('ACC1001',  2,  'SAVINGS',  45000.00,  'ACTIVE',   5,  '2024-01-15 10:30:00'),
('ACC1002',  2,  'CURRENT',  82000.00,  'ACTIVE',   3,  '2024-01-15 10:35:00'),
('ACC1003',  3,  'SAVINGS',  23500.00,  'ACTIVE',   8,  '2024-01-20 12:00:00'),
('ACC1004',  4,  'SAVINGS',  67800.00,  'ACTIVE',   12, '2024-02-01 09:30:00'),
('ACC1005',  4,  'FIXED',    100000.00, 'ACTIVE',   1,  '2024-02-01 09:35:00'),
('ACC1006',  5,  'SAVINGS',  12300.00,  'ACTIVE',   15, '2024-02-10 14:30:00'),
('ACC1007',  6,  'CURRENT',  58900.00,  'ACTIVE',   7,  '2024-02-15 17:00:00'),
('ACC1008',  7,  'SAVINGS',  34200.00,  'ACTIVE',   20, '2024-03-01 08:30:00'),
('ACC1009',  7,  'SAVINGS',  5000.00,   'INACTIVE', 2,  '2024-03-01 08:35:00'),
('ACC1010',  8,  'SAVINGS',  91500.00,  'ACTIVE',   18, '2024-03-10 12:30:00'),
('ACC1011',  9,  'CURRENT',  27600.00,  'ACTIVE',   9,  '2024-03-20 15:30:00'),
('ACC1012', 10,  'SAVINGS',  43100.00,  'ACTIVE',   11, '2024-04-01 11:00:00'),
('ACC1013', 11,  'FIXED',    75000.00,  'ACTIVE',   1,  '2024-04-05 10:00:00'),
('ACC1014', 11,  'SAVINGS',  18900.00,  'ACTIVE',   6,  '2024-04-05 10:05:00'),
('ACC1015', 12,  'SAVINGS',  3200.00,   'ACTIVE',   4,  '2024-04-15 13:30:00'),
('ACC1016', 13,  'CURRENT',  60500.00,  'ACTIVE',   13, '2024-05-01 11:30:00'),
('ACC1017', 14,  'SAVINGS',  31700.00,  'FROZEN',   3,  '2024-05-10 15:00:00'),
('ACC1018', 14,  'SAVINGS',  1000.00,   'ACTIVE',   2,  '2024-05-10 15:05:00'),
('ACC1019', 15,  'SAVINGS',  55400.00,  'ACTIVE',   16, '2024-05-20 09:00:00'),
('ACC1020', 16,  'CURRENT',  88200.00,  'ACTIVE',   10, '2024-06-01 10:30:00');


-- ============================================================
-- SECTION 3 : TRANSACTIONS  (100 records, mixed types/statuses)
-- ============================================================
INSERT INTO transaction
    (transaction_id, source_account_id, destination_account_id, amount, type, status, reason, created_at, processed_at)
VALUES
-- DEPOSITS (20 records)
('TXN100001', NULL,     'ACC1001',  5000.00,  'DEPOSIT', 'SUCCESS', 'Salary credit',               '2024-07-01 09:00:00', '2024-07-01 09:00:05'),
('TXN100002', NULL,     'ACC1003',  2000.00,  'DEPOSIT', 'SUCCESS', 'UPI transfer received',       '2024-07-01 10:00:00', '2024-07-01 10:00:03'),
('TXN100003', NULL,     'ACC1004', 10000.00,  'DEPOSIT', 'SUCCESS', 'Monthly salary',              '2024-07-01 11:00:00', '2024-07-01 11:00:04'),
('TXN100004', NULL,     'ACC1006',  1500.00,  'DEPOSIT', 'SUCCESS', 'Cash deposit',                '2024-07-02 09:30:00', '2024-07-02 09:30:06'),
('TXN100005', NULL,     'ACC1008',  8000.00,  'DEPOSIT', 'SUCCESS', 'Freelance payment',           '2024-07-02 10:30:00', '2024-07-02 10:30:04'),
('TXN100006', NULL,     'ACC1010', 15000.00,  'DEPOSIT', 'SUCCESS', 'Business income',             '2024-07-02 11:30:00', '2024-07-02 11:30:05'),
('TXN100007', NULL,     'ACC1012',  3000.00,  'DEPOSIT', 'SUCCESS', 'Rental income',               '2024-07-03 09:00:00', '2024-07-03 09:00:03'),
('TXN100008', NULL,     'ACC1014',  2500.00,  'DEPOSIT', 'SUCCESS', 'Dividend credit',             '2024-07-03 10:00:00', '2024-07-03 10:00:04'),
('TXN100009', NULL,     'ACC1016',  5500.00,  'DEPOSIT', 'SUCCESS', 'Invoice payment received',    '2024-07-03 11:00:00', '2024-07-03 11:00:06'),
('TXN100010', NULL,     'ACC1019',  7000.00,  'DEPOSIT', 'SUCCESS', 'Pension credit',              '2024-07-03 12:00:00', '2024-07-03 12:00:05'),
('TXN100011', NULL,     'ACC1020', 20000.00,  'DEPOSIT', 'SUCCESS', 'Monthly salary',              '2024-07-04 09:00:00', '2024-07-04 09:00:04'),
('TXN100012', NULL,     'ACC1002',  4000.00,  'DEPOSIT', 'SUCCESS', 'Capital infusion',            '2024-07-04 10:00:00', '2024-07-04 10:00:03'),
('TXN100013', NULL,     'ACC1007', 12000.00,  'DEPOSIT', 'SUCCESS', 'Sales proceeds',              '2024-07-04 11:00:00', '2024-07-04 11:00:05'),
('TXN100014', NULL,     'ACC1011',  6000.00,  'DEPOSIT', 'SUCCESS', 'Bonus received',              '2024-07-05 09:00:00', '2024-07-05 09:00:04'),
('TXN100015', NULL,     'ACC1015',  1000.00,  'DEPOSIT', 'SUCCESS', 'Pocket money',                '2024-07-05 10:00:00', '2024-07-05 10:00:03'),
('TXN100016', NULL,     'ACC1018',  500.00,   'DEPOSIT', 'FAILED',  'Deposit service timeout',     '2024-07-05 11:00:00', NULL),
('TXN100017', NULL,     'ACC1009',  200.00,   'DEPOSIT', 'REJECTED','Account is INACTIVE',         '2024-07-05 12:00:00', '2024-07-05 12:00:02'),
('TXN100018', NULL,     'ACC1017',  3000.00,  'DEPOSIT', 'REJECTED','Account is FROZEN',           '2024-07-06 09:00:00', '2024-07-06 09:00:03'),
('TXN100019', NULL,     'ACC1001',  2200.00,  'DEPOSIT', 'SUCCESS', 'Interest credit',             '2024-07-06 10:00:00', '2024-07-06 10:00:04'),
('TXN100020', NULL,     'ACC1003',  4800.00,  'DEPOSIT', 'SUCCESS', 'Refund from merchant',        '2024-07-06 11:00:00', '2024-07-06 11:00:05'),

-- WITHDRAWALS (20 records)
('TXN100021', 'ACC1001', NULL,  2000.00,  'WITHDRAWAL', 'SUCCESS', 'ATM withdrawal',               '2024-07-07 09:00:00', '2024-07-07 09:00:04'),
('TXN100022', 'ACC1004', NULL,  5000.00,  'WITHDRAWAL', 'SUCCESS', 'Bill payment',                 '2024-07-07 10:00:00', '2024-07-07 10:00:05'),
('TXN100023', 'ACC1006', NULL,  1500.00,  'WITHDRAWAL', 'SUCCESS', 'Grocery shopping',             '2024-07-07 11:00:00', '2024-07-07 11:00:03'),
('TXN100024', 'ACC1008', NULL,  3000.00,  'WITHDRAWAL', 'SUCCESS', 'Online shopping',              '2024-07-07 12:00:00', '2024-07-07 12:00:04'),
('TXN100025', 'ACC1010', NULL,  7500.00,  'WITHDRAWAL', 'SUCCESS', 'Rent payment',                 '2024-07-08 09:00:00', '2024-07-08 09:00:05'),
('TXN100026', 'ACC1012', NULL,  2500.00,  'WITHDRAWAL', 'SUCCESS', 'Insurance premium',            '2024-07-08 10:00:00', '2024-07-08 10:00:04'),
('TXN100027', 'ACC1016', NULL,  10000.00, 'WITHDRAWAL', 'SUCCESS', 'Advance tax payment',          '2024-07-08 11:00:00', '2024-07-08 11:00:06'),
('TXN100028', 'ACC1019', NULL,  4000.00,  'WITHDRAWAL', 'SUCCESS', 'Medical expenses',             '2024-07-08 12:00:00', '2024-07-08 12:00:05'),
('TXN100029', 'ACC1020', NULL,  6000.00,  'WITHDRAWAL', 'SUCCESS', 'Education fee',                '2024-07-09 09:00:00', '2024-07-09 09:00:04'),
('TXN100030', 'ACC1002', NULL,  8000.00,  'WITHDRAWAL', 'SUCCESS', 'Staff salary payout',          '2024-07-09 10:00:00', '2024-07-09 10:00:05'),
('TXN100031', 'ACC1007', NULL,  3500.00,  'WITHDRAWAL', 'SUCCESS', 'Subscription renewal',         '2024-07-09 11:00:00', '2024-07-09 11:00:03'),
('TXN100032', 'ACC1011', NULL,  1800.00,  'WITHDRAWAL', 'SUCCESS', 'Transport recharge',           '2024-07-09 12:00:00', '2024-07-09 12:00:04'),
('TXN100033', 'ACC1014', NULL,  900.00,   'WITHDRAWAL', 'SUCCESS', 'Mobile recharge',              '2024-07-10 09:00:00', '2024-07-10 09:00:03'),
('TXN100034', 'ACC1015', NULL,  5000.00,  'WITHDRAWAL', 'REJECTED','Insufficient funds',           '2024-07-10 10:00:00', '2024-07-10 10:00:02'),
('TXN100035', 'ACC1018', NULL,  200000.00,'WITHDRAWAL', 'REJECTED','Exceeds daily withdrawal limit','2024-07-10 11:00:00', '2024-07-10 11:00:02'),
('TXN100036', 'ACC1017', NULL,  1000.00,  'WITHDRAWAL', 'REJECTED','Account is FROZEN',            '2024-07-10 12:00:00', '2024-07-10 12:00:02'),
('TXN100037', 'ACC1009', NULL,  500.00,   'WITHDRAWAL', 'REJECTED','Account is INACTIVE',          '2024-07-11 09:00:00', '2024-07-11 09:00:02'),
('TXN100038', 'ACC1001', NULL,  1200.00,  'WITHDRAWAL', 'SUCCESS', 'Electricity bill',             '2024-07-11 10:00:00', '2024-07-11 10:00:04'),
('TXN100039', 'ACC1004', NULL,  2800.00,  'WITHDRAWAL', 'FAILED',  'Network timeout during debit', '2024-07-11 11:00:00', NULL),
('TXN100040', 'ACC1010', NULL,  3200.00,  'WITHDRAWAL', 'SUCCESS', 'Fuel expenses',                '2024-07-11 12:00:00', '2024-07-11 12:00:05'),

-- TRANSFERS (60 records, various statuses)
('TXN100041', 'ACC1001', 'ACC1003',  5000.00,  'TRANSFER', 'SUCCESS', 'Gift to friend',               '2024-07-12 09:00:00', '2024-07-12 09:00:06'),
('TXN100042', 'ACC1004', 'ACC1006',  3000.00,  'TRANSFER', 'SUCCESS', 'Family support',               '2024-07-12 10:00:00', '2024-07-12 10:00:05'),
('TXN100043', 'ACC1008', 'ACC1010',  7000.00,  'TRANSFER', 'SUCCESS', 'Business payment',             '2024-07-12 11:00:00', '2024-07-12 11:00:07'),
('TXN100044', 'ACC1012', 'ACC1016',  4500.00,  'TRANSFER', 'SUCCESS', 'Rent split',                   '2024-07-12 12:00:00', '2024-07-12 12:00:06'),
('TXN100045', 'ACC1019', 'ACC1020',  2000.00,  'TRANSFER', 'SUCCESS', 'Monthly dues',                 '2024-07-13 09:00:00', '2024-07-13 09:00:05'),
('TXN100046', 'ACC1002', 'ACC1007',  9000.00,  'TRANSFER', 'SUCCESS', 'Vendor payment',               '2024-07-13 10:00:00', '2024-07-13 10:00:07'),
('TXN100047', 'ACC1011', 'ACC1014',  1500.00,  'TRANSFER', 'SUCCESS', 'Pocket money to child',        '2024-07-13 11:00:00', '2024-07-13 11:00:04'),
('TXN100048', 'ACC1003', 'ACC1001',  2500.00,  'TRANSFER', 'SUCCESS', 'Return of borrowed amount',    '2024-07-13 12:00:00', '2024-07-13 12:00:05'),
('TXN100049', 'ACC1006', 'ACC1008',  4000.00,  'TRANSFER', 'SUCCESS', 'Investment contribution',      '2024-07-14 09:00:00', '2024-07-14 09:00:06'),
('TXN100050', 'ACC1010', 'ACC1012',  6000.00,  'TRANSFER', 'SUCCESS', 'Project payment',              '2024-07-14 10:00:00', '2024-07-14 10:00:06'),
('TXN100051', 'ACC1016', 'ACC1019',  3500.00,  'TRANSFER', 'SUCCESS', 'Loan repayment',               '2024-07-14 11:00:00', '2024-07-14 11:00:05'),
('TXN100052', 'ACC1020', 'ACC1002',  8000.00,  'TRANSFER', 'SUCCESS', 'Supplier invoice',             '2024-07-14 12:00:00', '2024-07-14 12:00:07'),
('TXN100053', 'ACC1007', 'ACC1011',  5500.00,  'TRANSFER', 'SUCCESS', 'Expense reimbursement',        '2024-07-15 09:00:00', '2024-07-15 09:00:06'),
('TXN100054', 'ACC1014', 'ACC1015',  1000.00,  'TRANSFER', 'SUCCESS', 'Pocket money',                 '2024-07-15 10:00:00', '2024-07-15 10:00:04'),
('TXN100055', 'ACC1001', 'ACC1004', 10000.00,  'TRANSFER', 'SUCCESS', 'Investment joint fund',        '2024-07-15 11:00:00', '2024-07-15 11:00:07'),
('TXN100056', 'ACC1004', 'ACC1008',  7500.00,  'TRANSFER', 'SUCCESS', 'Capital allocation',           '2024-07-15 12:00:00', '2024-07-15 12:00:06'),
('TXN100057', 'ACC1003', 'ACC1006',  2000.00,  'TRANSFER', 'SUCCESS', 'Bill split',                   '2024-07-16 09:00:00', '2024-07-16 09:00:05'),
('TXN100058', 'ACC1010', 'ACC1016', 12000.00,  'TRANSFER', 'SUCCESS', 'Revenue share',                '2024-07-16 10:00:00', '2024-07-16 10:00:07'),
('TXN100059', 'ACC1019', 'ACC1002',  4800.00,  'TRANSFER', 'SUCCESS', 'Commission payment',           '2024-07-16 11:00:00', '2024-07-16 11:00:06'),
('TXN100060', 'ACC1012', 'ACC1020',  3300.00,  'TRANSFER', 'SUCCESS', 'Subscription fee',             '2024-07-16 12:00:00', '2024-07-16 12:00:05'),
('TXN100061', 'ACC1015', 'ACC1001', 50000.00,  'TRANSFER', 'REJECTED','Insufficient funds',           '2024-07-17 09:00:00', '2024-07-17 09:00:02'),
('TXN100062', 'ACC1017', 'ACC1003',  2000.00,  'TRANSFER', 'REJECTED','Account is FROZEN',            '2024-07-17 10:00:00', '2024-07-17 10:00:02'),
('TXN100063', 'ACC1009', 'ACC1006',  1000.00,  'TRANSFER', 'REJECTED','Source account INACTIVE',      '2024-07-17 11:00:00', '2024-07-17 11:00:02'),
('TXN100064', 'ACC1001', 'ACC1001',  500.00,   'TRANSFER', 'REJECTED','Self-transfer not allowed',    '2024-07-17 12:00:00', '2024-07-17 12:00:01'),
('TXN100065', 'ACC1004', 'ACC1010',  6000.00,  'TRANSFER', 'FAILED',  'Deadlock detected, rolled back','2024-07-18 09:00:00', NULL),
('TXN100066', 'ACC1007', 'ACC1012',  4200.00,  'TRANSFER', 'SUCCESS', 'Monthly club dues',            '2024-07-18 10:00:00', '2024-07-18 10:00:06'),
('TXN100067', 'ACC1011', 'ACC1019',  3700.00,  'TRANSFER', 'SUCCESS', 'Joint EMI contribution',       '2024-07-18 11:00:00', '2024-07-18 11:00:05'),
('TXN100068', 'ACC1016', 'ACC1020',  5100.00,  'TRANSFER', 'SUCCESS', 'Outstanding dues clearance',   '2024-07-18 12:00:00', '2024-07-18 12:00:07'),
('TXN100069', 'ACC1002', 'ACC1014',  2800.00,  'TRANSFER', 'SUCCESS', 'Education support',            '2024-07-19 09:00:00', '2024-07-19 09:00:05'),
('TXN100070', 'ACC1020', 'ACC1007',  7800.00,  'TRANSFER', 'SUCCESS', 'Agency payment',               '2024-07-19 10:00:00', '2024-07-19 10:00:07'),
('TXN100071', 'ACC1001', 'ACC1011',  3200.00,  'TRANSFER', 'SUCCESS', 'Charity contribution',         '2024-07-19 11:00:00', '2024-07-19 11:00:06'),
('TXN100072', 'ACC1008', 'ACC1015',  1800.00,  'TRANSFER', 'SUCCESS', 'Loan to friend',               '2024-07-19 12:00:00', '2024-07-19 12:00:05'),
('TXN100073', 'ACC1004', 'ACC1016',  9200.00,  'TRANSFER', 'SUCCESS', 'Project advance',              '2024-07-20 09:00:00', '2024-07-20 09:00:07'),
('TXN100074', 'ACC1012', 'ACC1003',  2600.00,  'TRANSFER', 'SUCCESS', 'Bill settlement',              '2024-07-20 10:00:00', '2024-07-20 10:00:06'),
('TXN100075', 'ACC1019', 'ACC1011',  5600.00,  'TRANSFER', 'SUCCESS', 'Invoice settlement',           '2024-07-20 11:00:00', '2024-07-20 11:00:06'),
('TXN100076', 'ACC1010', 'ACC1001',  4100.00,  'TRANSFER', 'SUCCESS', 'Profit distribution',          '2024-07-20 12:00:00', '2024-07-20 12:00:05'),
('TXN100077', 'ACC1002', 'ACC1019',  6500.00,  'TRANSFER', 'SUCCESS', 'Advance payment',              '2024-07-21 09:00:00', '2024-07-21 09:00:07'),
('TXN100078', 'ACC1016', 'ACC1008',  3900.00,  'TRANSFER', 'SUCCESS', 'Equipment deposit',            '2024-07-21 10:00:00', '2024-07-21 10:00:06'),
('TXN100079', 'ACC1020', 'ACC1004', 11000.00,  'TRANSFER', 'SUCCESS', 'Quarterly settlement',         '2024-07-21 11:00:00', '2024-07-21 11:00:08'),
('TXN100080', 'ACC1007', 'ACC1001',  2300.00,  'TRANSFER', 'SUCCESS', 'Expense claim',                '2024-07-21 12:00:00', '2024-07-21 12:00:05'),
('TXN100081', 'ACC1011', 'ACC1002',  7200.00,  'TRANSFER', 'SUCCESS', 'Sales collection',             '2024-07-22 09:00:00', '2024-07-22 09:00:07'),
('TXN100082', 'ACC1014', 'ACC1012',  1600.00,  'TRANSFER', 'SUCCESS', 'Shared utilities',             '2024-07-22 10:00:00', '2024-07-22 10:00:04'),
('TXN100083', 'ACC1003', 'ACC1016',  5300.00,  'TRANSFER', 'SUCCESS', 'Monthly investment',           '2024-07-22 11:00:00', '2024-07-22 11:00:06'),
('TXN100084', 'ACC1006', 'ACC1020',  8500.00,  'TRANSFER', 'SUCCESS', 'Annual contribution',          '2024-07-22 12:00:00', '2024-07-22 12:00:07'),
('TXN100085', 'ACC1001', 'ACC1007',  4700.00,  'TRANSFER', 'SUCCESS', 'Consultation fees',            '2024-07-23 09:00:00', '2024-07-23 09:00:06'),
('TXN100086', 'ACC1004', 'ACC1019',  2900.00,  'TRANSFER', 'SUCCESS', 'Part payment',                 '2024-07-23 10:00:00', '2024-07-23 10:00:05'),
('TXN100087', 'ACC1010', 'ACC1014',  3800.00,  'TRANSFER', 'SUCCESS', 'Refund',                       '2024-07-23 11:00:00', '2024-07-23 11:00:06'),
('TXN100088', 'ACC1012', 'ACC1011',  6700.00,  'TRANSFER', 'SUCCESS', 'Revenue transfer',             '2024-07-23 12:00:00', '2024-07-23 12:00:07'),
('TXN100089', 'ACC1019', 'ACC1007',  5200.00,  'TRANSFER', 'SUCCESS', 'Agency retainer',              '2024-07-24 09:00:00', '2024-07-24 09:00:06'),
('TXN100090', 'ACC1020', 'ACC1016',  4300.00,  'TRANSFER', 'SUCCESS', 'Cross-account sweep',          '2024-07-24 10:00:00', '2024-07-24 10:00:05'),
('TXN100091', 'ACC1002', 'ACC1003',  3600.00,  'TRANSFER', 'SUCCESS', 'SIP top-up',                   '2024-07-24 11:00:00', '2024-07-24 11:00:05'),
('TXN100092', 'ACC1007', 'ACC1008',  7100.00,  'TRANSFER', 'SUCCESS', 'Joint savings',                '2024-07-24 12:00:00', '2024-07-24 12:00:07'),
('TXN100093', 'ACC1016', 'ACC1012',  2100.00,  'TRANSFER', 'SUCCESS', 'Stationery expense',           '2024-07-25 09:00:00', '2024-07-25 09:00:04'),
('TXN100094', 'ACC1011', 'ACC1020',  5800.00,  'TRANSFER', 'FAILED',  'Concurrent lock timeout',      '2024-07-25 10:00:00', NULL),
('TXN100095', 'ACC1001', 'ACC1012',  3400.00,  'TRANSFER', 'SUCCESS', 'Repayment',                    '2024-07-25 11:00:00', '2024-07-25 11:00:05'),
('TXN100096', 'ACC1004', 'ACC1002',  6300.00,  'TRANSFER', 'SUCCESS', 'Dividend payout',              '2024-07-25 12:00:00', '2024-07-25 12:00:07'),
('TXN100097', 'ACC1008', 'ACC1019',  4600.00,  'TRANSFER', 'SUCCESS', 'Transport allowance',          '2024-07-26 09:00:00', '2024-07-26 09:00:06'),
('TXN100098', 'ACC1016', 'ACC1004',  9500.00,  'TRANSFER', 'SUCCESS', 'Capital rebalance',            '2024-07-26 10:00:00', '2024-07-26 10:00:08'),
('TXN100099', 'ACC1019', 'ACC1001',  2700.00,  'TRANSFER', 'PENDING', NULL,                           '2024-07-26 11:00:00', NULL),
('TXN100100', 'ACC1020', 'ACC1011',  5900.00,  'TRANSFER', 'SUCCESS', 'Monthly dues final',           '2024-07-26 12:00:00', '2024-07-26 12:00:07');


-- ============================================================
-- SECTION 4 : TRANSACTION AUDIT RECORDS (sample rows)
-- ============================================================
INSERT INTO transaction_audit
    (transaction_id, account_id, thread_name, operation, result, duration_ms, error_category, audit_timestamp)
VALUES
('TXN100001', 'ACC1001', 'txn-worker-1',  'VALIDATE_REQUEST',    'PASS', 2,    NULL,                   '2024-07-01 09:00:00'),
('TXN100001', 'ACC1001', 'txn-worker-1',  'CREDIT_BALANCE',       'PASS', 12,   NULL,                   '2024-07-01 09:00:00'),
('TXN100001', 'ACC1001', 'txn-worker-1',  'PERSIST_TRANSACTION',  'PASS', 8,    NULL,                   '2024-07-01 09:00:05'),
('TXN100034', 'ACC1015', 'txn-worker-3',  'VALIDATE_REQUEST',     'PASS', 1,    NULL,                   '2024-07-10 10:00:00'),
('TXN100034', 'ACC1015', 'txn-worker-3',  'CHECK_BALANCE',        'FAIL', 5,    'INSUFFICIENT_FUNDS',   '2024-07-10 10:00:00'),
('TXN100035', 'ACC1018', 'txn-worker-2',  'VALIDATE_REQUEST',     'PASS', 1,    NULL,                   '2024-07-10 11:00:00'),
('TXN100035', 'ACC1018', 'txn-worker-2',  'CHECK_LIMIT',          'FAIL', 3,    'LIMIT_EXCEEDED',       '2024-07-10 11:00:00'),
('TXN100039', 'ACC1004', 'txn-worker-5',  'VALIDATE_REQUEST',     'PASS', 2,    NULL,                   '2024-07-11 11:00:00'),
('TXN100039', 'ACC1004', 'txn-worker-5',  'ACQUIRE_LOCK',         'PASS', 15,   NULL,                   '2024-07-11 11:00:00'),
('TXN100039', 'ACC1004', 'txn-worker-5',  'DEBIT_BALANCE',        'FAIL', 5000, 'NETWORK_TIMEOUT',      '2024-07-11 11:00:00'),
('TXN100041', 'ACC1001', 'txn-worker-4',  'VALIDATE_REQUEST',     'PASS', 2,    NULL,                   '2024-07-12 09:00:00'),
('TXN100041', 'ACC1001', 'txn-worker-4',  'ACQUIRE_LOCK_SOURCE',  'PASS', 18,   NULL,                   '2024-07-12 09:00:00'),
('TXN100041', 'ACC1003', 'txn-worker-4',  'ACQUIRE_LOCK_DEST',    'PASS', 20,   NULL,                   '2024-07-12 09:00:00'),
('TXN100041', 'ACC1001', 'txn-worker-4',  'DEBIT_BALANCE',        'PASS', 25,   NULL,                   '2024-07-12 09:00:00'),
('TXN100041', 'ACC1003', 'txn-worker-4',  'CREDIT_BALANCE',       'PASS', 22,   NULL,                   '2024-07-12 09:00:00'),
('TXN100041', 'ACC1001', 'txn-worker-4',  'PERSIST_TRANSACTION',  'PASS', 10,   NULL,                   '2024-07-12 09:00:06'),
('TXN100065', 'ACC1004', 'txn-worker-6',  'ACQUIRE_LOCK_SOURCE',  'PASS', 20,   NULL,                   '2024-07-18 09:00:00'),
('TXN100065', 'ACC1010', 'txn-worker-6',  'ACQUIRE_LOCK_DEST',    'FAIL', 3000, 'DEADLOCK_DETECTED',    '2024-07-18 09:00:00'),
('TXN100065', 'ACC1004', 'txn-worker-6',  'ROLLBACK',             'PASS', 5,    'DEADLOCK_DETECTED',    '2024-07-18 09:00:00'),
('TXN100094', 'ACC1011', 'txn-worker-8',  'ACQUIRE_LOCK_SOURCE',  'FAIL', 5000, 'LOCK_TIMEOUT',         '2024-07-25 10:00:00'),
('TXN100094', 'ACC1011', 'txn-worker-8',  'ROLLBACK',             'PASS', 3,    'LOCK_TIMEOUT',         '2024-07-25 10:00:00');


-- ============================================================
-- SECTION 5 : FAILED TRANSACTION RECORDS
-- ============================================================
INSERT INTO failed_transaction
    (transaction_id, error_category, reason, account_id, amount, type, failed_at, stack_trace)
VALUES
('TXN100016', 'NETWORK_TIMEOUT',
 'Connection to core banking service timed out after 5000ms during deposit operation',
 'ACC1018', 500.00, 'DEPOSIT', '2024-07-05 11:00:03',
 'com.skybank.exception.NetworkTimeoutException: Read timed out\n\tat com.skybank.service.DepositService.execute(DepositService.java:112)\n\tat com.skybank.worker.TransactionWorker.run(TransactionWorker.java:88)'),

('TXN100034', 'INSUFFICIENT_FUNDS',
 'Account ACC1015 balance ₹3,200.00 is insufficient for withdrawal of ₹5,000.00',
 'ACC1015', 5000.00, 'WITHDRAWAL', '2024-07-10 10:00:02',
 NULL),

('TXN100035', 'LIMIT_EXCEEDED',
 'Requested withdrawal ₹2,00,000.00 exceeds daily limit of ₹1,00,000.00',
 'ACC1018', 200000.00, 'WITHDRAWAL', '2024-07-10 11:00:02',
 NULL),

('TXN100036', 'ACCOUNT_FROZEN',
 'Account ACC1017 is in FROZEN status and cannot process transactions',
 'ACC1017', 1000.00, 'WITHDRAWAL', '2024-07-10 12:00:02',
 NULL),

('TXN100037', 'ACCOUNT_INACTIVE',
 'Account ACC1009 is in INACTIVE status',
 'ACC1009', 500.00, 'WITHDRAWAL', '2024-07-11 09:00:02',
 NULL),

('TXN100039', 'NETWORK_TIMEOUT',
 'Socket read timeout during DEBIT_BALANCE operation on ACC1004 after 5000ms',
 'ACC1004', 2800.00, 'WITHDRAWAL', '2024-07-11 11:00:05',
 'com.skybank.exception.NetworkTimeoutException: Read timed out\n\tat com.skybank.service.WithdrawalService.debitAccount(WithdrawalService.java:78)'),

('TXN100061', 'INSUFFICIENT_FUNDS',
 'Account ACC1015 balance ₹3,200.00 is insufficient for transfer of ₹50,000.00',
 'ACC1015', 50000.00, 'TRANSFER', '2024-07-17 09:00:02',
 NULL),

('TXN100062', 'ACCOUNT_FROZEN',
 'Source account ACC1017 is FROZEN — transfer aborted before any debit',
 'ACC1017', 2000.00, 'TRANSFER', '2024-07-17 10:00:02',
 NULL),

('TXN100063', 'ACCOUNT_INACTIVE',
 'Source account ACC1009 is INACTIVE — transfer request rejected',
 'ACC1009', 1000.00, 'TRANSFER', '2024-07-17 11:00:02',
 NULL),

('TXN100064', 'SELF_TRANSFER',
 'Source and destination account are identical (ACC1001) — self-transfer is not permitted',
 'ACC1001', 500.00, 'TRANSFER', '2024-07-17 12:00:01',
 NULL),

('TXN100065', 'DEADLOCK_DETECTED',
 'MySQL deadlock detected while acquiring row lock on ACC1010 — transaction rolled back',
 'ACC1004', 6000.00, 'TRANSFER', '2024-07-18 09:00:03',
 'com.skybank.exception.DeadlockException: Deadlock found when trying to get lock; try restarting transaction\n\tat com.skybank.repository.AccountRepository.lockAndFetch(AccountRepository.java:201)\n\tat com.skybank.service.TransferService.executeTransfer(TransferService.java:155)'),

('TXN100094', 'LOCK_TIMEOUT',
 'Lock wait timeout exceeded (5s) while acquiring row-level lock on ACC1011',
 'ACC1011', 5800.00, 'TRANSFER', '2024-07-25 10:00:05',
 'com.skybank.exception.LockTimeoutException: Lock wait timeout exceeded; try restarting transaction\n\tat com.skybank.repository.AccountRepository.lockAndFetch(AccountRepository.java:201)'),

('TXN100017', 'ACCOUNT_INACTIVE',
 'Destination account ACC1009 is INACTIVE — deposit rejected',
 'ACC1009', 200.00, 'DEPOSIT', '2024-07-05 12:00:02',
 NULL),

('TXN100018', 'ACCOUNT_FROZEN',
 'Destination account ACC1017 is FROZEN — deposit rejected',
 'ACC1017', 3000.00, 'DEPOSIT', '2024-07-06 09:00:03',
 NULL);


-- Re-enable FK checks
SET FOREIGN_KEY_CHECKS = 1;
SET SQL_SAFE_UPDATES    = 1;

-- =============================================================================
-- END OF SEED DATA
-- =============================================================================
