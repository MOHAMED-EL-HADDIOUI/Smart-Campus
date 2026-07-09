/**
 * SmartCampus TypeScript SDK - Production-quality client for SmartCampus PaaS Platform.
 * 
 * Features:
 * - Full type definitions for all entities
 * - Builder pattern for configuration
 * - Automatic JWT token management
 * - Retry logic with exponential backoff
 * - Pagination support
 * - Comprehensive error handling
 */

// ==================== Configuration ====================

export interface SmartCampusConfig {
  baseUrl: string;
  maxRetries?: number;
  requestTimeout?: number;
  connectTimeout?: number;
}

// ==================== Entity Types ====================

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
}

export interface User {
  id: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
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

export interface Filiere {
  id: number;
  titre: string;
  departementId: number;
  createdAt: string;
  updatedAt: string;
}

export interface Accreditation {
  id: number;
  dateDebut: string;
  dateFin: string;
  filiereId: number;
}

export interface Etape {
  id: number;
  intitule: string;
  abreviation: string;
  accreditationId: number;
}

export interface Module {
  id: number;
  titre: string;
  description: string;
  accreditationId: number;
}

export interface ElementDeModule {
  id: number;
  titre: string;
  moduleId: number;
}

export interface ActivitePedagogique {
  id: number;
  type: 'COURS' | 'TD' | 'TP';
  volumeHoraire: number;
  elementDeModuleId: number;
}

export interface Enseignant {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  type: 'PERMANENT' | 'VACATAIRE';
  grade?: string;
  codeCIN?: string;
}

export interface Diplome {
  id: number;
  anneeObtention: number;
  type: 'LICENCE' | 'MASTER' | 'DOCTORAT';
  enseignantVacataireId: number;
}

export interface AnneeUniversitaire {
  id: number;
  libelle: string;
  dateDebut: string;
  dateFin: string;
}

export interface PeriodeEnseignement {
  id: number;
  libelle: string;
  dateDebut: string;
  dateFin: string;
  anneeUniversitaireId: number;
}

export interface Reunion {
  id: number;
  dateReunion: string;
  lieu: string;
  anneeUniversitaireId: number;
}

export interface Coordination {
  id: number;
  dateDebut: string;
  dateFin: string;
  moduleId: number;
  enseignantId: number;
  anneeUniversitaireId: number;
}

export interface AffectationEnseignement {
  id: number;
  dateDebut: string;
  dateFin: string;
  activitePedagogiqueId: number;
  enseignantId: number;
  anneeUniversitaireId: number;
}

export interface DashboardStats {
  totalDepartments: number;
  totalPrograms: number;
  totalModules: number;
  totalTeachers: number;
  activeAccreditations: number;
  upcomingActivities: number;
  departmentStats: Array<{ name: string; count: number }>;
  monthlyTrends: Array<{ month: string; activities: number; meetings: number }>;
}

export interface SearchResult {
  entityType: string;
  entityId: number;
  name: string;
  description: string;
}

export interface Notification {
  id: number;
  message: string;
  read: boolean;
  createdAt: string;
}

export interface AuditLog {
  id: number;
  entityName: string;
  action: string;
  performedBy: string;
  timestamp: string;
}

export interface PaginatedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface CreateDepartmentRequest {
  nom: string;
}

export interface CreateFiliereRequest {
  titre: string;
  departementId: number;
}

export interface CreateModuleRequest {
  titre: string;
  description: string;
  accreditationId: number;
}

export interface CreateEnseignantPermanentRequest {
  nom: string;
  prenom: string;
  email: string;
  grade: 'PROFESSEUR' | 'MAITRE_DE_CONFERENCES' | 'CHARGE_DE_COURS';
}

export interface CreateEnseignantVacataireRequest {
  nom: string;
  prenom: string;
  email: string;
  codeCIN: string;
}

// ==================== Error Classes ====================

export class SmartCampusError extends Error {
  public statusCode?: number;
  public response?: any;

  constructor(message: string, statusCode?: number, response?: any) {
    super(message);
    this.name = 'SmartCampusError';
    this.statusCode = statusCode;
    this.response = response;
  }
}

// ==================== Main SDK Class ====================

export class SmartCampusClient {
  private baseUrl: string;
  private maxRetries: number;
  private requestTimeout: number;
  private accessToken: string | null = null;
  private refreshToken: string | null = null;

  constructor(config: SmartCampusConfig) {
    this.baseUrl = config.baseUrl.endsWith('/') ? config.baseUrl.slice(0, -1) : config.baseUrl;
    this.maxRetries = config.maxRetries ?? 3;
    this.requestTimeout = config.requestTimeout ?? 30000;
  }

  // ==================== Authentication ====================

