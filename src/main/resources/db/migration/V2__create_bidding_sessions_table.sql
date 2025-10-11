-- V2__create_bidding_sessions_table.sql

CREATE TABLE bidding_sessions (
    -- Primary and business identifiers
    session_id VARCHAR(255) PRIMARY KEY,
    passenger_id VARCHAR(255) NOT NULL,

    -- Session state
    status VARCHAR(50) NOT NULL,
    session_timeout_at TIMESTAMPTZ NOT NULL,

    -- Auto-accept rules
    auto_accept_enabled BOOLEAN NOT NULL,
    auto_accept_price NUMERIC(19, 2),

    -- Fare details
    initial_fare NUMERIC(19, 2),
    selected_driver_id VARCHAR(255),
    final_agreed_fare NUMERIC(19, 2),

    -- Selection logic
    selection_method VARCHAR(50),

    -- Relationships
    trip_details_id VARCHAR(255),

    -- Completion / cancellation
    completed_at TIMESTAMPTZ,
    cancellation_reason VARCHAR(255),

    -- Audit fields
    created_by VARCHAR(25),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(25),
    updated_at TIMESTAMPTZ DEFAULT now(),

    -- Constraints
    CONSTRAINT fk_trip_details FOREIGN KEY (trip_details_id) REFERENCES bidding.trip_details(id)
);

-- Indexes
CREATE INDEX idx_bidding_sessions_status ON bidding.bidding_sessions(status);
CREATE INDEX idx_bidding_sessions_passenger_id ON bidding.bidding_sessions(passenger_id);
CREATE INDEX idx_bidding_sessions_selected_driver_id ON bidding.bidding_sessions(selected_driver_id);
CREATE INDEX idx_bidding_sessions_created_at ON bidding.bidding_sessions(created_at);
CREATE INDEX idx_bidding_sessions_completed_at ON bidding.bidding_sessions(completed_at);
