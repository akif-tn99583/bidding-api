-- V14__add_lifecycle_status_to_bid_offers.sql

-- Add lifecycle_status column with default value
ALTER TABLE bid_offers
    ADD COLUMN lifecycle_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';

-- Add index for performance on common query pattern
CREATE INDEX idx_bid_offers_driver_lifecycle
    ON bid_offers(driver_id, lifecycle_status, session_id);
