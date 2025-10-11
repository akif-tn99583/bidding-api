-- V9__create_trip_details_table.sql

CREATE TABLE trip_details (
    id VARCHAR(50) PRIMARY KEY,

    trip_id VARCHAR(50),
    client_trip_request_id VARCHAR(50),
    trip_search_id VARCHAR(50),
    batch_number VARCHAR(50),
    request_id VARCHAR(50),
    search_id VARCHAR(50),
    seat_capacity VARCHAR(10),
    display_name VARCHAR(100),
    description VARCHAR(255),
    tags VARCHAR(255),

    -- One-to-One relationships
    bidding_config_id VARCHAR(50),
    service_details_id VARCHAR(50),
    fare_details_id VARCHAR(50),
    promo_details_id VARCHAR(50),
    source_location_id VARCHAR(50),
    pickup_location_id VARCHAR(50),
    drop_location_id VARCHAR(50),
    destination_location_id VARCHAR(50),
    user_participant_id VARCHAR(50),

    -- Audit fields from AuditableEntity
    created_by VARCHAR(25),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by VARCHAR(25),
    updated_at TIMESTAMPTZ DEFAULT now(),

    -- Foreign key constraints
    CONSTRAINT fk_bidding_config FOREIGN KEY (bidding_config_id) REFERENCES bidding_config(id),
    CONSTRAINT fk_service_details FOREIGN KEY (service_details_id) REFERENCES service_details(id),
    CONSTRAINT fk_fare_details FOREIGN KEY (fare_details_id) REFERENCES fare_details(id),
    CONSTRAINT fk_promo_details FOREIGN KEY (promo_details_id) REFERENCES promo_details(id),
    CONSTRAINT fk_source_location FOREIGN KEY (source_location_id) REFERENCES session_locations(id),
    CONSTRAINT fk_pickup_location FOREIGN KEY (pickup_location_id) REFERENCES session_locations(id),
    CONSTRAINT fk_drop_location FOREIGN KEY (drop_location_id) REFERENCES session_locations(id),
    CONSTRAINT fk_destination_location FOREIGN KEY (destination_location_id) REFERENCES session_locations(id),
    CONSTRAINT fk_user_participant FOREIGN KEY (user_participant_id) REFERENCES session_participants(id)
);

-- Indexes
CREATE INDEX idx_trip_details_trip_id ON trip_details(trip_id);
CREATE INDEX idx_trip_details_client_trip_request_id ON trip_details(client_trip_request_id);
CREATE INDEX idx_trip_details_trip_search_id ON trip_details(trip_search_id);
CREATE INDEX idx_trip_details_created_at ON trip_details(created_at);
