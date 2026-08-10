-- =============================================
-- SECURITY: Remove default/seed credentials.
-- V9__seed_data.sql seeded users ('admin', 'head', 'coord') with a
-- publicly known BCrypt hash of the dev password 'admin123'. Those
-- accounts must not exist in any non-local environment. The rows are
-- removed by their known hash value so that any environment (local or
-- remote) that ran V9 is remediated on the next migration.
-- =============================================

-- nosemgrep: generic.secrets.security.detected-bcrypt-hash.detected-bcrypt-hash
-- The literal below is the published test vector for 'admin123'; it is used
-- strictly as a WHERE key to purge the V9-seeded dev accounts everywhere.
DELETE FROM users WHERE password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'; -- nosemgrep: generic.secrets.security.detected-bcrypt-hash.detected-bcrypt-hash

-- =============================================
-- SECURITY: Add forced-password-change flag so that any account
-- (re)created or restored by an administrator must rotate its
-- password before full access is granted.
-- =============================================
ALTER TABLE users ADD COLUMN IF NOT EXISTS password_change_required BOOLEAN NOT NULL DEFAULT FALSE;
