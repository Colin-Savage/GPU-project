-- Super simple PostgreSQL schema for pgAdmin. No security features, triggers or extras.

CREATE TABLE client (
    client_id  SERIAL PRIMARY KEY,
    email      VARCHAR(255) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE instrument (
    instrument_id SERIAL PRIMARY KEY,
    symbol        VARCHAR(4) NOT NULL UNIQUE,
    asset_class   VARCHAR(6) NOT NULL,
    currency      CHAR(3) NOT NULL
);

CREATE TABLE quote (
    quote_id      SERIAL PRIMARY KEY,
    instrument_id INT NOT NULL REFERENCES instrument(instrument_id),
    price         NUMERIC(20, 8) NOT NULL,
    quoted_at     TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE cash_account (
    client_id INT PRIMARY KEY REFERENCES client(client_id),
    balance   NUMERIC(20, 2) NOT NULL DEFAULT 0,
    currency  CHAR(3) NOT NULL
);

CREATE TABLE position (
    client_id     INT NOT NULL REFERENCES client(client_id),
    instrument_id INT NOT NULL REFERENCES instrument(instrument_id),
    quantity      NUMERIC(20, 8) NOT NULL DEFAULT 0,
    PRIMARY KEY (client_id, instrument_id)
);

CREATE TABLE status (
    status_id SERIAL PRIMARY KEY,
    name      VARCHAR(10) NOT NULL UNIQUE
              CHECK (name IN ('submitted', 'accepted', 'filled', 'rejected'))
);

CREATE TABLE trading_log (
    order_id      SERIAL PRIMARY KEY,
    client_id     INT NOT NULL REFERENCES client(client_id),
    instrument_id INT NOT NULL REFERENCES instrument(instrument_id),
    side          VARCHAR(4) NOT NULL CHECK (side IN ('buy', 'sell')),
    quantity      NUMERIC(20, 8) NOT NULL CHECK (quantity > 0),
    status_id     INT NOT NULL REFERENCES status(status_id),
    submitted_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE trade (
    trade_id     SERIAL PRIMARY KEY,
    order_id     INT NOT NULL UNIQUE REFERENCES trading_log(order_id),
    quote_id     INT NOT NULL REFERENCES quote(quote_id),
    executed_at  TIMESTAMP NOT NULL DEFAULT NOW()
);
