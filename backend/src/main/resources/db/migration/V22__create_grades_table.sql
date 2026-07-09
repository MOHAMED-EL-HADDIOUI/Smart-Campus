CREATE TABLE grade (
    id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL,
    element_de_module_id BIGINT NOT NULL,
    activite_pedagogique_id BIGINT,
    semester INT,
    continuous_assessment DOUBLE PRECISION DEFAULT 0.0,
    assignment DOUBLE PRECISION DEFAULT 0.0,
    project DOUBLE PRECISION DEFAULT 0.0,
    practical_work DOUBLE PRECISION DEFAULT 0.0,
    final_exam DOUBLE PRECISION DEFAULT 0.0,
    overall_grade DOUBLE PRECISION DEFAULT 0.0,
    grade_letter VARCHAR(5),
    ects_credits INT DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    validated_by BIGINT,
    validated_at TIMESTAMP,
    comments TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,

    CONSTRAINT fk_grade_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_grade_element FOREIGN KEY (element_de_module_id) REFERENCES element_de_module(id),
    CONSTRAINT fk_grade_activite FOREIGN KEY (activite_pedagogique_id) REFERENCES activite_pedagogique(id),
    CONSTRAINT fk_grade_validated_by FOREIGN KEY (validated_by) REFERENCES users(id)
);

CREATE INDEX idx_grade_student ON grade(student_id);
CREATE INDEX idx_grade_element ON grade(element_de_module_id);
CREATE INDEX idx_grade_semester ON grade(semester);
CREATE INDEX idx_grade_status ON grade(status);
CREATE INDEX idx_grade_student_semester ON grade(student_id, semester);
