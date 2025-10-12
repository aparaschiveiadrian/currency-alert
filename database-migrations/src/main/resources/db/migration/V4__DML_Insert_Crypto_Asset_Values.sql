-- ============================================================================
-- Migration: V4__DML_Insert_Crypto_Asset_Values
-- Description: Inserts the 50 most popular cryptocurrencies as initial seed data
-- Domain: Rate Service
-- ============================================================================

INSERT INTO crypto_assets (code, name, price_usd)
VALUES
    -- Top 10
    ('BTC', 'Bitcoin', 43250.00),
    ('ETH', 'Ethereum', 2280.50),
    ('USDT', 'Tether', 1.00),
    ('BNB', 'BNB', 312.75),
    ('SOL', 'Solana', 98.40),
    ('USDC', 'USD Coin', 1.00),
    ('XRP', 'XRP', 0.62),
    ('DOGE', 'Dogecoin', 0.085),
    ('ADA', 'Cardano', 0.58),
    ('TRX', 'TRON', 0.13),
    
    -- 11-20
    ('AVAX', 'Avalanche', 36.80),
    ('SHIB', 'Shiba Inu', 0.00001025),
    ('DOT', 'Polkadot', 7.25),
    ('LINK', 'Chainlink', 15.40),
    ('MATIC', 'Polygon', 0.89),
    ('DAI', 'Dai', 1.00),
    ('LTC', 'Litecoin', 72.50),
    ('BCH', 'Bitcoin Cash', 245.30),
    ('UNI', 'Uniswap', 6.85),
    ('ATOM', 'Cosmos', 10.20),
    
    -- 21-30
    ('XLM', 'Stellar', 0.12),
    ('XMR', 'Monero', 158.60),
    ('ETC', 'Ethereum Classic', 26.40),
    ('FIL', 'Filecoin', 5.80),
    ('APT', 'Aptos', 8.75),
    ('HBAR', 'Hedera', 0.078),
    ('NEAR', 'NEAR Protocol', 5.65),
    ('VET', 'VeChain', 0.032),
    ('ARB', 'Arbitrum', 1.15),
    ('ALGO', 'Algorand', 0.18),
    
    -- 31-40
    ('OP', 'Optimism', 2.45),
    ('MKR', 'Maker', 2650.00),
    ('GRT', 'The Graph', 0.16),
    ('AAVE', 'Aave', 98.50),
    ('STX', 'Stacks', 1.92),
    ('INJ', 'Injective', 28.30),
    ('SUI', 'Sui', 1.45),
    ('RUNE', 'THORChain', 5.20),
    ('IMX', 'Immutable', 1.68),
    ('SNX', 'Synthetix', 2.85),
    
    -- 41-50
    ('QNT', 'Quant', 118.40),
    ('FTM', 'Fantom', 0.52),
    ('SAND', 'The Sandbox', 0.48),
    ('MANA', 'Decentraland', 0.56),
    ('AXS', 'Axie Infinity', 7.35),
    ('EGLD', 'MultiversX', 48.20),
    ('XTZ', 'Tezos', 1.08),
    ('EOS', 'EOS', 0.85),
    ('THETA', 'Theta Network', 1.42),
    ('FLOW', 'Flow', 0.88)
ON CONFLICT (code) DO NOTHING;

-- Add comment
COMMENT ON TABLE crypto_assets IS 'Cryptocurrency assets tracked by the system - seeded with 50 most popular cryptocurrencies';

