-- V9__create_bid_offers_table.sql

CREATE TABLE bid_offers (
    bid_id VARCHAR(50) PRIMARY KEY,
    session_id VARCHAR(50) NOT NULL,  -- FK → bidding_sessions.session_id
    user_id VARCHAR(20) NOT NULL,    -- Always the passenger
    driver_id VARCHAR(20) NOT NULL,  -- Always the driver
    amount NUMERIC(12, 2),
    message VARCHAR(255),
    user_status VARCHAR(20) NOT NULL,    -- Enum: BidStatus
    driver_status VARCHAR(20) NOT NULL,  -- Enum: BidStatus

    -- Audit fields
    created_by VARCHAR(25),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(25),
    updated_at TIMESTAMPTZ DEFAULT now(),

    CONSTRAINT fk_session FOREIGN KEY (session_id) REFERENCES bidding_sessions(session_id)
);
