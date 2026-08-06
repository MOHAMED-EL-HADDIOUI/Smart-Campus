-- V80: Close staging/production fresh-install parity gaps.
--
-- `ddl-auto: validate` (the default in application.yml) fails on a brand-new
-- database built only from Flyway migrations, because a number of migrations were
-- authored before the BaseEntity audit/soft-delete conventions
-- (created_at/updated_at/deleted/version) and, in a few places, before the entity
-- column types stabilized or before the tables existed at all. Dev DBs hide these
-- gaps because the `development` profile uses `ddl-auto: update`, which silently
-- adds/repairs columns; staging/prod use `validate`, so a fresh install crashed at
-- startup with SchemaValidation errors.
--
-- Everything in this file is idempotent (IF NOT EXISTS / column-type casts) so it
-- applies cleanly both to development DBs that already reached this state via
-- Hibernate `update` and to pristine staging/prod DBs. Where a column already
-- exists with a different type than the entity expects (NUMERIC vs FLOAT8), we
-- ALTER it to the entity type so validate passes; where a column only exists in
-- some DBs (created by Hibernate `update`), the missing one is added.
--
-- NOTE: Hibernate `validate` compares types by JDBC family only. It accepts
-- timestamp without/with time zone and varchar vs text differences, and it does
-- NOT enforce column nullability. So we only cover actual validate failures:
-- missing columns and NUMERIC->float mismatches.

-- ============================================================================
-- 1. Tables authored before the BaseEntity convention (missing updated_at /
--    deleted / version). Entities AIChat, Notification, PasswordResetToken all
--    extend BaseEntity. Added columns match what Hibernate `update` produced on
--    the dev DB (ground truth), with types that satisfy validate.
-- ============================================================================
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW();
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE password_reset_tokens ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW();
ALTER TABLE password_reset_tokens ADD COLUMN IF NOT EXISTS deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE password_reset_tokens ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

ALTER TABLE ai_chat ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW();
ALTER TABLE ai_chat ADD COLUMN IF NOT EXISTS deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE ai_chat ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

-- ai_conversations (V71) follows BaseEntity (@Version) but its CREATE was
-- missing the version column entirely (ai_copilot_templates used version_col).
ALTER TABLE ai_conversations ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

-- ============================================================================
-- 2. Billing tables (V69) that extend BaseEntity but were created without the
-- ============================================================================
-- soft-delete / version columns (only created_at/updated_at were present).
ALTER TABLE billing_invoices ADD COLUMN IF NOT EXISTS deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE billing_subscriptions ADD COLUMN IF NOT EXISTS deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE billing_payments ADD COLUMN IF NOT EXISTS deleted BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE billing_payments ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

-- BillingPlan entity expects a price_amount column (Double) that the V69 CREATE
-- left out (pricing was moved to billing_plan_prices).
ALTER TABLE billing_plans ADD COLUMN IF NOT EXISTS price_amount NUMERIC;

-- ============================================================================
-- 3. Cosmetic-success / plugin / rag / compliance tables missing `version` or
-- ============================================================================
-- legacy enum columns (entities extend BaseEntity).
ALTER TABLE cs_knowledge_articles ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE plugin_installations ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE rag_collections ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

-- ============================================================================
-- 4. Enseignant SINGLE_TABLE inheritance. The entity Enseignant uses
--    @Inheritance(SINGLE_TABLE) with @DiscriminatorColumn(dtype) and subtype
--    columns grade (EnseignantPermanent) / code_cin (EnseignantVacataire)
--    mapped onto the parent table. V5 created separate JOINED-style child
--    tables instead. Validate expects dtype/code_cin/grade on `enseignant`
--    itself; dtype already exists, code_cin/grade were missing.
--    (The V5 child tables are legacy; leave them untouched.)
-- ============================================================================
ALTER TABLE enseignant ADD COLUMN IF NOT EXISTS code_cin VARCHAR(20);
ALTER TABLE enseignant ADD COLUMN IF NOT EXISTS grade VARCHAR(50);

-- ============================================================================
-- 5. Missing tables: ApiKey uses @ElementCollection -> api_key_scopes join
--    table, and SecurityEvent -> security_events. Neither had a migration.
-- ============================================================================
CREATE TABLE IF NOT EXISTS api_key_scopes (
    api_key_id BIGINT NOT NULL REFERENCES api_keys(id),
    scope VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS security_events (
    id BIGSERIAL PRIMARY KEY,
    event_type VARCHAR(50) NOT NULL,
    details TEXT NOT NULL,
    ip_address VARCHAR(50),
    username VARCHAR(100),
    timestamp TIMESTAMP NOT NULL DEFAULT NOW(),
    severity VARCHAR(20) NOT NULL DEFAULT 'INFO'
);

-- ============================================================================
-- 6. NUMERIC -> DOUBLE PRECISION type mismatches. Entities declare these
--    columns as Doubles (=> FLOAT8); migrations created NUMERIC. validate
--    rejects the type-family mismatch on fresh installs.
-- ============================================================================
ALTER TABLE ai_execution_logs ALTER COLUMN cost TYPE FLOAT8;
ALTER TABLE ai_prompt_templates ALTER COLUMN avg_rating TYPE FLOAT8;
ALTER TABLE compliance_assessments ALTER COLUMN completion_percentage TYPE FLOAT8;
ALTER TABLE compliance_assessments ALTER COLUMN score TYPE FLOAT8;
ALTER TABLE plugins ALTER COLUMN rating TYPE FLOAT8;