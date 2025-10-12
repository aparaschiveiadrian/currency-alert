-- ============================================================================
-- Migration: V3_DDL_Create_Alert_Table
-- Description: Creates the alerts table for user cryptocurrency price alerts
-- Domain: Alert Service
-- ============================================================================

-- Create direction enum type
CREATE TYPE direction_type AS ENUM ('ABOVE', 'BELOW');

-- Create alerts table
CREATE TABLE IF NOT EXISTS alerts
(
    id           UUID PRIMARY KEY        DEFAULT gen_random_uuid(),
    user_id      UUID           NOT NULL,
    asset_id     UUID           NOT NULL,
    target_rate  NUMERIC(20, 8) NOT NULL,              -- Target price for the alert
    direction    direction_type NOT NULL,              -- Alert when price goes ABOVE or BELOW
    active       BOOLEAN        NOT NULL DEFAULT TRUE, -- Whether the alert is active
    created_at   TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ    NOT NULL DEFAULT now(),
    triggered_at TIMESTAMPTZ,                          -- When the alert was triggered (if ever)

    -- Foreign key constraints with cascade delete
    CONSTRAINT fk_alerts_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_alerts_asset FOREIGN KEY (asset_id)
        REFERENCES crypto_assets (id) ON DELETE CASCADE,

    -- Check constraints
    CONSTRAINT chk_alerts_target_rate CHECK (target_rate > 0)
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_alerts_user ON alerts (user_id);
CREATE INDEX IF NOT EXISTS idx_alerts_asset ON alerts (asset_id);
CREATE INDEX IF NOT EXISTS idx_alerts_active ON alerts (active);
CREATE INDEX IF NOT EXISTS idx_alerts_user_active ON alerts (user_id, active);

-- Add comments for documentation
COMMENT ON TABLE alerts IS 'User-defined price alerts for cryptocurrency assets';
COMMENT ON TYPE direction_type IS 'Direction of price movement that triggers an alert';
COMMENT ON COLUMN alerts.id IS 'Unique identifier for the alert';
COMMENT ON COLUMN alerts.user_id IS 'User who created the alert';
COMMENT ON COLUMN alerts.asset_id IS 'Cryptocurrency asset being monitored';
COMMENT ON COLUMN alerts.target_rate IS 'Target price that triggers the alert';
COMMENT ON COLUMN alerts.direction IS 'Alert triggers when price goes ABOVE or BELOW target';
COMMENT ON COLUMN alerts.active IS 'Whether the alert is currently active';
COMMENT ON COLUMN alerts.created_at IS 'Timestamp when the alert was created';
COMMENT ON COLUMN alerts.updated_at IS 'Timestamp when the alert was last modified';
COMMENT ON COLUMN alerts.triggered_at IS 'Timestamp when the alert was triggered (NULL if not triggered)';

