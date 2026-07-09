CREATE TABLE exam_session (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UPCOMING',
    annee_universitaire_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,

    CONSTRAINT fk_exam_session_annee FOREIGN KEY (annee_universitaire_id) REFERENCES annee_universitaire(id)
);

CREATE INDEX idx_exam_session_status ON exam_session(status);
CREATE INDEX idx_exam_session_annee ON exam_session(annee_universitaire_id);
CREATE INDEX idx_exam_session_dates ON exam_session(start_date, end_date);
