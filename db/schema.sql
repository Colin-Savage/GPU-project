-- PostgreSQL schema corresponding to src/main/resources/simple_erd.mmd.
DROP TABLE IF EXISTS currencies CASCADE;
DROP TABLE IF EXISTS customers CASCADE;
DROP TABLE IF EXISTS instruments CASCADE;
DROP TABLE IF EXISTS live_quotes CASCADE;
DROP TABLE IF EXISTS cash_accounts CASCADE;
DROP TABLE IF EXISTS positions_held CASCADE;
DROP TABLE IF EXISTS status_table CASCADE;
DROP TABLE IF EXISTS order_log CASCADE;
DROP TABLE IF EXISTS trade_orders CASCADE;
DROP TABLE IF EXISTS fill_log CASCADE;

CREATE TABLE IF NOT EXISTS currencies (
    currency_id SERIAL PRIMARY KEY,
    name        CHAR(3) NOT NULL UNIQUE
);

-- TODO: SEE WHY ROLE DEFAULT DON'T WORK BROOOOOOOOO
CREATE TABLE IF NOT EXISTS customers (
    customer_id    SERIAL PRIMARY KEY,
    first_name     VARCHAR(255) NOT NULL,
    last_name      VARCHAR(255) NOT NULL,
    email          VARCHAR(255) NOT NULL UNIQUE,
    password       VARCHAR(255) NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    account_status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE'
                   CHECK (account_status IN ('ACTIVE', 'SUSPENDED', 'CLOSED')),
    customer_role  VARCHAR(8) NOT NULL DEFAULT 'CUSTOMER' 
                   CHECK (customer_role IN ('CUSTOMER', 'ADMIN'))
);

CREATE TABLE IF NOT EXISTS instruments (
    instrument_id SERIAL PRIMARY KEY,
    currency_id   INT NOT NULL REFERENCES currencies(currency_id),
    symbol        VARCHAR(10) NOT NULL UNIQUE,
    asset_class   VARCHAR(32) NOT NULL
                  CHECK (asset_class IN ('EQUITY_US', 'EQUITY_UK', 'EQUITY_IN', 'FX', 'CRYPTO'))
);

CREATE TABLE IF NOT EXISTS live_quotes (
    quote_id      SERIAL PRIMARY KEY,
    instrument_id INT NOT NULL REFERENCES instruments(instrument_id),
    price         NUMERIC(20, 8) NOT NULL CHECK (price > 0),
    is_stale      BOOLEAN NOT NULL DEFAULT FALSE,
    market_state  VARCHAR(7) NOT NULL DEFAULT 'UNKNOWN'
                  CHECK (market_state IN ('OPEN', 'CLOSED', 'PRE', 'POST', 'UNKNOWN')),
    quoted_at     TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cash_accounts (
    cash_account_id SERIAL PRIMARY KEY,
    customer_id     INT NOT NULL REFERENCES customers(customer_id),
    currency_id     INT NOT NULL REFERENCES currencies(currency_id),
    balance         NUMERIC(20, 8) NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS positions_held (
    customer_id   INT NOT NULL REFERENCES customers(customer_id),
    instrument_id INT NOT NULL REFERENCES instruments(instrument_id),
    quantity      INT NOT NULL DEFAULT 0,
    PRIMARY KEY (customer_id, instrument_id)
);

CREATE TABLE IF NOT EXISTS status_table (
    status_id SERIAL PRIMARY KEY,
    name      VARCHAR(10) NOT NULL UNIQUE
              CHECK (name IN ('SUBMITTED', 'ACCEPTED', 'FILLED', 'REJECTED')),
    reason    VARCHAR(32)
              CHECK (reason IS NULL OR reason IN (
                  'INSUFFICIENT_FUNDS',
                  'PRICE_NOT_MET',
                  'INSTRUMENT_NOT_TRADABLE',
                  'CANCELLED_BY_CUSTOMER'
              ))
);

CREATE TABLE IF NOT EXISTS order_log (
    order_log_id  SERIAL PRIMARY KEY,
    customer_id   INT NOT NULL REFERENCES customers(customer_id),
    instrument_id INT NOT NULL REFERENCES instruments(instrument_id),
    status_id     INT NOT NULL REFERENCES status_table(status_id),
    side          VARCHAR(4) NOT NULL CHECK (side IN ('BUY', 'SELL')),
    quantity      INT NOT NULL CHECK (quantity > 0),
    submitted_at  TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- "order" is a SQL keyword; trade_order represents the ERD's ORDER entity.
CREATE TABLE IF NOT EXISTS trade_orders (
    order_id             SERIAL PRIMARY KEY,
    order_log_id         INT NOT NULL UNIQUE REFERENCES order_log(order_log_id),
    quote_id             INT NOT NULL REFERENCES live_quotes(quote_id),
    status_id            INT NOT NULL REFERENCES status_table(status_id),
    executed_at          TIMESTAMPTZ,
    is_customer_accepted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS fill_log (
    fill_log_id         SERIAL PRIMARY KEY,
    cash_account_id     INT NOT NULL REFERENCES cash_accounts(cash_account_id),
    pre_order_balance   NUMERIC(20, 8) NOT NULL,
    post_order_balance  NUMERIC(20, 8) NOT NULL,
    cash_transferred_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS live_quote_instrument_quoted_at_idx
    ON live_quotes (instrument_id, quoted_at DESC);
CREATE INDEX IF NOT EXISTS cash_account_customer_id_idx ON cash_accounts (customer_id);
CREATE INDEX IF NOT EXISTS position_held_instrument_id_idx ON positions_held (instrument_id);
CREATE INDEX IF NOT EXISTS order_log_customer_submitted_at_idx
    ON order_log (customer_id, submitted_at DESC);
CREATE INDEX IF NOT EXISTS order_log_instrument_id_idx ON order_log (instrument_id);
CREATE INDEX IF NOT EXISTS order_log_status_id_idx ON order_log (status_id);
CREATE INDEX IF NOT EXISTS trade_order_quote_id_idx ON trade_orders (quote_id);
CREATE INDEX IF NOT EXISTS trade_order_status_id_idx ON trade_orders (status_id);
CREATE INDEX IF NOT EXISTS fill_log_cash_account_id_idx ON fill_log (cash_account_id);