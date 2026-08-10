-- =============================================
-- WARNING: DEV/SEED ONLY
-- This migration seeds default users with the password 'admin123'.
-- These accounts are FOR DEVELOPMENT AND TESTING ONLY.
-- They MUST be removed or have their passwords changed before
-- deploying to any production or staging environment.
-- The BCrypt hashes below are intentional and should NOT be
-- regenerated -- they match the dev-only password 'admin123'.
-- =============================================

-- =============================================
-- USERS (passwords are BCrypt hashes of 'admin123' — dev only)
-- =============================================
INSERT INTO users (username, password, email, first_name, last_name, role, enabled) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin@univ.ma', 'Mohammed', 'Alami', 'ADMIN', true), -- nosemgrep: generic.secrets.security.detected-bcrypt-hash.detected-bcrypt-hash
('head', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'head@univ.ma', 'Fatima', 'Benali', 'HEAD_OF_DEPARTMENT', true), -- nosemgrep: generic.secrets.security.detected-bcrypt-hash.detected-bcrypt-hash
('coord', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'coord@univ.ma', 'Youssef', 'El Fassi', 'COORDINATOR', true); -- nosemgrep: generic.secrets.security.detected-bcrypt-hash.detected-bcrypt-hash

-- =============================================
-- DEPARTEMENTS
-- =============================================
INSERT INTO departement (nom) VALUES
('Informatique'),
('Mathematiques'),
('Physique');

-- =============================================
-- FILIERES
-- =============================================
INSERT INTO filiere (titre, departement_id) VALUES
('Licence Informatique', 1),
('Master Informatique - Systemes d''Information', 1),
('Licence Mathematiques', 2),
('Licence Physique', 3),
('Master Mathematiques Appliquees', 2);

-- =============================================
-- ACCREDITATIONS
-- =============================================
INSERT INTO accreditation (date_debut, date_fin, filiere_id) VALUES
('2021-09-01', '2024-08-31', 1),
('2022-09-01', '2025-08-31', 2),
('2020-09-01', '2023-08-31', 3),
('2021-09-01', '2024-08-31', 4),
('2023-09-01', '2026-08-31', 5),
('2022-09-01', '2025-08-31', 1);

-- =============================================
-- ETAPES
-- =============================================
INSERT INTO etape (intitule, abreviation, accreditation_id) VALUES
('Premiere Annee Licence', 'L1', 1),
('Deuxieme Annee Licence', 'L2', 1),
('Troisieme Annee Licence', 'L3', 1),
('Premiere Annee Master', 'M1', 2),
('Deuxieme Annee Master', 'M2', 2),
('Premiere Annee Licence', 'L1', 3),
('Deuxieme Annee Licence', 'L2', 3),
('Troisieme Annee Licence', 'L3', 3),
('Premiere Annee Licence', 'L1', 4),
('Deuxieme Annee Licence', 'L2', 4),
('Premiere Annee Master', 'M1', 5),
('Deuxieme Annee Master', 'M2', 5);

-- =============================================
-- MODULES
-- =============================================
INSERT INTO module (titre, description, accreditation_id) VALUES
('Algorithmique et Programmation', 'Introduction aux algorithmes et au langage C/Java', 1),
('Bases de Donnees', 'Modeles de donnees, SQL, conception', 1),
('Reseaux Informatiques', 'Modele OSI, TCP/IP, administration reseaux', 1),
('Programmation Web', 'HTML, CSS, JavaScript, frameworks modernes', 2),
('Intelligence Artificielle', 'Machine Learning, Deep Learning, traitement du langage', 2),
('Algebre Lineaire', 'Vecteurs, espaces vectoriels, matrices', 3),
('Analyse Mathematique', 'Limites, derivees, integrales', 3),
('Geometrie', 'Geometrie euclidienne et analytique', 3),
('Mecanique', 'Cinematique, dynamique, energies', 4),
('Thermodynamique', 'Lois de la thermodynamique, entropie', 4),
('Optique', 'Optique geometrique et ondulatoire', 4),
('Probabilites et Statistiques', 'Theorie des probabilites, inference statistique', 5),
('Equations Differentielles', 'EDO et EDP classiques', 5),
('Topologie', 'Espaces topologiques, continuite', 5),
('Modelisation Mathematique', 'Modelisation de problemes physiques et industriels', 5);

