-- New schema, refactored to be easier to work with and less redundant --
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS instruments CASCADE;
DROP TABLE IF EXISTS holdings CASCADE;
DROP TABLE IF EXISTS order_log CASCADE;

CREATE TABLE IF NOT EXISTS users (
    user_id                  SERIAL PRIMARY KEY,
    first_name               VARCHAR(255) NOT NULL,
    last_name                VARCHAR(255) NOT NULL,
    email                    VARCHAR(255) NOT NULL UNIQUE,
    user_password            VARCHAR(255) NOT NULL,
    user_role                VARCHAR(10) NOT NULL 
                             CHECK (user_role IN ('CUSTOMER', 'SUPPORT', 'COMMERCIAL', 'COMPLIANCE')),
    cash                     NUMERIC(20, 8) DEFAULT NULL,
    created_at               TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    user_status              VARCHAR(10) NOT NULL DEFAULT 'ACTIVE'
                             CHECK (user_status IN ('ACTIVE', 'SUSPENDED', 'CLOSED', 'PENDING')),
    last_day_portfolio_value NUMERIC(20, 8) DEFAULT NULL
);

CREATE TABLE IF NOT EXISTS instruments (
    instrument_id SERIAL PRIMARY KEY,
    --currency      CHAR(3) NOT NULL CHECK (currency IN ('USD', 'EUR', 'INR')),
    symbol          VARCHAR(32) NOT NULL UNIQUE,
    instrument_name VARCHAR(255) NOT NULL,
    asset_class     VARCHAR(32) NOT NULL
                    CHECK (asset_class IN ('EQUITY_US', 'EQUITY_UK', 'EQUITY_IN', 'FX', 'CRYPTO')),
    exchange        VARCHAR(64) NOT NULL,
    currency        CHAR(3) NOT NULL,
    tradable        BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS holdings (
    user_id INT NOT NULL REFERENCES users(user_id),
    instrument_id INT NOT NULL REFERENCES instruments(instrument_id),
    quantity      INT NOT NULL DEFAULT 0,
    PRIMARY KEY (user_id, instrument_id)
);

CREATE TABLE IF NOT EXISTS order_log (
    order_log_id  SERIAL PRIMARY KEY,
    user_id       INT NOT NULL,
    instrument_id INT NOT NULL,
    status_id     VARCHAR(9) NOT NULL CHECK (status_id IN ('SUBMITTED', 'ACCEPTED', 'FILLED', 'REJECTED')),
    reason        VARCHAR(32)
                  CHECK (reason IS NULL OR reason IN (
                  'ORDER_EXECUTED',
                  'SIX_INSUFFICIENT_FUNDS',
                  'SEVEN_INSUFFICIENT_HOLDINGS',
                  'ONE_NONEXISTENT_USER',
                  'THREEA_NONEXISTENT_ITEM',
                  'THREEB_INSTRUMENT_NOT_TRADEABLE',
                  'FOUR_INSUFFICIENT_QUANTITY',
                  'FIVE_PRICE_TOO_LOW',
                  'CANCELLED_BY_CUSTOMER',
                  'TWO_CUSTOMER_NOT_ACTIVE',
                  'NOT_A_CUSTOMER',
                  'EIGHT_ORDER_ID_NOT_UNIQUE',
                  'DUPLICATE_ORDER_SUSPECTED'
                   )),
    side          VARCHAR(4) NOT NULL CHECK (side IN ('BUY', 'SELL')),
    quantity      INT NOT NULL CHECK (quantity > 0),
    submitted_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    executed_at   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    price         NUMERIC(20, 8) NOT NULL CHECK (price > 0)
);