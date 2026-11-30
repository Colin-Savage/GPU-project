-- ==========================================
-- 1. USERS
-- ==========================================
INSERT INTO users (
    first_name, last_name, email, user_password, user_role, cash
) VALUES
    ('Alex', 'Morgan', 'alex.morgan@example.test', 'dummy-hash-1', 'CUSTOMER', 10000.00000000),
    ('Jamie', 'Lee', 'jamie.lee@example.test', 'pass', 'CUSTOMER', 25450.75000000);

-- ==========================================
-- 2. INSTRUMENTS (IDs 1 through 20)
-- ==========================================
INSERT INTO instruments (symbol, asset_class) VALUES
    -- EQUITY_US (IDs 1 - 7)
    ('AAPL', 'EQUITY_US'),       -- 1
    ('RELIANCE', 'EQUITY_IN'),   -- 2 (kept at ID 2 to match your original seed)
    ('MSFT', 'EQUITY_US'),       -- 3
    ('GOOGL', 'EQUITY_US'),      -- 4
    ('AMZN', 'EQUITY_US'),       -- 5
    ('NVDA', 'EQUITY_US'),       -- 6
    ('TSLA', 'EQUITY_US'),       -- 7
    -- EQUITY_UK (IDs 8 - 11)
    ('HSBA', 'EQUITY_UK'),       -- 8
    ('BP', 'EQUITY_UK'),         -- 9
    ('AZN', 'EQUITY_UK'),        -- 10
    ('ULVR', 'EQUITY_UK'),       -- 11
    -- EQUITY_IN (IDs 12 - 15)
    ('TCS', 'EQUITY_IN'),        -- 12
    ('INFY', 'EQUITY_IN'),       -- 13
    ('HDFCBANK', 'EQUITY_IN'),   -- 14
    ('WIPRO', 'EQUITY_IN'),      -- 15
    -- CRYPTO (IDs 16 - 20)
    ('BTC', 'CRYPTO'),           -- 16
    ('ETH', 'CRYPTO'),           -- 17
    ('SOL', 'CRYPTO'),           -- 18
    ('ADA', 'CRYPTO'),           -- 19
    ('DOT', 'CRYPTO');           -- 20

-- ==========================================
-- 3. HOLDINGS (Original for User 1 + Expanded for User 2)
-- ==========================================
INSERT INTO holdings (user_id, instrument_id, quantity) VALUES
    -- User 1 (Alex)
    (1, 1, 10),

    -- User 2 (Jamie Lee)
    (2, 1, 15),    -- AAPL
    (2, 2, 25),    -- RELIANCE
    (2, 3, 8),     -- MSFT
    (2, 4, 12),    -- GOOGL
    (2, 6, 40),    -- NVDA
    (2, 7, 0),     -- TSLA (sold off completely; good edge case for 0 quantity)
    (2, 8, 120),   -- HSBA
    (2, 10, 18),   -- AZN
    (2, 12, 30),   -- TCS
    (2, 14, 50),   -- HDFCBANK
    (2, 16, 2),    -- BTC
    (2, 17, 14),   -- ETH
    (2, 18, 85);   -- SOL

