-- V6__create_service_details_table.sql

CREATE TABLE service_details (
    id VARCHAR(50) PRIMARY KEY,

    service_type VARCHAR(50),
    service_option VARCHAR(50),
    booking_type VARCHAR(50),
    service_category VARCHAR(50),
    trip_type VARCHAR(50),
    schedule_type VARCHAR(50),

    -- Audit fields
    created_by VARCHAR(25),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(25),
    updated_at TIMESTAMPTZ DEFAULT now()
);
