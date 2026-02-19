CREATE SCHEMA IF NOT EXISTS market;

CREATE TABLE IF NOT EXISTS market.btc_candles_1m (
    open_time TIMESTAMPTZ PRIMARY KEY,
    open_price NUMERIC(20, 8) NOT NULL CHECK (open_price > 0),
    high_price NUMERIC(20, 8) NOT NULL CHECK (high_price > 0),
    low_price NUMERIC(20, 8) NOT NULL CHECK (low_price > 0),
    close_price NUMERIC(20, 8) NOT NULL CHECK (close_price > 0),
    volume NUMERIC(28, 10) NOT NULL CHECK (volume >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (high_price >= low_price)
);

CREATE TABLE IF NOT EXISTS market.btc_candles_5m (
    open_time TIMESTAMPTZ PRIMARY KEY,
    open_price NUMERIC(20, 8) NOT NULL CHECK (open_price > 0),
    high_price NUMERIC(20, 8) NOT NULL CHECK (high_price > 0),
    low_price NUMERIC(20, 8) NOT NULL CHECK (low_price > 0),
    close_price NUMERIC(20, 8) NOT NULL CHECK (close_price > 0),
    volume NUMERIC(28, 10) NOT NULL CHECK (volume >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (high_price >= low_price)
);

CREATE TABLE IF NOT EXISTS market.btc_candles_15m (
    open_time TIMESTAMPTZ PRIMARY KEY,
    open_price NUMERIC(20, 8) NOT NULL CHECK (open_price > 0),
    high_price NUMERIC(20, 8) NOT NULL CHECK (high_price > 0),
    low_price NUMERIC(20, 8) NOT NULL CHECK (low_price > 0),
    close_price NUMERIC(20, 8) NOT NULL CHECK (close_price > 0),
    volume NUMERIC(28, 10) NOT NULL CHECK (volume >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (high_price >= low_price)
);

CREATE INDEX IF NOT EXISTS idx_btc_candles_1m_created_at ON market.btc_candles_1m (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_btc_candles_5m_created_at ON market.btc_candles_5m (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_btc_candles_15m_created_at ON market.btc_candles_15m (created_at DESC);
