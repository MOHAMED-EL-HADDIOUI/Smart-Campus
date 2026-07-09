CREATE TABLE affectation_dept (
    id BIGSERIAL PRIMARY KEY,
    date_debut DATE NOT NULL,
    date_fin DATE,
    departement_id BIGINT NOT NULL,
    enseignant_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_affdept_departement FOREIGN KEY (departement_id) REFERENCES departement(id),
    CONSTRAINT fk_affdept_enseignant FOREIGN KEY (enseignant_id) REFERENCES enseignant(id)
);

CREATE TABLE coordination (
    id BIGSERIAL PRIMARY KEY,
    date_debut DATE NOT NULL,
    date_fin DATE,
    module_id BIGINT NOT NULL,
    enseignant_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_coord_module FOREIGN KEY (module_id) REFERENCES module(id),
    CONSTRAINT fk_coord_enseignant FOREIGN KEY (enseignant_id) REFERENCES enseignant(id)
);

CREATE TABLE affectation_enseignement (
    id BIGSERIAL PRIMARY KEY,
    date_debut DATE NOT NULL,
    date_fin DATE,
    activite_pedagogique_id BIGINT NOT NULL,
    enseignant_id BIGINT NOT NULL,
    annee_universitaire_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_affens_activite FOREIGN KEY (activite_pedagogique_id) REFERENCES activite_pedagogique(id),
    CONSTRAINT fk_affens_enseignant FOREIGN KEY (enseignant_id) REFERENCES enseignant(id),
    CONSTRAINT fk_affens_annee FOREIGN KEY (annee_universitaire_id) REFERENCES annee_universitaire(id)
);
