CREATE TABLE diplome (
    id BIGSERIAL PRIMARY KEY,
    annee_obtention INTEGER NOT NULL,
    type VARCHAR(50) NOT NULL,
    enseignant_vacataire_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_diplome_vacataire FOREIGN KEY (enseignant_vacataire_id) REFERENCES enseignant_vacataire(id)
);
