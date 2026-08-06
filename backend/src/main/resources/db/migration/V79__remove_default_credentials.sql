-- =============================================
-- SECURITY: Remove default/seed credentials.
-- V9__seed_data.sql seeded users ('admin', 'head', 'coord') with a
-- publicly known BCrypt hash of the dev password 'admin123'. Those
-- accounts must not exist in any non-local environment. The rows are
-- removed by their known hash value so that any environment (local or
-- remote) that ran V9 is remediated on the next migration.
-- =============================================

DELETE FROM users WHERE password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy';

-- =============================================
-- SECURITY: Add forced-password-change flag so that any account
-- (re)created or restored by an administrator must rotate its
-- password before full access is granted.
-- =============================================
ALTER TABLE users ADD COLUMN IF NOT EXISTS password_change_required BOOLEAN NOT NULL DEFAULT FALSE;
