-- Add search performance indexes

CREATE INDEX IF NOT EXISTS idx_departement_nom ON departement(nom);
CREATE INDEX IF NOT EXISTS idx_filiere_titre ON filiere(titre);
CREATE INDEX IF NOT EXISTS idx_module_titre ON module(titre);
CREATE INDEX IF NOT EXISTS idx_enseignant_nom ON enseignant(nom);
CREATE INDEX IF NOT EXISTS idx_enseignant_prenom ON enseignant(prenom);
CREATE INDEX IF NOT EXISTS idx_enseignant_email ON enseignant(email);
CREATE INDEX IF NOT EXISTS idx_accreditation_date_debut ON accreditation(date_debut);
CREATE INDEX IF NOT EXISTS idx_accreditation_date_fin ON accreditation(date_fin);
