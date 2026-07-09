CREATE TABLE admission_application (
    id BIGSERIAL PRIMARY KEY,
    application_number VARCHAR(30) NOT NULL UNIQUE,
    candidate_first_name VARCHAR(50) NOT NULL,
    candidate_last_name VARCHAR(50) NOT NULL,
    candidate_email VARCHAR(100) NOT NULL,
    candidate_phone VARCHAR(20),
    date_of_birth DATE,
    gender VARCHAR(10),
    nationality VARCHAR(50),
    previous_school VARCHAR(200),
    previous_degree VARCHAR(100),
    previous_gpa DOUBLE PRECISION,
    motivation_letter TEXT,
    documents_url VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'SUBMITTED',
    applied_filiere_id BIGINT,
    applied_year_id BIGINT,
    submitted_at TIMESTAMP,
    reviewed_at TIMESTAMP,
    reviewed_by BIGINT,
    decision VARCHAR(50),
    decision_notes TEXT,
    waiting_list_position INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,

    CONSTRAINT fk_admission_filiere FOREIGN KEY (applied_filiere_id) REFERENCES filiere(id),
    CONSTRAINT fk_admission_year FOREIGN KEY (applied_year_id) REFERENCES annee_universitaire(id),
    CONSTRAINT fk_admission_reviewed_by FOREIGN KEY (reviewed_by) REFERENCES users(id)
);

CREATE INDEX idx_admission_number ON admission_application(application_number);
CREATE INDEX idx_admission_email ON admission_application(candidate_email);
CREATE INDEX idx_admission_status ON admission_application(status);
CREATE INDEX idx_admission_filiere ON admission_application(applied_filiere_id);
