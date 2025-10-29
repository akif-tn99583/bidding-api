-- V12__increase_number_plate_size.sql

ALTER TABLE session_participants
    ALTER COLUMN number_plate TYPE VARCHAR(255);