-- =============================================
-- ELEMENTS DE MODULE
-- =============================================
INSERT INTO element_de_module (titre, module_id) VALUES
('Introduction a C', 1),
('Structures de donnees', 1),
('Notion de complexite', 1),
('Modele relationnel', 2),
('Langage SQL', 2),
('Merise et UML', 2),
('Couche physique', 3),
('Protocoles TCP/IP', 3),
('Front-end : HTML/CSS/JS', 4),
('Back-end : Node.js/Spring', 4),
('Bases du Machine Learning', 5),
('Reseaux de neurones', 5),
('Vecteurs et espaces', 6),
('Matrices et determinants', 6),
('Limites et continuite', 7),
('Derivation et integration', 7),
('Geometrie dans l''espace', 8),
('Droites et plans', 8),
('Cinematique du point', 9),
('Dynamique des systemes', 9),
('Lois de la thermodynamique', 10),
('Machines thermiques', 10),
('Optique geometrique', 11),
('Interference et diffraction', 11),
('Lois de probabilites', 12),
('Variable aleatoire continue', 12),
('Statistique descriptive', 13),
('Inference et estimation', 13),
('EDO du premier ordre', 14),
('Systèmes differentiels lineaires', 14),
('Espaces topologiques', 15),
('Applications continues', 15);

-- =============================================
-- ACTIVITES PEDAGOGIQUES
-- =============================================
INSERT INTO activite_pedagogique (type, volume_horaire, element_de_module_id) VALUES
('Cours', 30, 1),
('TP', 15, 1),
('Cours', 24, 2),
('TD', 12, 2),
('Cours', 24, 3),
('TP', 12, 3),
('Cours', 30, 4),
('TP', 20, 4),
('Cours', 30, 5),
('TP', 30, 5),
('Cours', 24, 6),
('TD', 12, 6),
('Cours', 24, 7),
('TD', 12, 7),
('Cours', 24, 8),
('TP', 12, 8),
('Cours', 24, 9),
('TP', 24, 9),
('Cours', 24, 10),
('TP', 24, 10),
('Cours', 30, 11),
('TD', 15, 11),
('Cours', 30, 12),
('TP', 20, 12),
('Cours', 30, 13),
('TD', 15, 13),
('Cours', 24, 14),
('TD', 12, 14),
('Cours', 30, 15),
('TD', 15, 15),
('Cours', 30, 16),
('TP', 15, 16),
('Cours', 24, 17),
('TD', 12, 17),
('Cours', 24, 18),
('TD', 12, 18),
('Cours', 30, 19),
('TP', 15, 19),
('Cours', 30, 20),
('TD', 15, 20),
('Cours', 24, 21),
('TP', 12, 21),
('Cours', 24, 22),
('TP', 12, 22),
('Cours', 30, 23),
('TD', 15, 23),
('Cours', 30, 24),
('TP', 15, 24),
('Cours', 30, 25),
('TD', 15, 25),
('Cours', 30, 26),
('TP', 15, 26),
('Cours', 24, 27),
('TD', 12, 27),
('Cours', 24, 28),
('TP', 12, 28),
('Cours', 30, 29),
('TD', 15, 29),
('Cours', 30, 30),
('TP', 15, 30),
('Cours', 30, 31),
('TD', 15, 31),
('Cours', 30, 32),
('TP', 15, 32);

-- =============================================
-- ENSEIGNANTS (5 permanents + 5 vacataires)
-- =============================================
INSERT INTO enseignant (nom, prenom, email, dtype) VALUES
('Alami', 'Mohammed', 'alami@univ.ma', 'PERMANENT'),
('Benali', 'Fatima', 'benali@univ.ma', 'PERMANENT'),
('Chakir', 'Hassan', 'chakir@univ.ma', 'PERMANENT'),
('El Fassi', 'Youssef', 'elfassi@univ.ma', 'PERMANENT'),
('Idrissi', 'Amina', 'idrissi@univ.ma', 'PERMANENT'),
('Bennani', 'Omar', 'bennani@ext.ma', 'VACATAIRE'),
('Tazi', 'Sara', 'tazi@ext.ma', 'VACATAIRE'),
('Mouline', 'Rachid', 'mouline@ext.ma', 'VACATAIRE'),
('Filali', 'Nadia', 'filali@ext.ma', 'VACATAIRE'),
('Hamdi', 'Khalid', 'hamdi@ext.ma', 'VACATAIRE');

-- =============================================
-- ENSEIGNANTS PERMANENTS (grade)
-- =============================================
INSERT INTO enseignant_permanent (id, grade) VALUES
(1, 'PROFESSEUR'),
(2, 'PROFESSEUR'),
(3, 'MAITRE_DE_CONFERENCES'),
(4, 'MAITRE_DE_CONFERENCES'),
(5, 'CHARGE_DE_COURS');

-- =============================================
-- ENSEIGNANTS VACATAIRES (code_cin)
-- =============================================
INSERT INTO enseignant_vacataire (id, code_cin) VALUES
(6, 'BK123456'),
(7, 'TZ789012'),
(8, 'ML345678'),
(9, 'FL901234'),
(10, 'HD567890');

-- =============================================
-- DIPLOMES (pour les vacataires)
-- =============================================
INSERT INTO diplome (annee_obtention, type, enseignant_vacataire_id) VALUES
(2018, 'Doctorat', 6),
(2020, 'Master', 6),
(2019, 'Doctorat', 7),
(2021, 'Master', 8),
(2017, 'Doctorat', 9),
(2022, 'Master', 9),
(2018, 'Doctorat', 10),
(2015, 'Doctorat', 6),
(2020, 'Master', 7),
(2023, 'Licence', 8),
(2019, 'Master', 10),
(2021, 'Doctorat', 7),
(2016, 'Doctorat', 9),
(2022, 'Master', 6),
(2020, 'Master', 10);