-- ==========================================
-- 4. ORDER LOG (Original for User 1 + Comprehensive History for User 2)
-- ==========================================
INSERT INTO order_log (
    user_id, instrument_id, status_id, reason, side, quantity, submitted_at, executed_at, price
) VALUES
    -- User 1 (Alex)
    (1, 1, 'SUBMITTED', NULL, 'BUY', 2, CURRENT_TIMESTAMP - INTERVAL '1 hour', NULL, 189.50000000),

    -- User 2 (Jamie Lee) - Historical Filled Orders (BUY & SELL across asset classes)
    (2, 2, 'FILLED', 'ORDER_EXECUTED', 'BUY', 30, CURRENT_TIMESTAMP - INTERVAL '90 days', CURRENT_TIMESTAMP - INTERVAL '90 days' + INTERVAL '2 seconds', 2410.00000000),
    (2, 2, 'FILLED', NULL, 'SELL', 5, CURRENT_TIMESTAMP - INTERVAL '85 days', CURRENT_TIMESTAMP - INTERVAL '85 days' + INTERVAL '1 second', 2450.00000000),
    (2, 1, 'FILLED', 'ORDER_EXECUTED', 'BUY', 10, CURRENT_TIMESTAMP - INTERVAL '80 days', CURRENT_TIMESTAMP - INTERVAL '80 days' + INTERVAL '3 seconds', 175.25000000),
    (2, 1, 'FILLED', 'ORDER_EXECUTED', 'BUY', 5, CURRENT_TIMESTAMP - INTERVAL '72 days', CURRENT_TIMESTAMP - INTERVAL '72 days' + INTERVAL '1 second', 182.40000000),
    (2, 3, 'FILLED', 'ORDER_EXECUTED', 'BUY', 8, CURRENT_TIMESTAMP - INTERVAL '68 days', CURRENT_TIMESTAMP - INTERVAL '68 days' + INTERVAL '4 seconds', 415.00000000),
    (2, 4, 'FILLED', 'ORDER_EXECUTED', 'BUY', 12, CURRENT_TIMESTAMP - INTERVAL '60 days', CURRENT_TIMESTAMP - INTERVAL '60 days' + INTERVAL '2 seconds', 164.80000000),
    (2, 6, 'FILLED', 'ORDER_EXECUTED', 'BUY', 50, CURRENT_TIMESTAMP - INTERVAL '55 days', CURRENT_TIMESTAMP - INTERVAL '55 days' + INTERVAL '1 second', 118.50000000),
    (2, 6, 'FILLED', 'ORDER_EXECUTED', 'SELL', 10, CURRENT_TIMESTAMP - INTERVAL '48 days', CURRENT_TIMESTAMP - INTERVAL '48 days' + INTERVAL '2 seconds', 132.00000000),
    (2, 7, 'FILLED', 'ORDER_EXECUTED', 'BUY', 15, CURRENT_TIMESTAMP - INTERVAL '45 days', CURRENT_TIMESTAMP - INTERVAL '45 days' + INTERVAL '2 seconds', 210.00000000),
    (2, 7, 'FILLED', 'ORDER_EXECUTED', 'SELL', 15, CURRENT_TIMESTAMP - INTERVAL '40 days', CURRENT_TIMESTAMP - INTERVAL '40 days' + INTERVAL '1 second', 238.75000000),
    (2, 8, 'FILLED', 'ORDER_EXECUTED', 'BUY', 120, CURRENT_TIMESTAMP - INTERVAL '36 days', CURRENT_TIMESTAMP - INTERVAL '36 days' + INTERVAL '5 seconds', 6.85000000),
    (2, 10, 'FILLED', 'ORDER_EXECUTED', 'BUY', 18, CURRENT_TIMESTAMP - INTERVAL '32 days', CURRENT_TIMESTAMP - INTERVAL '32 days' + INTERVAL '2 seconds', 121.40000000),
    (2, 12, 'FILLED', 'ORDER_EXECUTED', 'BUY', 30, CURRENT_TIMESTAMP - INTERVAL '28 days', CURRENT_TIMESTAMP - INTERVAL '28 days' + INTERVAL '3 seconds', 3890.00000000),
    (2, 14, 'FILLED', 'ORDER_EXECUTED', 'BUY', 50, CURRENT_TIMESTAMP - INTERVAL '25 days', CURRENT_TIMESTAMP - INTERVAL '25 days' + INTERVAL '2 seconds', 1620.50000000),
    (2, 16, 'FILLED', 'ORDER_EXECUTED', 'BUY', 2, CURRENT_TIMESTAMP - INTERVAL '21 days', CURRENT_TIMESTAMP - INTERVAL '21 days' + INTERVAL '1 second', 64250.00000000),
    (2, 17, 'FILLED', 'ORDER_EXECUTED', 'BUY', 20, CURRENT_TIMESTAMP - INTERVAL '18 days', CURRENT_TIMESTAMP - INTERVAL '18 days' + INTERVAL '1 second', 3120.00000000),
    (2, 17, 'FILLED', 'ORDER_EXECUTED', 'SELL', 6, CURRENT_TIMESTAMP - INTERVAL '14 days', CURRENT_TIMESTAMP - INTERVAL '14 days' + INTERVAL '1 second', 3390.25000000),
    (2, 18, 'FILLED', 'ORDER_EXECUTED', 'BUY', 85, CURRENT_TIMESTAMP - INTERVAL '10 days', CURRENT_TIMESTAMP - INTERVAL '10 days' + INTERVAL '1 second', 148.60000000),

    -- User 2 (Jamie Lee) - Rejected Orders (Testing all failure reasons in CHECK constraint)
    (2, 16, 'REJECTED', 'INSUFFICIENT_FUNDS', 'BUY', 10, CURRENT_TIMESTAMP - INTERVAL '19 days', NULL, 65000.00000000),
    (2, 1, 'REJECTED', 'INSUFFICIENT_HOLDINGS', 'SELL', 500, CURRENT_TIMESTAMP - INTERVAL '15 days', NULL, 192.00000000),
    (2, 999, 'REJECTED', 'NONEXISTENT_ITEM', 'BUY', 5, CURRENT_TIMESTAMP - INTERVAL '12 days', NULL, 100.00000000),
    (2, 15, 'REJECTED', 'INSTRUMENT_NOT_TRADABLE', 'BUY', 25, CURRENT_TIMESTAMP - INTERVAL '9 days', NULL, 540.00000000),
    (2, 5, 'REJECTED', 'CANCELLED_BY_CUSTOMER', 'BUY', 10, CURRENT_TIMESTAMP - INTERVAL '7 days', NULL, 186.20000000),
    (2, 9, 'REJECTED', 'CUSTOMER_NOT_ACTIVE', 'BUY', 40, CURRENT_TIMESTAMP - INTERVAL '5 days', NULL, 4.95000000),
    (2, 11, 'REJECTED', 'NOT_A_CUSTOMER', 'BUY', 12, CURRENT_TIMESTAMP - INTERVAL '4 days', NULL, 55.10000000),

    -- User 2 (Jamie Lee) - Recent Open / In-Flight Orders (ACCEPTED & SUBMITTED)
    (2, 5, 'ACCEPTED', NULL, 'BUY', 7, CURRENT_TIMESTAMP - INTERVAL '3 hours', NULL, 188.00000000),
    (2, 13, 'ACCEPTED', NULL, 'BUY', 15, CURRENT_TIMESTAMP - INTERVAL '2 hours', NULL, 1510.00000000),
    (2, 19, 'ACCEPTED', NULL, 'BUY', 500, CURRENT_TIMESTAMP - INTERVAL '90 minutes', NULL, 0.45200000),
    (2, 6, 'SUBMITTED', NULL, 'SELL', 5, CURRENT_TIMESTAMP - INTERVAL '30 minutes', NULL, 141.25000000),
    (2, 20, 'SUBMITTED', NULL, 'BUY', 100, CURRENT_TIMESTAMP - INTERVAL '10 minutes', NULL, 7.15000000),
    (2, 1, 'SUBMITTED', NULL, 'BUY', 3, CURRENT_TIMESTAMP - INTERVAL '2 minutes', NULL, 195.80000000);