  async authenticate(username: string, password: string): Promise<AuthResponse> {
    const response = await this.post<AuthResponse>('/auth/login', { username, password });
    this.accessToken = response.accessToken;
    this.refreshToken = response.refreshToken;
    return response;
  }

  async refreshAccessToken(): Promise<AuthResponse> {
    if (!this.refreshToken) {
      throw new SmartCampusError('No refresh token available. Authenticate first.');
    }
    const response = await this.post<AuthResponse>('/auth/refresh', { refreshToken: this.refreshToken });
    this.accessToken = response.accessToken;
    this.refreshToken = response.refreshToken;
    return response;
  }

  async getProfile(): Promise<User> {
    return this.get<User>('/auth/me');
  }

  logout(): void {
    this.accessToken = null;
    this.refreshToken = null;
  }

  // ==================== Departments ====================

  async getDepartments(page: number = 0, size: number = 20): Promise<PaginatedResponse<Department>> {
    return this.getPaginated<Department>('/departements', page, size);
  }

  async getDepartment(id: number): Promise<Department> {
    return this.get<Department>(`/departements/${id}`);
  }

  async createDepartment(data: CreateDepartmentRequest): Promise<Department> {
    return this.post<Department>('/departements', data);
  }

  async updateDepartment(id: number, data: CreateDepartmentRequest): Promise<Department> {
    return this.put<Department>(`/departements/${id}`, data);
  }

  async deleteDepartment(id: number): Promise<void> {
    await this.delete(`/departements/${id}`);
  }

  // ==================== Filieres ====================

  async getFilieres(page: number = 0, size: number = 20): Promise<PaginatedResponse<Filiere>> {
    return this.getPaginated<Filiere>('/filieres', page, size);
  }

  async getFilieresByDepartment(departmentId: number): Promise<Filiere[]> {
    return this.getList<Filiere>(`/filieres/by-departement/${departmentId}`);
  }

  async createFiliere(data: CreateFiliereRequest): Promise<Filiere> {
    return this.post<Filiere>('/filieres', data);
  }

  // ==================== Accreditations ====================

  async getAccreditations(page: number = 0, size: number = 20): Promise<PaginatedResponse<Accreditation>> {
    return this.getPaginated<Accreditation>('/accreditations', page, size);
  }

  async getAccreditationsByFiliere(filiereId: number): Promise<Accreditation[]> {
    return this.getList<Accreditation>(`/accreditations/by-filiere/${filiereId}`);
  }

  // ==================== Etapes ====================

  async getEtapes(page: number = 0, size: number = 20): Promise<PaginatedResponse<Etape>> {
    return this.getPaginated<Etape>('/etapes', page, size);
  }

  async getEtapesByAccreditation(accreditationId: number): Promise<Etape[]> {
    return this.getList<Etape>(`/etapes/by-accreditation/${accreditationId}`);
  }

  // ==================== Modules ====================

  async getModules(page: number = 0, size: number = 20): Promise<PaginatedResponse<Module>> {
    return this.getPaginated<Module>('/modules', page, size);
  }

  async getModulesByAccreditation(accreditationId: number): Promise<Module[]> {
    return this.getList<Module>(`/modules/by-accreditation/${accreditationId}`);
  }

  async createModule(data: CreateModuleRequest): Promise<Module> {
    return this.post<Module>('/modules', data);
  }

  // ==================== Elements ====================

  async getElements(page: number = 0, size: number = 20): Promise<PaginatedResponse<ElementDeModule>> {
    return this.getPaginated<ElementDeModule>('/elements', page, size);
  }

  async getElementsByModule(moduleId: number): Promise<ElementDeModule[]> {
    return this.getList<ElementDeModule>(`/elements/by-module/${moduleId}`);
  }

  // ==================== Activities ====================

  async getActivites(page: number = 0, size: number = 20): Promise<PaginatedResponse<ActivitePedagogique>> {
    return this.getPaginated<ActivitePedagogique>('/activites', page, size);
  }

  async getActivitesByElement(elementId: number): Promise<ActivitePedagogique[]> {
    return this.getList<ActivitePedagogique>(`/activites/by-element/${elementId}`);
  }

  // ==================== Teachers ====================

  async getEnseignants(page: number = 0, size: number = 20): Promise<PaginatedResponse<Enseignant>> {
    return this.getPaginated<Enseignant>('/enseignants', page, size);
  }

  async getPermanentTeachers(): Promise<Enseignant[]> {
    return this.getList<Enseignant>('/enseignants/permanent');
  }

  async getVacataireTeachers(): Promise<Enseignant[]> {
    return this.getList<Enseignant>('/enseignants/vacataire');
  }

  async searchTeachers(query: string): Promise<Enseignant[]> {
    return this.getList<Enseignant>(`/enseignants/search?q=${encodeURIComponent(query)}`);
  }

  async createEnseignantPermanent(data: CreateEnseignantPermanentRequest): Promise<Enseignant> {
    return this.post<Enseignant>('/enseignants/permanent', data);
  }

