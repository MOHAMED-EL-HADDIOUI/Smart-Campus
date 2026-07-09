ALTER TABLE users ADD COLUMN enseignant_id BIGINT;
ALTER TABLE users ADD CONSTRAINT fk_users_enseignant FOREIGN KEY (enseignant_id) REFERENCES enseignant(id);
