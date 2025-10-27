-- V10__add_distance_and_time_fields_to_bid_offers.sql

ALTER TABLE bid_offers
    ADD COLUMN distance_to_pick_up DOUBLE PRECISION,
    ADD COLUMN time_to_pick_up INTEGER,
    ADD COLUMN pick_up_to_drop_off_distance DOUBLE PRECISION,
    ADD COLUMN pick_up_to_drop_off_time INTEGER;