  async createEnseignantVacataire(data: CreateEnseignantVacataireRequest): Promise<Enseignant> {
    return this.post<Enseignant>('/enseignants/vacataire', data);
  }

  // ==================== Diplomas ====================

  async getDiplomes(page: number = 0, size: number = 20): Promise<PaginatedResponse<Diplome>> {
    return this.getPaginated<Diplome>('/diplomes', page, size);
  }

  async getDiplomesByEnseignant(enseignantId: number): Promise<Diplome[]> {
    return this.getList<Diplome>(`/diplomes/by-enseignant/${enseignantId}`);
  }

  // ==================== Academic Years ====================

  async getAnneesUniversitaires(page: number = 0, size: number = 20): Promise<PaginatedResponse<AnneeUniversitaire>> {
    return this.getPaginated<AnneeUniversitaire>('/annees-universitaires', page, size);
  }

  // ==================== Periods ====================

  async getPeriodes(page: number = 0, size: number = 20): Promise<PaginatedResponse<PeriodeEnseignement>> {
    return this.getPaginated<PeriodeEnseignement>('/periodes', page, size);
  }

  async getPeriodesByAnnee(anneeId: number): Promise<PeriodeEnseignement[]> {
    return this.getList<PeriodeEnseignement>(`/periodes/by-annee/${anneeId}`);
  }

  // ==================== Meetings ====================

  async getReunions(page: number = 0, size: number = 20): Promise<PaginatedResponse<Reunion>> {
    return this.getPaginated<Reunion>('/reunions', page, size);
  }

  async addParticipantToReunion(reunionId: number, enseignantId: number): Promise<Reunion> {
    return this.post<Reunion>(`/reunions/${reunionId}/participants/${enseignantId}`, null);
  }

  async removeParticipantFromReunion(reunionId: number, enseignantId: number): Promise<void> {
    await this.delete(`/reunions/${reunionId}/participants/${enseignantId}`);
  }

  // ==================== Coordinations ====================

  async getCoordinations(page: number = 0, size: number = 20): Promise<PaginatedResponse<Coordination>> {
    return this.getPaginated<Coordination>('/coordinations', page, size);
  }

  async getCoordinationsByModule(moduleId: number): Promise<Coordination[]> {
    return this.getList<Coordination>(`/coordinations/by-module/${moduleId}`);
  }

  async getCoordinationsByEnseignant(enseignantId: number): Promise<Coordination[]> {
    return this.getList<Coordination>(`/coordinations/by-enseignant/${enseignantId}`);
  }

  // ==================== Teaching Assignments ====================

  async getAffectations(page: number = 0, size: number = 20): Promise<PaginatedResponse<AffectationEnseignement>> {
    return this.getPaginated<AffectationEnseignement>('/affectations-enseignement', page, size);
  }

  async getAffectationsByEnseignant(enseignantId: number): Promise<AffectationEnseignement[]> {
    return this.getList<AffectationEnseignement>(`/affectations-enseignement/by-enseignant/${enseignantId}`);
  }

  // ==================== Dashboard ====================

  async getDashboardStats(): Promise<DashboardStats> {
    return this.get<DashboardStats>('/dashboard/stats');
  }

  // ==================== Search ====================

  async globalSearch(query: string): Promise<SearchResult[]> {
    return this.getList<SearchResult>(`/search?q=${encodeURIComponent(query)}`);
  }

  // ==================== Notifications ====================

  async getNotifications(userId: number, page: number = 0, size: number = 20): Promise<PaginatedResponse<Notification>> {
    return this.getPaginated<Notification>(`/notifications/user/${userId}`, page, size);
  }

  async getUnreadNotificationCount(userId: number): Promise<number> {
    const response = await this.get<{ count: number }>(`/notifications/user/${userId}/unread-count`);
    return response.count;
  }

  async markNotificationAsRead(notificationId: number): Promise<void> {
    await this.put(`/notifications/${notificationId}/read`, null);
  }

  async markAllNotificationsAsRead(userId: number): Promise<void> {
    await this.put(`/notifications/user/${userId}/read-all`, null);
  }

  // ==================== Export ====================

  async exportDepartments(format: 'pdf' | 'excel' | 'csv'): Promise<Blob> {
    return this.download(`/export/departments/${format}`);
  }

  async exportTeachers(format: 'pdf' | 'excel'): Promise<Blob> {
    return this.download(`/export/teachers/${format}`);
  }

  async exportModules(format: 'pdf' | 'excel'): Promise<Blob> {
    return this.download(`/export/modules/${format}`);
  }

  // ==================== Audit Logs ====================

