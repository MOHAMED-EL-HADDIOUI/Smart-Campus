CREATE TABLE students (
    id BIGSERIAL PRIMARY KEY,
    student_code VARCHAR(20) UNIQUE NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    date_of_birth DATE,
    gender VARCHAR(10),
    nationality VARCHAR(50),
    phone VARCHAR(20),
    address TEXT,
    city VARCHAR(100),
    country VARCHAR(50),
    photo_url VARCHAR(500),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    enrollment_date DATE,
    graduation_date DATE,
    current_level VARCHAR(10),
    gpa DOUBLE PRECISION DEFAULT 0.0,
    ects_credits INTEGER DEFAULT 0,
    filiere_id BIGINT,
    user_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_student_filiere FOREIGN KEY (filiere_id) REFERENCES filiere(id),
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES users(id)
);
CREATE INDEX idx_student_code ON students(student_code);
CREATE INDEX idx_student_email ON students(email);
CREATE INDEX idx_student_filiere ON students(filiere_id);
CREATE INDEX idx_student_status ON students(status);
