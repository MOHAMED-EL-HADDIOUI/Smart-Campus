-- V69: Create Billing Platform tables
-- EPIC 2: Billing Platform

-- Subscription Plans (enhanced version)
CREATE TABLE IF NOT EXISTS billing_plans (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    is_active BOOLEAN DEFAULT true,
    is_custom BOOLEAN DEFAULT false,
    trial_days INTEGER DEFAULT 14,
    features JSONB DEFAULT '{}',
    limits JSONB DEFAULT '{}',
    stripe_price_monthly_id VARCHAR(100),
    stripe_price_yearly_id VARCHAR(100),
    stripe_product_id VARCHAR(100),
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT false,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_billing_plans_slug ON billing_plans(slug);
CREATE INDEX idx_billing_plans_active ON billing_plans(is_active);

-- Plan Prices
CREATE TABLE IF NOT EXISTS billing_plan_prices (
    id BIGSERIAL PRIMARY KEY,
    plan_id BIGINT NOT NULL REFERENCES billing_plans(id),
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    amount_monthly DECIMAL(10,2) NOT NULL,
    amount_yearly DECIMAL(10,2) NOT NULL,
    stripe_price_monthly_id VARCHAR(100),
    stripe_price_yearly_id VARCHAR(100),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_plan_prices_plan ON billing_plan_prices(plan_id);

-- Subscriptions
CREATE TABLE IF NOT EXISTS billing_subscriptions (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    plan_id BIGINT NOT NULL REFERENCES billing_plans(id),
    status VARCHAR(20) NOT NULL DEFAULT 'trialing',
    billing_cycle VARCHAR(20) NOT NULL DEFAULT 'monthly',
    quantity INTEGER DEFAULT 1,
    trial_start TIMESTAMP,
    trial_end TIMESTAMP,
    current_period_start TIMESTAMP,
    current_period_end TIMESTAMP,
    cancel_at TIMESTAMP,
    canceled_at TIMESTAMP,
    ended_at TIMESTAMP,
    stripe_subscription_id VARCHAR(100),
    stripe_customer_id VARCHAR(100),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_bill_subscriptions_org ON billing_subscriptions(organization_id);
CREATE INDEX idx_bill_subscriptions_status ON billing_subscriptions(status);
CREATE INDEX idx_bill_subscriptions_stripe ON billing_subscriptions(stripe_subscription_id);
CREATE INDEX idx_subscriptions_period_end ON billing_subscriptions(current_period_end);

-- Invoices
CREATE TABLE IF NOT EXISTS billing_invoices (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    subscription_id BIGINT REFERENCES billing_subscriptions(id),
    invoice_number VARCHAR(50) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'draft',
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    subtotal DECIMAL(10,2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
    total DECIMAL(10,2) NOT NULL DEFAULT 0,
    amount_paid DECIMAL(10,2) NOT NULL DEFAULT 0,
    amount_due DECIMAL(10,2) NOT NULL DEFAULT 0,
    billing_reason VARCHAR(50),
    period_start TIMESTAMP,
    period_end TIMESTAMP,
    due_date DATE,
    paid_at TIMESTAMP,
    stripe_invoice_id VARCHAR(100),
    stripe_payment_intent_id VARCHAR(100),
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_invoices_org ON billing_invoices(organization_id);
CREATE INDEX idx_invoices_status ON billing_invoices(status);
CREATE INDEX idx_invoices_stripe ON billing_invoices(stripe_invoice_id);
CREATE INDEX idx_invoices_due_date ON billing_invoices(due_date);

-- Invoice Items
CREATE TABLE IF NOT EXISTS billing_invoice_items (
    id BIGSERIAL PRIMARY KEY,
    invoice_id BIGINT NOT NULL REFERENCES billing_invoices(id),
    description VARCHAR(500) NOT NULL,
    quantity INTEGER DEFAULT 1,
    unit_price DECIMAL(10,2) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    period_start TIMESTAMP,
    period_end TIMESTAMP,
    proration BOOLEAN DEFAULT false,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_invoice_items_invoice ON billing_invoice_items(invoice_id);

-- Payments
CREATE TABLE IF NOT EXISTS billing_payments (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    invoice_id BIGINT REFERENCES billing_invoices(id),
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    payment_method VARCHAR(50),
    stripe_payment_id VARCHAR(100),
    stripe_charge_id VARCHAR(100),
    failure_code VARCHAR(100),
    failure_message TEXT,
    refunded_amount DECIMAL(10,2) DEFAULT 0,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_payments_org ON billing_payments(organization_id);
CREATE INDEX idx_payments_invoice ON billing_payments(invoice_id);
CREATE INDEX idx_payments_status ON billing_payments(status);
CREATE INDEX idx_payments_stripe ON billing_payments(stripe_payment_id);

-- Payment Methods
CREATE TABLE IF NOT EXISTS billing_payment_methods (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    type VARCHAR(50) NOT NULL DEFAULT 'card',
    brand VARCHAR(50),
    last4 VARCHAR(4),
    exp_month INTEGER,
    exp_year INTEGER,
    is_default BOOLEAN DEFAULT false,
    stripe_payment_method_id VARCHAR(100),
    billing_details JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_payment_methods_org ON billing_payment_methods(organization_id);
CREATE INDEX idx_payment_methods_default ON billing_payment_methods(organization_id, is_default);

-- Usage Records
CREATE TABLE IF NOT EXISTS billing_usage_records (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    subscription_id BIGINT REFERENCES billing_subscriptions(id),
    metric VARCHAR(100) NOT NULL,
    quantity BIGINT NOT NULL DEFAULT 0,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_usage_records_org ON billing_usage_records(organization_id);
CREATE INDEX idx_usage_records_metric ON billing_usage_records(metric);
CREATE INDEX idx_usage_records_timestamp ON billing_usage_records(timestamp);

-- Usage Aggregations (daily rollups)
CREATE TABLE IF NOT EXISTS billing_usage_aggregations (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    subscription_id BIGINT REFERENCES billing_subscriptions(id),
    metric VARCHAR(100) NOT NULL,
    date DATE NOT NULL,
    total_quantity BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(organization_id, metric, date)
);

CREATE INDEX idx_usage_agg_org_date ON billing_usage_aggregations(organization_id, date);

-- Coupons
CREATE TABLE IF NOT EXISTS billing_coupons (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    type VARCHAR(20) NOT NULL DEFAULT 'percentage',
    value DECIMAL(10,2) NOT NULL,
    max_uses INTEGER,
    used_count INTEGER DEFAULT 0,
    valid_from TIMESTAMP NOT NULL,
    valid_until TIMESTAMP,
    applies_to JSONB DEFAULT '{}',
    is_active BOOLEAN DEFAULT true,
    stripe_coupon_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_coupons_code ON billing_coupons(code);
CREATE INDEX idx_coupons_active ON billing_coupons(is_active);

-- Coupon Assignments
CREATE TABLE IF NOT EXISTS billing_coupon_assignments (
    id BIGSERIAL PRIMARY KEY,
    coupon_id BIGINT NOT NULL REFERENCES billing_coupons(id),
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(coupon_id, organization_id)
);

-- Credit Balances
CREATE TABLE IF NOT EXISTS billing_credit_balances (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    amount DECIMAL(10,2) NOT NULL DEFAULT 0,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    description VARCHAR(500),
    expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_credits_org ON billing_credit_balances(organization_id);

-- Tax Rates
CREATE TABLE IF NOT EXISTS billing_tax_rates (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    rate DECIMAL(5,4) NOT NULL,
    country VARCHAR(2),
    state VARCHAR(10),
    postal_code VARCHAR(20),
    is_active BOOLEAN DEFAULT true,
    stripe_tax_rate_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Billing Events (audit log)
CREATE TABLE IF NOT EXISTS billing_events (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT REFERENCES organizations(id),
    event_type VARCHAR(100) NOT NULL,
    resource_type VARCHAR(50),
    resource_id VARCHAR(100),
    stripe_event_id VARCHAR(100),
    payload JSONB,
    processed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_billing_events_org ON billing_events(organization_id);
CREATE INDEX idx_billing_events_type ON billing_events(event_type);
CREATE INDEX idx_billing_events_stripe ON billing_events(stripe_event_id);

-- Subscription Status State Machine:
-- trialing -> active -> past_due -> canceled
--                 \-> incomplete -> active
--                 \-> unpaid -> past_due
-- trialng -> canceled (if trial expires)
