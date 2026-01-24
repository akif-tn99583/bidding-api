-- V16__alter_profile_picture_path_to_text.sql
-- Change profile_picture_path from VARCHAR(255) to TEXT to support longer URLs

ALTER TABLE session_participants
    ALTER COLUMN profile_picture_path TYPE TEXT;
