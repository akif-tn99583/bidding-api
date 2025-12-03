-- V13__add_stoppage_order_to_session_locations.sql

ALTER TABLE session_locations
    ADD COLUMN stoppage_order INTEGER;

-- Add index for better query performance when ordering stoppages
CREATE INDEX idx_session_locations_stoppage_order ON session_locations(trip_details_id, stoppage_order);
