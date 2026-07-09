-- SmartCampus Database Initialization Script
-- This script runs when the PostgreSQL container starts for the first time

-- Create extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- Create indexes for full-text search
CREATE INDEX IF NOT EXISTS idx_student_name_trgm ON students USING gin (first_name gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_student_email_trgm ON students USING gin (email gin_trgm_ops);
