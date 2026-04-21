-- Migration: Add Access Duration Control Fields
-- Date: 2025-01-15
-- Purpose: Enable patient-controlled time-bound access for medical records

-- Add columns to access_requests table
ALTER TABLE access_requests ADD COLUMN (
    access_duration_hours INT DEFAULT 24 COMMENT 'Duration of access in hours selected by patient',
    approved_at TIMESTAMP NULL COMMENT 'Timestamp when patient approved the access'
);

-- Add index for faster queries on approved_at
CREATE INDEX idx_access_approved_at ON access_requests(approved_at);

-- Verify migration
DESCRIBE access_requests;
-- Expected output should show the two new columns
