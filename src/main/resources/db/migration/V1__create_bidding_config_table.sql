-- V1__create_bidding_config_table.sql

CREATE TABLE bidding_config (
    -- Primary and business identifiers
    id VARCHAR(255) PRIMARY KEY,

    -- Configuration fields
    session_timeout_minutes INT,
    participant_timeout_seconds INT,
    max_counter_bids INT,

    -- Audit fields
    created_by VARCHAR(25),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(25),
    updated_at TIMESTAMPTZ DEFAULT now()
);

-- Indexes
CREATE INDEX idx_bidding_config_created_at ON bidding_config(created_at);
CREATE INDEX idx_bidding_config_updated_at ON bidding_config(updated_at);
