-- V6__create_session_locations_table.sql

CREATE TABLE session_locations (
    id VARCHAR(50) PRIMARY KEY,

    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    address VARCHAR(255),
    category VARCHAR(50),
    source VARCHAR(50),
    accuracy VARCHAR(50),
    place_id VARCHAR(100),
    trip_details_id VARCHAR(50),

    -- Audit fields
    created_by VARCHAR(25),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(25),
    updated_at TIMESTAMPTZ DEFAULT now()
);
