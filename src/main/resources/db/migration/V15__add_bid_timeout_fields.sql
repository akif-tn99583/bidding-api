-- V15__add_bid_timeout_fields.sql

-- Add user and driver timeout fields
ALTER TABLE bid_offers
    ADD COLUMN user_timeout_at TIMESTAMP NULL,
    ADD COLUMN driver_timeout_at TIMESTAMP NULL;

-- Add indexes for timeout-based queries
CREATE INDEX idx_bid_offers_user_timeout
    ON bid_offers(user_timeout_at)
    WHERE user_timeout_at IS NOT NULL;

CREATE INDEX idx_bid_offers_driver_timeout
    ON bid_offers(driver_timeout_at)
    WHERE driver_timeout_at IS NOT NULL;

-- Composite index for driver queries with timeout filtering
CREATE INDEX idx_bid_offers_driver_lifecycle_timeout
    ON bid_offers(driver_id, lifecycle_status, driver_timeout_at)
    WHERE lifecycle_status = 'ACTIVE';
