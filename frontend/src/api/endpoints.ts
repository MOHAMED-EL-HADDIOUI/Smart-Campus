import apiClient from './client';
import type {
  Department,
  Program,
  Accreditation,
  Etape,
  Module,
  Element,
  Activity,
  Enseignant,
  Diplome,
  AcademicYear,
  Period,
  Meeting,
  Coordination,
  AffectationEnseignement,
  LoginRequest,
  LoginResponse,
  RegisterRequest,
  PaginatedResponse,
  DashboardStats,
} from '../types';

// Auth endpoints
export const authApi = {
  login: (data: LoginRequest) =>
    apiClient.post<LoginResponse>('/auth/login', data).then((r) => r.data),

  register: (data: RegisterRequest) =>
    apiClient.post<void>('/auth/register', data).then((r) => r.data),

  refreshToken: (refreshToken?: string) =>
    apiClient
      .post<LoginResponse>('/auth/refresh', refreshToken ? { refreshToken } : {})
      .then((r) => r.data),

  changePassword: (data: { oldPassword: string; newPassword: string }) =>
    apiClient.put<void>('/auth/change-password', data).then((r) => r.data),
};

// Department endpoints
export const departmentsApi = {
  getAll: (params?: { page?: number; size?: number; sortBy?: string; sortDir?: string; search?: string }) =>
    apiClient.get<PaginatedResponse<Department>>('/departements', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Department>(`/departements/${id}`).then((r) => r.data),

  create: (data: { nom: string }) =>
    apiClient.post<Department>('/departements', data).then((r) => r.data),

  update: (id: number, data: { nom: string }) =>
    apiClient.put<Department>(`/departements/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/departements/${id}`),
};

// Program (Filiere) endpoints
export const programsApi = {
  getAll: (params?: { page?: number; size?: number; sortBy?: string; sortDir?: string; search?: string }) =>
    apiClient.get<PaginatedResponse<Program>>('/filieres', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Program>(`/filieres/${id}`).then((r) => r.data),

  create: (data: { titre: string; departementId: number }) =>
    apiClient.post<Program>('/filieres', data).then((r) => r.data),

  update: (id: number, data: { titre: string; departementId: number }) =>
    apiClient.put<Program>(`/filieres/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/filieres/${id}`),

  getByDepartement: (departementId: number) =>
    apiClient.get<PaginatedResponse<Program>>(`/filieres/by-departement/${departementId}`).then((r) => r.data),
};

// Accreditation endpoints
export const accreditationsApi = {
  getAll: (params?: { page?: number; size?: number; sortBy?: string; sortDir?: string; search?: string }) =>
    apiClient.get<PaginatedResponse<Accreditation>>('/accreditations', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Accreditation>(`/accreditations/${id}`).then((r) => r.data),

  create: (data: { dateDebut: string; dateFin: string; filiereId: number }) =>
    apiClient.post<Accreditation>('/accreditations', data).then((r) => r.data),

  update: (id: number, data: { dateDebut: string; dateFin: string; filiereId: number }) =>
    apiClient.put<Accreditation>(`/accreditations/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/accreditations/${id}`),

  getByFiliere: (filiereId: number) =>
    apiClient.get<PaginatedResponse<Accreditation>>(`/accreditations/by-filiere/${filiereId}`).then((r) => r.data),
};

// Etape endpoints
export const etapesApi = {
  getAll: (params?: { page?: number; size?: number; sortBy?: string; sortDir?: string; search?: string }) =>
    apiClient.get<PaginatedResponse<Etape>>('/etapes', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Etape>(`/etapes/${id}`).then((r) => r.data),

  create: (data: { intitule: string; abreviation: string; accreditationId: number }) =>
    apiClient.post<Etape>('/etapes', data).then((r) => r.data),

  update: (id: number, data: { intitule: string; abreviation: string; accreditationId: number }) =>
    apiClient.put<Etape>(`/etapes/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/etapes/${id}`),

  getByAccreditation: (accreditationId: number) =>
    apiClient.get<PaginatedResponse<Etape>>(`/etapes/by-accreditation/${accreditationId}`).then((r) => r.data),
};

// Module endpoints
export const modulesApi = {
  getAll: (params?: { page?: number; size?: number; sortBy?: string; sortDir?: string; search?: string }) =>
    apiClient.get<PaginatedResponse<Module>>('/modules', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Module>(`/modules/${id}`).then((r) => r.data),

  create: (data: { titre: string; description: string; accreditationId: number }) =>
    apiClient.post<Module>('/modules', data).then((r) => r.data),

  update: (id: number, data: { titre: string; description: string; accreditationId: number }) =>
    apiClient.put<Module>(`/modules/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/modules/${id}`),

  getByAccreditation: (accreditationId: number) =>
    apiClient.get<PaginatedResponse<Module>>(`/modules/by-accreditation/${accreditationId}`).then((r) => r.data),
};

// Element endpoints
export const elementsApi = {
  getAll: (params?: { page?: number; size?: number; sortBy?: string; sortDir?: string; search?: string }) =>
    apiClient.get<PaginatedResponse<Element>>('/elements', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Element>(`/elements/${id}`).then((r) => r.data),

  create: (data: { titre: string; moduleId: number }) =>
    apiClient.post<Element>('/elements', data).then((r) => r.data),

  update: (id: number, data: { titre: string; moduleId: number }) =>
    apiClient.put<Element>(`/elements/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/elements/${id}`),

  getByModule: (moduleId: number) =>
    apiClient.get<PaginatedResponse<Element>>(`/elements/by-module/${moduleId}`).then((r) => r.data),
};

// Activity endpoints
export const activitiesApi = {
  getAll: (params?: { page?: number; size?: number; sortBy?: string; sortDir?: string; search?: string }) =>
    apiClient.get<PaginatedResponse<Activity>>('/activites', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Activity>(`/activites/${id}`).then((r) => r.data),

  create: (data: { type: string; volumeHoraire: number; elementDeModuleId: number }) =>
    apiClient.post<Activity>('/activites', data).then((r) => r.data),

  update: (id: number, data: { type: string; volumeHoraire: number; elementDeModuleId: number }) =>
    apiClient.put<Activity>(`/activites/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/activites/${id}`),

  getByElement: (elementId: number) =>
    apiClient.get<PaginatedResponse<Activity>>(`/activites/by-element/${elementId}`).then((r) => r.data),
};

// Teacher endpoints
export const teachersApi = {
  getAll: (params?: { page?: number; size?: number; sortBy?: string; sortDir?: string; search?: string }) =>
    apiClient.get<PaginatedResponse<Enseignant>>('/enseignants', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Enseignant>(`/enseignants/${id}`).then((r) => r.data),

  getPermanent: (params?: { page?: number; size?: number }) =>
    apiClient.get<PaginatedResponse<Enseignant>>('/enseignants/permanent', { params }).then((r) => r.data),

  getVacataire: (params?: { page?: number; size?: number }) =>
    apiClient.get<PaginatedResponse<Enseignant>>('/enseignants/vacataire', { params }).then((r) => r.data),

  search: (q: string) =>
    apiClient.get<PaginatedResponse<Enseignant>>('/enseignants/search', { params: { q } }).then((r) => r.data),

  createPermanent: (data: { nom: string; prenom: string; email: string; grade: string }) =>
    apiClient.post<Enseignant>('/enseignants/permanent', data).then((r) => r.data),

  createVacataire: (data: { nom: string; prenom: string; email: string; codeCIN: string }) =>
    apiClient.post<Enseignant>('/enseignants/vacataire', data).then((r) => r.data),

  update: (id: number, data: Partial<Enseignant>) =>
    apiClient.put<Enseignant>(`/enseignants/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/enseignants/${id}`),
};

// Diplome endpoints
export const diplomesApi = {
  getAll: (params?: { page?: number; size?: number }) =>
    apiClient.get<PaginatedResponse<Diplome>>('/diplomes', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Diplome>(`/diplomes/${id}`).then((r) => r.data),

  create: (data: { anneeObtention: number; type: string; enseignantVacataireId: number }) =>
    apiClient.post<Diplome>('/diplomes', data).then((r) => r.data),

  update: (id: number, data: { anneeObtention: number; type: string; enseignantVacataireId: number }) =>
    apiClient.put<Diplome>(`/diplomes/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/diplomes/${id}`),

  getByEnseignant: (enseignantId: number) =>
    apiClient.get<PaginatedResponse<Diplome>>(`/diplomes/by-enseignant/${enseignantId}`).then((r) => r.data),
};

// Academic Year endpoints
export const academicYearsApi = {
  getAll: (params?: { page?: number; size?: number }) =>
    apiClient.get<PaginatedResponse<AcademicYear>>('/annees-universitaires', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<AcademicYear>(`/annees-universitaires/${id}`).then((r) => r.data),

  create: (data: { libelle: string; dateDebut: string; dateFin: string }) =>
    apiClient.post<AcademicYear>('/annees-universitaires', data).then((r) => r.data),

  update: (id: number, data: { libelle: string; dateDebut: string; dateFin: string }) =>
    apiClient.put<AcademicYear>(`/annees-universitaires/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/annees-universitaires/${id}`),
};

// Period endpoints
export const periodsApi = {
  getAll: (params?: { page?: number; size?: number }) =>
    apiClient.get<PaginatedResponse<Period>>('/periodes', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Period>(`/periodes/${id}`).then((r) => r.data),

  create: (data: { libelle: string; dateDebut: string; dateFin: string; anneeUniversitaireId: number }) =>
    apiClient.post<Period>('/periodes', data).then((r) => r.data),

  update: (id: number, data: { libelle: string; dateDebut: string; dateFin: string; anneeUniversitaireId: number }) =>
    apiClient.put<Period>(`/periodes/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/periodes/${id}`),

  getByAnnee: (anneeId: number) =>
    apiClient.get<PaginatedResponse<Period>>(`/periodes/by-annee/${anneeId}`).then((r) => r.data),
};

// Assignment (AffectationEnseignement) endpoints
export const assignmentsApi = {
  getAll: (params?: { page?: number; size?: number }) =>
    apiClient.get<PaginatedResponse<AffectationEnseignement>>('/affectations-enseignement', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<AffectationEnseignement>(`/affectations-enseignement/${id}`).then((r) => r.data),

  create: (data: { dateDebut: string; dateFin?: string; activitePedagogiqueId: number; enseignantId: number; anneeUniversitaireId: number }) =>
    apiClient.post<AffectationEnseignement>('/affectations-enseignement', data).then((r) => r.data),

  update: (id: number, data: Partial<AffectationEnseignement>) =>
    apiClient.put<AffectationEnseignement>(`/affectations-enseignement/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/affectations-enseignement/${id}`),

  getByEnseignant: (enseignantId: number) =>
    apiClient.get<PaginatedResponse<AffectationEnseignement>>(`/affectations-enseignement/by-enseignant/${enseignantId}`).then((r) => r.data),

  getByActivite: (activiteId: number) =>
    apiClient.get<PaginatedResponse<AffectationEnseignement>>(`/affectations-enseignement/by-activite/${activiteId}`).then((r) => r.data),
};

// Meeting (ReunionAnnuelle) endpoints
export const meetingsApi = {
  getAll: (params?: { page?: number; size?: number }) =>
    apiClient.get<PaginatedResponse<Meeting>>('/reunions', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Meeting>(`/reunions/${id}`).then((r) => r.data),

  create: (data: { dateReunion: string; lieu?: string; anneeUniversitaireId: number }) =>
    apiClient.post<Meeting>('/reunions', data).then((r) => r.data),

  update: (id: number, data: Partial<Meeting>) =>
    apiClient.put<Meeting>(`/reunions/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/reunions/${id}`),

  addParticipant: (reunionId: number, enseignantId: number) =>
    apiClient.post<void>(`/reunions/${reunionId}/participants/${enseignantId}`).then((r) => r.data),

  removeParticipant: (reunionId: number, enseignantId: number) =>
    apiClient.delete(`/reunions/${reunionId}/participants/${enseignantId}`),
};

// Coordination endpoints
export const coordinationsApi = {
  getAll: (params?: { page?: number; size?: number }) =>
    apiClient.get<PaginatedResponse<Coordination>>('/coordinations', { params }).then((r) => r.data),

  getById: (id: number) =>
    apiClient.get<Coordination>(`/coordinations/${id}`).then((r) => r.data),

  create: (data: { dateDebut: string; dateFin?: string; moduleId: number; enseignantId: number; anneeUniversitaireId: number }) =>
    apiClient.post<Coordination>('/coordinations', data).then((r) => r.data),

  update: (id: number, data: Partial<Coordination>) =>
    apiClient.put<Coordination>(`/coordinations/${id}`, data).then((r) => r.data),

  delete: (id: number) =>
    apiClient.delete(`/coordinations/${id}`),

  getByModule: (moduleId: number) =>
    apiClient.get<PaginatedResponse<Coordination>>(`/coordinations/by-module/${moduleId}`).then((r) => r.data),

  getByEnseignant: (enseignantId: number) =>
    apiClient.get<PaginatedResponse<Coordination>>(`/coordinations/by-enseignant/${enseignantId}`).then((r) => r.data),
};

// Dashboard endpoints
export const dashboardApi = {
  getStats: () =>
    apiClient.get<DashboardStats>('/dashboard/stats').then((r) => r.data),
};
