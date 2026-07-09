CREATE TABLE annee_universitaire (
    id BIGSERIAL PRIMARY KEY,
    libelle VARCHAR(50) NOT NULL,
    date_debut DATE NOT NULL,
    date_fin DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE periode_enseignement (
    id BIGSERIAL PRIMARY KEY,
    libelle VARCHAR(100) NOT NULL,
    date_debut DATE NOT NULL,
    date_fin DATE NOT NULL,
    annee_universitaire_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_periode_annee FOREIGN KEY (annee_universitaire_id) REFERENCES annee_universitaire(id)
);

CREATE TABLE reunion_annuelle (
    id BIGSERIAL PRIMARY KEY,
    date_reunion DATE NOT NULL,
    lieu VARCHAR(200),
    annee_universitaire_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reunion_annee FOREIGN KEY (annee_universitaire_id) REFERENCES annee_universitaire(id)
);

CREATE TABLE reunion_annuelle_participants (
    reunion_id BIGINT NOT NULL,
    enseignant_id BIGINT NOT NULL,
    PRIMARY KEY (reunion_id, enseignant_id),
    CONSTRAINT fk_rp_reunion FOREIGN KEY (reunion_id) REFERENCES reunion_annuelle(id),
    CONSTRAINT fk_rp_enseignant FOREIGN KEY (enseignant_id) REFERENCES enseignant(id)
);
