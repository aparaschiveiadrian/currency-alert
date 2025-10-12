-- ============================================================================
-- Migration: V2__DDL_Create_Crypto_Asset_Table
-- Description: Creates the crypto_asset table for cryptocurrency information
-- Domain: Rate Service
-- ============================================================================

-- Create crypto_asset table
CREATE TABLE IF NOT EXISTS crypto_asset
(
    id         UUID PRIMARY KEY      DEFAULT gen_random_uuid(),
    code       VARCHAR(15)  NOT NULL,             -- ex. BTC, ETH, SOL
    name       VARCHAR(100) NOT NULL,             -- Bitcoin, Ethereum, Solana
    price_usd  NUMERIC(20, 8) NOT NULL DEFAULT 0, -- Current price in USD
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_crypto_asset_code UNIQUE (code),
    CONSTRAINT uk_crypto_asset_name UNIQUE (name),
    CONSTRAINT chk_crypto_asset_price_usd CHECK (price_usd >= 0)
);

-- Create indexes for faster lookups
CREATE INDEX IF NOT EXISTS idx_crypto_asset_code ON crypto_asset (code);
CREATE INDEX IF NOT EXISTS idx_crypto_asset_name ON crypto_asset (name);
CREATE INDEX IF NOT EXISTS idx_crypto_asset_price_usd ON crypto_asset (price_usd);

-- Add comments for documentation
COMMENT ON TABLE crypto_asset IS 'Cryptocurrency assets tracked by the system';
COMMENT ON COLUMN crypto_asset.id IS 'Unique identifier for the crypto asset';
COMMENT ON COLUMN crypto_asset.code IS 'Cryptocurrency code (e.g., BTC, ETH, SOL)';
COMMENT ON COLUMN crypto_asset.name IS 'Full name of the cryptocurrency (e.g., Bitcoin, Ethereum)';
COMMENT ON COLUMN crypto_asset.price_usd IS 'Current price in USD (updated by Rate Service scheduler)';
COMMENT ON COLUMN crypto_asset.updated_at IS 'Timestamp when the asset information was last updated';
