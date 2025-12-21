-- ============================================================================
-- V5__DDL_Create_Pending_Notifications_Table.sql
--
-- Purpose: Store failed email notifications for retry when SMTP recovers
-- Circuit Breaker Fallback Storage
-- ============================================================================

CREATE TABLE IF NOT EXISTS pending_notifications
(
    -- Primary Key
    id            UUID PRIMARY KEY        DEFAULT gen_random_uuid(),

    -- Original alert reference (for audit/debugging)
    alert_id      UUID           NOT NULL,

    -- Notification content (denormalized for retry without alert lookup)
    user_email    VARCHAR(255)   NOT NULL,
    asset_name    VARCHAR(100)   NOT NULL,
    target_rate   DECIMAL(20, 8) NOT NULL,
    direction     VARCHAR(10)    NOT NULL,
    triggered_at  TIMESTAMPTZ    NOT NULL,

    -- Retry management
    status        VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
    retry_count   INTEGER        NOT NULL DEFAULT 0,
    max_retries   INTEGER        NOT NULL DEFAULT 5,
    next_retry_at TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    last_error    TEXT,

    -- Audit timestamps
    created_at    TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

-- Index for retry scheduler query (most important!)
CREATE INDEX idx_pending_notifications_retry
    ON pending_notifications (status, next_retry_at)
    WHERE status = 'PENDING';

-- Index for alert lookup (debugging/audit)
CREATE INDEX idx_pending_notifications_alert_id
    ON pending_notifications (alert_id);

-- Index for user lookup (admin dashboard)
CREATE INDEX idx_pending_notifications_user_email
    ON pending_notifications (user_email);

-- Comment documentation
COMMENT ON TABLE pending_notifications IS 'Stores failed email notifications for retry when SMTP service recovers';
COMMENT ON COLUMN pending_notifications.status IS 'PENDING, SENT, FAILED, EXPIRED';
COMMENT ON COLUMN pending_notifications.next_retry_at IS 'Calculated with exponential backoff';