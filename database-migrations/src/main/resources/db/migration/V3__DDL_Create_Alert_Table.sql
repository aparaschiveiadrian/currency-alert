-- ============================================================================
-- Migration: V3_DDL_Create_Alert_Table
-- Description: Creates the alert table for user cryptocurrency price alerts
-- Domain: Alert Service
-- ============================================================================

-- Create direction enum type
CREATE TYPE direction_type AS ENUM ('ABOVE', 'BELOW');

-- Create alert table
CREATE TABLE IF NOT EXISTS alert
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
    CONSTRAINT fk_alert_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_alert_asset FOREIGN KEY (asset_id)
        REFERENCES crypto_asset (id) ON DELETE CASCADE,

    -- Check constraints
    CONSTRAINT chk_alert_target_rate CHECK (target_rate > 0)
);

-- Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_alert_user ON alert (user_id);
CREATE INDEX IF NOT EXISTS idx_alert_asset ON alert (asset_id);
CREATE INDEX IF NOT EXISTS idx_alert_active ON alert (active);
CREATE INDEX IF NOT EXISTS idx_alert_user_active ON alert (user_id, active);

-- Add comments for documentation
COMMENT ON TABLE alert IS 'User-defined price alerts for cryptocurrency assets';
COMMENT ON TYPE direction_type IS 'Direction of price movement that triggers an alert';
COMMENT ON COLUMN alert.id IS 'Unique identifier for the alert';
COMMENT ON COLUMN alert.user_id IS 'User who created the alert';
COMMENT ON COLUMN alert.asset_id IS 'Cryptocurrency asset being monitored';
COMMENT ON COLUMN alert.target_rate IS 'Target price that triggers the alert';
COMMENT ON COLUMN alert.direction IS 'Alert triggers when price goes ABOVE or BELOW target';
COMMENT ON COLUMN alert.active IS 'Whether the alert is currently active';
COMMENT ON COLUMN alert.created_at IS 'Timestamp when the alert was created';
COMMENT ON COLUMN alert.updated_at IS 'Timestamp when the alert was last modified';
COMMENT ON COLUMN alert.triggered_at IS 'Timestamp when the alert was triggered (NULL if not triggered)';

