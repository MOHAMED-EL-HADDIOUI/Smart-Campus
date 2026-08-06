export interface User {
  id: number;
  username: string;
  email: string;
  firstName?: string;
  lastName?: string;
  role: 'ADMIN' | 'HEAD_OF_DEPARTMENT' | 'COORDINATOR' | 'TEACHER' | 'READ_ONLY';
  enabled: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface Department {
  id: number;
  nom: string;
  createdAt: string;
  updatedAt: string;
}

export interface Program {
  id: number;
  titre: string;
  departementId: number;
  departement?: Department;
  createdAt: string;
  updatedAt: string;
}

export interface Accreditation {
  id: number;
  dateDebut: string;
  dateFin: string;
  filiereId: number;
  filiere?: Program;
  createdAt: string;
  updatedAt: string;
}

export interface Etape {
  id: number;
  intitule: string;
  abreviation: string;
  accreditationId: number;
  accreditation?: Accreditation;
  createdAt: string;
  updatedAt: string;
}

export interface Module {
  id: number;
  titre: string;
  description: string;
  accreditationId: number;
  accreditation?: Accreditation;
  createdAt: string;
  updatedAt: string;
}

export interface Element {
  id: number;
  titre: string;
  moduleId: number;
  module?: Module;
  createdAt: string;
  updatedAt: string;
}

export interface Activity {
  id: number;
  type: 'COURS' | 'TD' | 'TP';
  volumeHoraire: number;
  elementDeModuleId: number;
  elementDeModule?: Element;
  createdAt: string;
  updatedAt: string;
}

export interface Enseignant {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  type: 'PERMANENT' | 'VACATAIRE';
  createdAt: string;
  updatedAt: string;
}

export interface EnseignantPermanent extends Enseignant {
  grade: 'PROFESSEUR' | 'MAITRE_DE_CONFERENCES' | 'CHARGE_DE_COURS';
}

export interface EnseignantVacataire extends Enseignant {
  codeCIN: string;
}

export interface Diplome {
  id: number;
  anneeObtention: number;
  type: 'LICENCE' | 'MASTER' | 'DOCTORAT';
  enseignantVacataireId: number;
  enseignantVacataire?: EnseignantVacataire;
  createdAt: string;
  updatedAt: string;
}

export interface AcademicYear {
  id: number;
  libelle: string;
  dateDebut: string;
  dateFin: string;
  createdAt: string;
  updatedAt: string;
}

export interface Period {
  id: number;
  libelle: string;
  dateDebut: string;
  dateFin: string;
  anneeUniversitaireId: number;
  anneeUniversitaire?: AcademicYear;
  createdAt: string;
  updatedAt: string;
}

export interface Meeting {
  id: number;
  dateReunion: string;
  lieu?: string;
  anneeUniversitaireId: number;
  anneeUniversitaire?: AcademicYear;
  enseignants?: Enseignant[];
  createdAt: string;
  updatedAt: string;
}

export interface AffectationDept {
  id: number;
  dateDebut: string;
  dateFin?: string;
  departementId: number;
  departement?: Department;
  enseignantPermanentId: number;
  enseignantPermanent?: EnseignantPermanent;
  createdAt: string;
  updatedAt: string;
}

export interface Coordination {
  id: number;
  dateDebut: string;
  dateFin?: string;
  moduleId: number;
  module?: Module;
  enseignantId: number;
  enseignant?: Enseignant;
  anneeUniversitaireId: number;
  anneeUniversitaire?: AcademicYear;
  createdAt: string;
  updatedAt: string;
}

export interface AffectationEnseignement {
  id: number;
  dateDebut: string;
  dateFin?: string;
  activitePedagogiqueId: number;
  activitePedagogique?: Activity;
  enseignantId: number;
  enseignant?: Enseignant;
  anneeUniversitaireId: number;
  anneeUniversitaire?: AcademicYear;
  createdAt: string;
  updatedAt: string;
}

export interface PaginatedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  passwordChangeRequired?: boolean;
}

export interface RegisterRequest {
  username: string;
  password: string;
  email: string;
  firstName: string;
  lastName: string;
  role: 'ADMIN' | 'HEAD_OF_DEPARTMENT' | 'COORDINATOR' | 'TEACHER' | 'READ_ONLY';
}

export interface DashboardStats {
  totalDepartments: number;
  totalPrograms: number;
  totalModules: number;
  totalTeachers: number;
  activeAccreditations: number;
  upcomingActivities: number;
  departmentStats: { name: string; count: number }[];
  monthlyTrends: { month: string; activities: number; meetings: number }[];
}
