-- V2__create_session_participants_table.sql

CREATE TABLE session_participants (
    id VARCHAR(50) PRIMARY KEY,

    participant_id VARCHAR(20),
    role VARCHAR(20),  -- Enum: ParticipantRole
    full_name VARCHAR(100),
    mobile_number VARCHAR(20),
    profile_picture_path VARCHAR(255),
    rating DOUBLE PRECISION,
    current_latitude DOUBLE PRECISION,
    current_longitude DOUBLE PRECISION,

    -- Unified preference fields
    bidding_enabled BOOLEAN,
    auto_accept BOOLEAN,
    preferred_fare NUMERIC(12, 2),
    preferred_fare_currency VARCHAR(10),
    trip_details_id VARCHAR(50),

    -- Audit fields
    created_by VARCHAR(25),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(25),
    updated_at TIMESTAMPTZ DEFAULT now()
);
