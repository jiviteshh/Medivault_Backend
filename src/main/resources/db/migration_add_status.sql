-- =========================================================
-- Migration: Add 'status' column to users table
-- Run this ONCE if DDL-auto=update doesn't handle it
-- =========================================================

-- Add the column if it doesn't already exist (safe to run)
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'APPROVED';

-- All existing patient accounts stay APPROVED (already set by DEFAULT)
-- All existing doctor accounts: set to APPROVED so they aren't locked out
-- (existing doctors were registered before the approval system existed)
UPDATE users SET status = 'APPROVED' WHERE role = 'ROLE_DOCTOR' AND status = 'APPROVED';

-- If you want all existing UNVERIFIED doctors to need re-approval, use this instead:
-- UPDATE users SET status = 'PENDING' WHERE role = 'ROLE_DOCTOR';
