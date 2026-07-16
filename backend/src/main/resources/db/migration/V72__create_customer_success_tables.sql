-- V72: Create Customer Success tables
-- EPIC 8: Customer Success Platform

-- Onboarding workflows
CREATE TABLE IF NOT EXISTS cs_onboarding (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    status VARCHAR(20) NOT NULL DEFAULT 'registered',
    current_step INTEGER DEFAULT 0,
    total_steps INTEGER DEFAULT 8,
    checklist JSONB DEFAULT '{}',
    institution_profile JSONB DEFAULT '{}',
    academic_config JSONB DEFAULT '{}',
    completed_at TIMESTAMP,
    assigned_to BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cs_onboarding_org ON cs_onboarding(organization_id);
CREATE INDEX idx_cs_onboarding_status ON cs_onboarding(status);

-- Customer health scores
CREATE TABLE IF NOT EXISTS cs_health_scores (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    health_score INTEGER DEFAULT 50,
    risk_level VARCHAR(20) DEFAULT 'medium',
    technical_score INTEGER DEFAULT 50,
    product_score INTEGER DEFAULT 50,
    business_score INTEGER DEFAULT 50,
    signals JSONB DEFAULT '{}',
    recommendations JSONB DEFAULT '[]',
    calculated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(organization_id)
);

CREATE INDEX idx_cs_health_org ON cs_health_scores(organization_id);

-- Support tickets
CREATE TABLE IF NOT EXISTS cs_tickets (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    ticket_number VARCHAR(20) NOT NULL UNIQUE,
    subject VARCHAR(500) NOT NULL,
    description TEXT,
    category VARCHAR(50) NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'medium',
    status VARCHAR(20) NOT NULL DEFAULT 'open',
    assigned_to BIGINT,
    created_by BIGINT,
    sla_due_at TIMESTAMP,
    first_response_at TIMESTAMP,
    resolved_at TIMESTAMP,
    satisfaction_rating INTEGER,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cs_tickets_org ON cs_tickets(organization_id);
CREATE INDEX idx_cs_tickets_status ON cs_tickets(status);
CREATE INDEX idx_cs_tickets_priority ON cs_tickets(priority);
CREATE INDEX idx_cs_tickets_assigned ON cs_tickets(assigned_to);

-- Ticket comments
CREATE TABLE IF NOT EXISTS cs_ticket_comments (
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT NOT NULL REFERENCES cs_tickets(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    is_internal BOOLEAN DEFAULT false,
    attachments JSONB DEFAULT '[]',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cs_comments_ticket ON cs_ticket_comments(ticket_id);

-- Knowledge base articles
CREATE TABLE IF NOT EXISTS cs_knowledge_articles (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    slug VARCHAR(200) NOT NULL UNIQUE,
    content TEXT NOT NULL,
    category_id BIGINT,
    tags TEXT[] DEFAULT ARRAY[]::TEXT[],
    language VARCHAR(10) DEFAULT 'en',
    status VARCHAR(20) DEFAULT 'draft',
    view_count INTEGER DEFAULT 0,
    helpful_count INTEGER DEFAULT 0,
    not_helpful_count INTEGER DEFAULT 0,
    author_id BIGINT,
    published_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT false
);

CREATE INDEX idx_cs_articles_slug ON cs_knowledge_articles(slug);
CREATE INDEX idx_cs_articles_category ON cs_knowledge_articles(category_id);
CREATE INDEX idx_cs_articles_tags ON cs_knowledge_articles USING GIN(tags);

-- Knowledge base categories
CREATE TABLE IF NOT EXISTS cs_knowledge_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    slug VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    parent_id BIGINT REFERENCES cs_knowledge_categories(id),
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Training courses
CREATE TABLE IF NOT EXISTS cs_training_courses (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    role VARCHAR(50) NOT NULL,
    duration_minutes INTEGER DEFAULT 0,
    modules JSONB DEFAULT '[]',
    is_required BOOLEAN DEFAULT false,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Training enrollments
CREATE TABLE IF NOT EXISTS cs_training_enrollments (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL REFERENCES cs_training_courses(id),
    status VARCHAR(20) DEFAULT 'enrolled',
    progress INTEGER DEFAULT 0,
    completed_at TIMESTAMP,
    certification_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, course_id)
);

CREATE INDEX idx_cs_enrollments_org ON cs_training_enrollments(organization_id);
CREATE INDEX idx_cs_enrollments_user ON cs_training_enrollments(user_id);

-- Customer announcements
CREATE TABLE IF NOT EXISTS cs_announcements (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    content TEXT NOT NULL,
    type VARCHAR(50) NOT NULL,
    target_audience VARCHAR(50) DEFAULT 'all',
    target_organizations BIGINT[],
    target_tiers TEXT[],
    is_published BOOLEAN DEFAULT false,
    published_at TIMESTAMP,
    expires_at TIMESTAMP,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Customer feedback
CREATE TABLE IF NOT EXISTS cs_feedback (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    user_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(500),
    content TEXT NOT NULL,
    category VARCHAR(50),
    priority VARCHAR(20) DEFAULT 'medium',
    status VARCHAR(20) DEFAULT 'new',
    votes INTEGER DEFAULT 0,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cs_feedback_org ON cs_feedback(organization_id);
CREATE INDEX idx_cs_feedback_type ON cs_feedback(type);
CREATE INDEX idx_cs_feedback_status ON cs_feedback(status);

-- NPS surveys
CREATE TABLE IF NOT EXISTS cs_nps_surveys (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL REFERENCES organizations(id),
    user_id BIGINT NOT NULL,
    score INTEGER NOT NULL,
    feedback TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cs_nps_org ON cs_nps_surveys(organization_id);

-- Customer activity log
CREATE TABLE IF NOT EXISTS cs_activity_log (
    id BIGSERIAL PRIMARY KEY,
    organization_id BIGINT NOT NULL,
    user_id BIGINT,
    activity_type VARCHAR(50) NOT NULL,
    entity_type VARCHAR(50),
    entity_id BIGINT,
    details JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cs_activity_org ON cs_activity_log(organization_id);
CREATE INDEX idx_cs_activity_created ON cs_activity_log(created_at);
