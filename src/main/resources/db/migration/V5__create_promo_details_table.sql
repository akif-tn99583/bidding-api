-- V5__create_promo_details_table.sql

CREATE TABLE promo_details (
    id VARCHAR(50) PRIMARY KEY,

    is_changed BOOLEAN,
    suggested_promo_camp_id INT,
    applied_promo_camp_id INT,

    -- Audit fields
    created_by VARCHAR(25),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(25),
    updated_at TIMESTAMPTZ DEFAULT now()
);
