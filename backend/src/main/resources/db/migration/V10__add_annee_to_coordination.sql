-- Add annee_universitaire_id to coordination table
ALTER TABLE coordination ADD COLUMN annee_universitaire_id BIGINT;
ALTER TABLE coordination ADD CONSTRAINT fk_coord_annee FOREIGN KEY (annee_universitaire_id) REFERENCES annee_universitaire(id);

-- Update existing coordinations with annee_universitaire_id based on date ranges
UPDATE coordination c
SET annee_universitaire_id = (
    SELECT au.id FROM annee_universitaire au
    WHERE c.date_debut >= au.date_debut AND c.date_debut <= au.date_fin
    LIMIT 1
);

-- Make the column NOT NULL after data migration
ALTER TABLE coordination ALTER COLUMN annee_universitaire_id SET NOT NULL;
