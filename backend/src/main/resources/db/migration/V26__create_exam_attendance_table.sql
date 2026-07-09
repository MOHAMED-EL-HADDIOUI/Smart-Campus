CREATE TABLE exam_attendance (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PRESENT',
    arrival_time TIMESTAMP,
    remarks TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,

    CONSTRAINT fk_attendance_exam FOREIGN KEY (exam_id) REFERENCES exam(id),
    CONSTRAINT fk_attendance_student FOREIGN KEY (student_id) REFERENCES students(id),
    CONSTRAINT uk_attendance_exam_student UNIQUE (exam_id, student_id)
);

CREATE INDEX idx_attendance_exam ON exam_attendance(exam_id);
CREATE INDEX idx_attendance_student ON exam_attendance(student_id);
CREATE INDEX idx_attendance_status ON exam_attendance(status);
