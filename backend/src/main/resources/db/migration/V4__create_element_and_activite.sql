CREATE TABLE element_de_module (
    id BIGSERIAL PRIMARY KEY,
    titre VARCHAR(150) NOT NULL,
    module_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_element_module FOREIGN KEY (module_id) REFERENCES module(id)
);

CREATE TABLE activite_pedagogique (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    volume_horaire INTEGER NOT NULL,
    element_de_module_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_activite_element FOREIGN KEY (element_de_module_id) REFERENCES element_de_module(id)
);
