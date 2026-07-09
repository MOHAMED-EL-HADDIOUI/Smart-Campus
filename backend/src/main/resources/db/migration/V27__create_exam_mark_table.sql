CREATE TABLE exam_mark (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    marks_obtained DOUBLE PRECISION NOT NULL,
    grade_letter VARCHAR(5),
    is_passed BOOLEAN DEFAULT FALSE,
    graded_by BIGINT,
    graded_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,

    CONSTRAINT fk_mark_exam FOREIGN KEY (exam_id) REFERENCES exam(id),
    CONSTRAINT fk_mark_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT fk_mark_graded_by FOREIGN KEY (graded_by) REFERENCES users(id),
    CONSTRAINT uk_mark_exam_student UNIQUE (exam_id, student_id)
);

CREATE INDEX idx_mark_exam ON exam_mark(exam_id);
CREATE INDEX idx_mark_student ON exam_mark(student_id);
CREATE INDEX idx_mark_passed ON exam_mark(is_passed);
