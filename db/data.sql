-- 1. Insert Base Currency
INSERT INTO currencies (name)
VALUES ('USD');

-- 2. Insert a Test Customer
INSERT INTO customers (email, first_name, last_name, password, account_status, customer_role)
VALUES ('jane.doe@example.com', 'Jane', 'Doe','hashed_secure_password_123', 'ACTIVE', 'CUSTOMER');

-- 3. Insert a Financial Instrument (linked to Currency ID 1)
INSERT INTO instruments (currency_id, symbol, asset_class)
VALUES (1, 'AAPL', 'EQUITY_US');

-- 4. Open a Cash Account for the Customer
INSERT INTO cash_accounts (customer_id, currency_id, balance)
VALUES (1, 1, 5000.00000000);

-- 5. Insert an Initial Asset Position
INSERT INTO positions_held (customer_id, instrument_id, quantity)
VALUES (1, 1, 10);

-- 6. Insert Order Status Options
INSERT INTO status_table (name, reason) 
VALUES ('FILLED', NULL);

-- 7. Insert a Live Market Price Quote
INSERT INTO live_quotes (instrument_id, price, is_stale, market_state)
VALUES (1, 175.50000000, FALSE, 'OPEN');

-- 8. Log the Initial Customer Order Request
INSERT INTO order_log (customer_id, instrument_id, status_id, side, quantity) 
VALUES (1, 1, 1, 'BUY', 5);

-- 9. Create the Final Trade Match
INSERT INTO trade_orders (order_log_id, quote_id, status_id, executed_at, is_customer_accepted)
VALUES (1, 1, 1, CURRENT_TIMESTAMP, TRUE);

-- 10. Record the Ledger Balance Changes
INSERT INTO fill_log (cash_account_id, pre_order_balance, post_order_balance) 
VALUES (1, 5000.00000000, 4122.50000000); -- (5000 - (5 shares * 175.50))
