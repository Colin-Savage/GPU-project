INSERT INTO users (
    first_name, last_name, email, user_password, user_role, cash
) VALUES
    ('Alex', 'Morgan', 'alex.morgan@example.test', 'dummy-hash-1', 'CUSTOMER', '10000.00'),
    ('Jamie', 'Lee', 'jamie.lee@example.test', 'dummy-hash-2', 'SUPPORT', '10000.00');

INSERT INTO instruments (symbol, asset_class) VALUES
    ('AAPL', 'EQUITY_US'),
    ('RELIANCE', 'EQUITY_IN');

INSERT INTO holdings (user_id, instrument_id, quantity) VALUES
    (1, 1, 10),
    (2, 2, 25);

INSERT INTO order_log (
    user_id, instrument_id, status_id, reason, side, quantity, price
) VALUES
    (1, 1, 'SUBMITTED', NULL, 'BUY', 2, 189.50000000),
    (2, 2, 'FILLED', NULL, 'SELL', 5, 2450.00000000);