  async getAuditLogs(
    page: number = 0,
    size: number = 20,
    options?: { entityName?: string; action?: string }
  ): Promise<PaginatedResponse<AuditLog>> {
    let url = `/audit-logs?page=${page}&size=${size}`;
    if (options?.entityName) url += `&entityName=${encodeURIComponent(options.entityName)}`;
    if (options?.action) url += `&action=${encodeURIComponent(options.action)}`;
    return this.getPaginated<AuditLog>(url, page, size);
  }

  // ==================== Internal HTTP Methods ====================

  private async get<T>(path: string): Promise<T> {
    return this.executeWithRetry(async () => {
      const response = await fetch(`${this.baseUrl}${path}`, {
        method: 'GET',
        headers: this.getHeaders(),
        signal: AbortSignal.timeout(this.requestTimeout),
      });
      return this.handleResponse<T>(response);
    });
  }

  private async post<T>(path: string, body: any): Promise<T> {
    return this.executeWithRetry(async () => {
      const response = await fetch(`${this.baseUrl}${path}`, {
        method: 'POST',
        headers: this.getHeaders(),
        body: body ? JSON.stringify(body) : undefined,
        signal: AbortSignal.timeout(this.requestTimeout),
      });
      return this.handleResponse<T>(response);
    });
  }

  private async put<T>(path: string, body: any): Promise<T> {
    return this.executeWithRetry(async () => {
      const response = await fetch(`${this.baseUrl}${path}`, {
        method: 'PUT',
        headers: this.getHeaders(),
        body: body ? JSON.stringify(body) : undefined,
        signal: AbortSignal.timeout(this.requestTimeout),
      });
      return this.handleResponse<T>(response);
    });
  }

  private async delete(path: string): Promise<void> {
    await this.executeWithRetry(async () => {
      const response = await fetch(`${this.baseUrl}${path}`, {
        method: 'DELETE',
        headers: this.getHeaders(),
        signal: AbortSignal.timeout(this.requestTimeout),
      });
      if (!response.ok && response.status !== 204) {
        throw new SmartCampusError(`Delete failed with status: ${response.status}`, response.status);
      }
    });
  }

  private async download(path: string): Promise<Blob> {
    return this.executeWithRetry(async () => {
      const response = await fetch(`${this.baseUrl}${path}`, {
        method: 'GET',
        headers: this.getHeaders(),
        signal: AbortSignal.timeout(this.requestTimeout),
      });
      if (!response.ok) {
        throw new SmartCampusError(`Download failed with status: ${response.status}`, response.status);
      }
      return response.blob();
    });
  }

  private async getPaginated<T>(path: string, page: number, size: number): Promise<PaginatedResponse<T>> {
    const separator = path.includes('?') ? '&' : '?';
    const paginatedPath = `${path}${separator}page=${page}&size=${size}`;
    return this.get<PaginatedResponse<T>>(paginatedPath);
  }

  private async getList<T>(path: string): Promise<T[]> {
    return this.get<T[]>(path);
  }

  private getHeaders(): Record<string, string> {
    const headers: Record<string, string> = {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
    };
    if (this.accessToken) {
      headers['Authorization'] = `Bearer ${this.accessToken}`;
    }
    return headers;
  }

  private async executeWithRetry<T>(operation: () => Promise<T>): Promise<T> {
    let lastError: SmartCampusError | null = null;
    
    for (let attempt = 0; attempt <= this.maxRetries; attempt++) {
      try {
        return await operation();
      } catch (error: any) {
        lastError = error instanceof SmartCampusError ? error : new SmartCampusError(error.message);
        
        // Handle 401 - try token refresh
        if (lastError.statusCode === 401 && this.refreshToken) {
          try {
            await this.refreshAccessToken();
            continue;
          } catch (refreshError) {
            throw new SmartCampusError('Token refresh failed', undefined, refreshError);
          }
        }

        // Handle 5xx - retry with exponential backoff
        if (lastError.statusCode && lastError.statusCode >= 500 && attempt < this.maxRetries) {
          const delay = Math.pow(2, attempt) * 1000;
          await new Promise(resolve => setTimeout(resolve, delay));
          continue;
        }

        throw lastError;
      }
    }

    throw lastError;
  }

  private async handleResponse<T>(response: Response): Promise<T> {
    if (response.ok) {
      if (response.status === 204) {
        return undefined as T;
      }
      return response.json() as Promise<T>;
    }

    let message = `Request failed with status: ${response.status}`;
    let responseData: any = null;

    try {
      responseData = await response.json();
      if (responseData.message) {
        message = responseData.message;
      }
    } catch {
      // Response body is not JSON
    }

    throw new SmartCampusError(message, response.status, responseData);
  }
}

// ==================== Convenience Factory ====================

export function createSmartCampusClient(config: SmartCampusConfig): SmartCampusClient {
  return new SmartCampusClient(config);
}

// ==================== Default Export ====================

export default SmartCampusClient;