-- =============================================
-- ANNEES UNIVERSITAIRES
-- =============================================
INSERT INTO annee_universitaire (libelle, date_debut, date_fin) VALUES
('2024-2025', '2024-09-01', '2025-06-30'),
('2023-2024', '2023-09-01', '2024-06-30');

-- =============================================
-- PERIODES D'ENSEIGNEMENT
-- =============================================
INSERT INTO periode_enseignement (libelle, date_debut, date_fin, annee_universitaire_id) VALUES
('Semestre 1 - 2024-2025', '2024-09-01', '2025-01-31', 1),
('Semestre 2 - 2024-2025', '2025-02-01', '2025-06-30', 1),
('Semestre 1 - 2023-2024', '2023-09-01', '2024-01-31', 2),
('Semestre 2 - 2023-2024', '2024-02-01', '2024-06-30', 2);

-- =============================================
-- REUNIONS ANNUELLES
-- =============================================
INSERT INTO reunion_annuelle (date_reunion, lieu, annee_universitaire_id) VALUES
('2024-10-15', 'Amphitheatre Ibn Sina - Faculte des Sciences', 1),
('2023-10-20', 'Salle de conference - Departement Informatique', 2);

-- =============================================
-- REUNIONS ANNUELLES - PARTICIPANTS (M2M)
-- =============================================
INSERT INTO reunion_annuelle_participants (reunion_id, enseignant_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5),
(1, 6), (1, 7), (1, 8),
(2, 1), (2, 2), (2, 3), (2, 4), (2, 5);

-- =============================================
-- AFFECTATIONS DEPARTEMENT
-- =============================================
INSERT INTO affectation_dept (date_debut, date_fin, departement_id, enseignant_id) VALUES
('2024-09-01', '2025-06-30', 1, 1),
('2024-09-01', '2025-06-30', 1, 3),
('2024-09-01', '2025-06-30', 1, 4),
('2024-09-01', '2025-06-30', 2, 2),
('2024-09-01', '2025-06-30', 2, 5),
('2024-09-01', '2025-06-30', 3, 1),
('2024-09-01', '2025-06-30', 3, 2),
('2023-09-01', '2024-06-30', 1, 1),
('2023-09-01', '2024-06-30', 2, 2),
('2023-09-01', '2024-06-30', 3, 3);

-- =============================================
-- COORDINATIONS
-- =============================================
INSERT INTO coordination (date_debut, date_fin, module_id, enseignant_id) VALUES
('2024-09-01', '2025-06-30', 1, 1),
('2024-09-01', '2025-06-30', 2, 3),
('2024-09-01', '2025-06-30', 3, 4),
('2024-09-01', '2025-06-30', 4, 4),
('2024-09-01', '2025-06-30', 5, 1),
('2024-09-01', '2025-06-30', 6, 2),
('2024-09-01', '2025-06-30', 7, 5),
('2024-09-01', '2025-06-30', 9, 1),
('2023-09-01', '2024-06-30', 1, 1),
('2023-09-01', '2024-06-30', 6, 2);

-- =============================================
-- AFFECTATIONS D'ENSEIGNEMENT
-- =============================================
INSERT INTO affectation_enseignement (date_debut, date_fin, activite_pedagogique_id, enseignant_id, annee_universitaire_id) VALUES
('2024-09-01', '2025-01-31', 1, 1, 1),
('2024-09-01', '2025-01-31', 2, 6, 1),
('2024-09-01', '2025-01-31', 3, 3, 1),
('2024-09-01', '2025-01-31', 4, 6, 1),
('2024-09-01', '2025-01-31', 5, 4, 1),
('2024-09-01', '2025-01-31', 6, 7, 1),
('2024-09-01', '2025-01-31', 9, 1, 1),
('2024-09-01', '2025-01-31', 10, 8, 1),
('2024-09-01', '2025-01-31', 13, 2, 1),
('2024-09-01', '2025-01-31', 14, 9, 1),
('2024-02-01', '2025-06-30', 15, 5, 1),
('2024-02-01', '2025-06-30', 16, 10, 1),
('2024-02-01', '2025-06-30', 19, 1, 1),
('2024-02-01', '2025-06-30', 20, 6, 1),
('2024-02-01', '2025-06-30', 21, 2, 1),
('2024-02-01', '2025-06-30', 22, 10, 1),
('2024-02-01', '2025-06-30', 23, 3, 1),
('2024-02-01', '2025-06-30', 24, 8, 1),
('2024-02-01', '2025-06-30', 25, 2, 1),
('2024-02-01', '2025-06-30', 26, 9, 1);
