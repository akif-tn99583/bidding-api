-- V4__create_fare_details_table.sql

CREATE TABLE fare_details (
    id VARCHAR(50) PRIMARY KEY,

    actual_suggested_fare INT,
    suggested_fare INT,
    max_fare INT,
    min_fare INT,
    increase_steps VARCHAR(255),
    decrease_steps VARCHAR(255),
    currency VARCHAR(10),

    -- Audit fields
    created_by VARCHAR(25),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(25),
    updated_at TIMESTAMPTZ DEFAULT now()
);
