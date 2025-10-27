-- V11__add_driver_and_vehicle_metadata_to_session_participants.sql

ALTER TABLE session_participants
    ADD COLUMN total_ride VARCHAR(50),
    ADD COLUMN service_type VARCHAR(50),
    ADD COLUMN service_option VARCHAR(50),
    ADD COLUMN name VARCHAR(100),
    ADD COLUMN model VARCHAR(100),
    ADD COLUMN brand VARCHAR(100),
    ADD COLUMN year INTEGER,
    ADD COLUMN color VARCHAR(50),
    ADD COLUMN number_plate VARCHAR(20);
