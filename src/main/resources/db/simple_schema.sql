-- Super simple PostgreSQL schema for pgAdmin. No security features, triggers or extras.

CREATE TABLE client (
    client_id  SERIAL PRIMARY KEY,
    email      VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE instrument (
    instrument_id SERIAL PRIMARY KEY,
    symbol        VARCHAR(20) NOT NULL UNIQUE,
    asset_class   VARCHAR(10) NOT NULL CHECK (asset_class IN ('equity', 'fx', 'crypto')),
    market        VARCHAR(20) NOT NULL
);

CREATE TABLE quote (
    quote_id      SERIAL PRIMARY KEY,
    instrument_id INT NOT NULL REFERENCES instrument(instrument_id),
    price         NUMERIC(20, 8) NOT NULL,
    quoted_at     TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE cash_account (
    client_id INT PRIMARY KEY REFERENCES client(client_id),
    balance   NUMERIC(20, 2) NOT NULL DEFAULT 0
);

CREATE TABLE position (
    client_id     INT NOT NULL REFERENCES client(client_id),
    instrument_id INT NOT NULL REFERENCES instrument(instrument_id),
    quantity      NUMERIC(20, 8) NOT NULL DEFAULT 0,
    PRIMARY KEY (client_id, instrument_id)
);

CREATE TABLE trading_order (
    order_id      SERIAL PRIMARY KEY,
    client_id     INT NOT NULL REFERENCES client(client_id),
    instrument_id INT NOT NULL REFERENCES instrument(instrument_id),
    side          VARCHAR(4) NOT NULL CHECK (side IN ('buy', 'sell')),
    quantity      NUMERIC(20, 8) NOT NULL CHECK (quantity > 0),
    status        VARCHAR(10) NOT NULL DEFAULT 'submitted'
                  CHECK (status IN ('submitted', 'accepted', 'filled', 'rejected')),
    submitted_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Permanent record of a filled order (the audit trail).
CREATE TABLE trade (
    trade_id     SERIAL PRIMARY KEY,
    order_id     INT NOT NULL UNIQUE REFERENCES trading_order(order_id),
    quote_id     INT NOT NULL REFERENCES quote(quote_id),
    price        NUMERIC(20, 8) NOT NULL,
    executed_at  TIMESTAMP NOT NULL DEFAULT NOW()
);
