CREATE TABLE classroom (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    capacity INTEGER NOT NULL,
    building VARCHAR(100),
    floor VARCHAR(10),
    has_projector BOOLEAN DEFAULT FALSE,
    has_whiteboard BOOLEAN DEFAULT FALSE,
    type VARCHAR(20) NOT NULL DEFAULT 'LECTURE_HALL',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_classroom_type ON classroom(type);
CREATE INDEX idx_classroom_building ON classroom(building);
CREATE INDEX idx_classroom_capacity ON classroom(capacity);
