CREATE TABLE enseignant (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    dtype VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE enseignant_permanent (
    id BIGINT PRIMARY KEY,
    grade VARCHAR(50) NOT NULL,
    CONSTRAINT fk_enseignant_permanent FOREIGN KEY (id) REFERENCES enseignant(id)
);

CREATE TABLE enseignant_vacataire (
    id BIGINT PRIMARY KEY,
    code_cin VARCHAR(20) NOT NULL,
    CONSTRAINT fk_enseignant_vacataire FOREIGN KEY (id) REFERENCES enseignant(id)
);
