CREATE TABLE accreditation (
    id BIGSERIAL PRIMARY KEY,
    date_debut DATE NOT NULL,
    date_fin DATE NOT NULL,
    filiere_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_accreditation_filiere FOREIGN KEY (filiere_id) REFERENCES filiere(id)
);

CREATE TABLE etape (
    id BIGSERIAL PRIMARY KEY,
    intitule VARCHAR(150) NOT NULL,
    abreviation VARCHAR(20),
    accreditation_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_etape_accreditation FOREIGN KEY (accreditation_id) REFERENCES accreditation(id)
);

CREATE TABLE module (
    id BIGSERIAL PRIMARY KEY,
    titre VARCHAR(150) NOT NULL,
    description TEXT,
    accreditation_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_module_accreditation FOREIGN KEY (accreditation_id) REFERENCES accreditation(id)
);
