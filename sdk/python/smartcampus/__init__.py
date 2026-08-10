"""
SmartCampus Python SDK - Production-quality client for SmartCampus PaaS Platform.

Features:
- Full type hints for all entities
- Builder pattern for configuration
- Automatic JWT token management
- Retry logic with exponential backoff
- Pagination support
- Comprehensive error handling
"""

from __future__ import annotations

import time
import urllib.parse
from dataclasses import dataclass, field
from typing import Any, Dict, Generic, List, Optional, TypeVar, Union
from urllib.request import Request, urlopen
from urllib.error import HTTPError, URLError
import json

T = TypeVar('T')

# ==================== Configuration ====================

@dataclass
class SmartCampusConfig:
    """Configuration for the SmartCampus client."""
    base_url: str = "http://localhost:8080/api"
    max_retries: int = 3
    request_timeout: int = 30
    connect_timeout: int = 10


# ==================== Entity Models ====================

@dataclass
class AuthResponse:
    """Authentication response containing JWT tokens."""
    access_token: str
    refresh_token: str
    token_type: str
    expires_in: int


@dataclass
class User:
    """User entity."""
    id: int
    username: str
    email: str
    first_name: str
    last_name: str
    role: str
    enabled: bool
    created_at: str
    updated_at: str


@dataclass
class Department:
    """Department entity."""
    id: int
    nom: str
    created_at: str
    updated_at: str


@dataclass
class Filiere:
    """Program (Filiere) entity."""
    id: int
    titre: str
    departement_id: int
    created_at: str
    updated_at: str


@dataclass
class Accreditation:
    """Accreditation entity."""
    id: int
    date_debut: str
    date_fin: str
    filiere_id: int


@dataclass
class Etape:
    """Stage (Etape) entity."""
    id: int
    intitule: str
    abreviation: str
    accreditation_id: int


@dataclass
class Module:
    """Module entity."""
    id: int
    titre: str
    description: str
    accreditation_id: int


@dataclass
class ElementDeModule:
    """Module Element entity."""
    id: int
    titre: str
    module_id: int


@dataclass
class ActivitePedagogique:
    """Pedagogical Activity entity."""
    id: int
    type: str  # 'COURS', 'TD', 'TP'
    volume_horaire: int
    element_de_module_id: int


@dataclass
class Enseignant:
    """Teacher entity."""
    id: int
    nom: str
    prenom: str
    email: str
    type: str  # 'PERMANENT', 'VACATAIRE'
    grade: Optional[str] = None
    code_cin: Optional[str] = None


@dataclass
class Diplome:
    """Diploma entity."""
    id: int
    annee_obtention: int
    type: str  # 'LICENCE', 'MASTER', 'DOCTORAT'
    enseignant_vacataire_id: int


@dataclass
class AnneeUniversitaire:
    """Academic Year entity."""
    id: int
    libelle: str
    date_debut: str
    date_fin: str


@dataclass
class PeriodeEnseignement:
    """Teaching Period entity."""
    id: int
    libelle: str
    date_debut: str
    date_fin: str
    annee_universitaire_id: int


@dataclass
class Reunion:
    """Meeting entity."""
    id: int
    date_reunion: str
    lieu: str
    annee_universitaire_id: int


@dataclass
class Coordination:
    """Coordination entity."""
    id: int
    date_debut: str
    date_fin: str
    module_id: int
    enseignant_id: int
    annee_universitaire_id: int


@dataclass
class AffectationEnseignement:
    """Teaching Assignment entity."""
    id: int
    date_debut: str
    date_fin: str
    activite_pedagogique_id: int
    enseignant_id: int
    annee_universitaire_id: int


@dataclass
class DashboardStats:
    """Dashboard statistics."""
    total_departments: int
    total_programs: int
    total_modules: int
    total_teachers: int
    active_accreditations: int
    upcoming_activities: int
    department_stats: List[Dict[str, Any]]
    monthly_trends: List[Dict[str, Any]]


@dataclass
class SearchResult:
    """Search result entity."""
    entity_type: str
    entity_id: int
    name: str
    description: str


@dataclass
class Notification:
    """Notification entity."""
    id: int
    message: str
    read: bool
    created_at: str


@dataclass
class AuditLog:
    """Audit Log entity."""
    id: int
    entity_name: str
    action: str
    performed_by: str
    timestamp: str


@dataclass
class PaginatedResponse(Generic[T]):
    """Paginated response wrapper."""
    content: List[T]
    page: int
    size: int
    total_elements: int
    total_pages: int


# ==================== Request Models ====================

@dataclass
class CreateDepartmentRequest:
    """Request to create a department."""
    nom: str


@dataclass
class CreateFiliereRequest:
    """Request to create a program."""
    titre: str
    departement_id: int


@dataclass
class CreateModuleRequest:
    """Request to create a module."""
    titre: str
    description: str
    accreditation_id: int


@dataclass
class CreateEnseignantPermanentRequest:
    """Request to create a permanent teacher."""
    nom: str
    prenom: str
    email: str
    grade: str  # 'PROFESSEUR', 'MAITRE_DE_CONFERENCES', 'CHARGE_DE_COURS'


@dataclass
class CreateEnseignantVacataireRequest:
    """Request to create an adjunct teacher."""
    nom: str
    prenom: str
    email: str
    code_cin: str


# ==================== Exceptions ====================

class SmartCampusError(Exception):
    """Exception raised for SmartCampus API errors."""
    
    def __init__(self, message: str, status_code: Optional[int] = None, response: Any = None):
        super().__init__(message)
        self.status_code = status_code
        self.response = response


# ==================== Main SDK Class ====================

class SmartCampusClient:
    """
    SmartCampus Python SDK client.
    
    Usage:
        client = SmartCampusClient(base_url="http://localhost:8080/api")
        client.authenticate("admin", "admin123")
        departments = client.get_departments()
    """
    
    def __init__(self, config: Optional[SmartCampusConfig] = None, **kwargs):
        """
        Initialize the SmartCampus client.
        
        Args:
            config: Configuration object (optional)
            **kwargs: Configuration parameters (used if config is None)
        """
        if config is None:
            config = SmartCampusConfig(**kwargs)
        
        self.base_url = config.base_url.rstrip('/')
        self.max_retries = config.max_retries
        self.request_timeout = config.request_timeout
        self.access_token: Optional[str] = None
        self.refresh_token: Optional[str] = None
    
    # ==================== Authentication ====================
    
    def authenticate(self, username: str, password: str) -> AuthResponse:
        """
        Authenticate a user and store JWT tokens.
        
        Args:
            username: User's username
            password: User's password
            
        Returns:
            AuthResponse with tokens
            
        Raises:
            SmartCampusError: If authentication fails
        """
        response = self._post('/auth/login', {'username': username, 'password': password})
        self.access_token = response['accessToken']
        self.refresh_token = response['refreshToken']
        return AuthResponse(
            access_token=response['accessToken'],
            refresh_token=response['refreshToken'],
            token_type=response['tokenType'],
            expires_in=response['expiresIn']
        )
    
    def refresh_access_token(self) -> AuthResponse:
        """
        Refresh the access token using the refresh token.
        
        Returns:
            AuthResponse with new tokens
            
        Raises:
            SmartCampusError: If refresh fails
        """
        if not self.refresh_token:
            raise SmartCampusError('No refresh token available. Authenticate first.')
        
        response = self._post('/auth/refresh', {'refreshToken': self.refresh_token})
        self.access_token = response['accessToken']
        self.refresh_token = response['refreshToken']
        return AuthResponse(
            access_token=response['accessToken'],
            refresh_token=response['refreshToken'],
            token_type=response['tokenType'],
            expires_in=response['expiresIn']
        )
    
    def get_profile(self) -> User:
        """Get the current authenticated user's profile."""
        response = self._get('/auth/me')
        return User(**self._snake_case_keys(response))
    
    def logout(self) -> None:
        """Clear stored authentication tokens."""
        self.access_token = None
        self.refresh_token = None
    
    # ==================== Departments ====================
    
    def get_departments(self, page: int = 0, size: int = 20) -> PaginatedResponse[Department]:
        """List all departments with pagination."""
        response = self._get_paginated('/departements', page, size)
        return PaginatedResponse(
            content=[Department(**self._snake_case_keys(d)) for d in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def get_department(self, department_id: int) -> Department:
        """Get a department by ID."""
        response = self._get(f'/departements/{department_id}')
        return Department(**self._snake_case_keys(response))
    
    def create_department(self, data: CreateDepartmentRequest) -> Department:
        """Create a new department."""
        response = self._post('/departements', {'nom': data.nom})
        return Department(**self._snake_case_keys(response))
    
    def update_department(self, department_id: int, data: CreateDepartmentRequest) -> Department:
        """Update a department."""
        response = self._put(f'/departements/{department_id}', {'nom': data.nom})
        return Department(**self._snake_case_keys(response))
    
    def delete_department(self, department_id: int) -> None:
        """Delete a department."""
        self._delete(f'/departements/{department_id}')
    
    # ==================== Filieres ====================
    
    def get_filieres(self, page: int = 0, size: int = 20) -> PaginatedResponse[Filiere]:
        """List all programs with pagination."""
        response = self._get_paginated('/filieres', page, size)
        return PaginatedResponse(
            content=[Filiere(**self._snake_case_keys(f)) for f in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def get_filieres_by_department(self, department_id: int) -> List[Filiere]:
        """Get all programs for a department."""
        response = self._get(f'/filieres/by-departement/{department_id}')
        return [Filiere(**self._snake_case_keys(f)) for f in response]
    
    def create_filiere(self, data: CreateFiliereRequest) -> Filiere:
        """Create a new program."""
        response = self._post('/filieres', {
            'titre': data.titre,
            'departementId': data.departement_id
        })
        return Filiere(**self._snake_case_keys(response))
    
    # ==================== Accreditations ====================
    
    def get_accreditations(self, page: int = 0, size: int = 20) -> PaginatedResponse[Accreditation]:
        """List all accreditations with pagination."""
        response = self._get_paginated('/accreditations', page, size)
        return PaginatedResponse(
            content=[Accreditation(**self._snake_case_keys(a)) for a in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def get_accreditations_by_filiere(self, filiere_id: int) -> List[Accreditation]:
        """Get all accreditations for a program."""
        response = self._get(f'/accreditations/by-filiere/{filiere_id}')
        return [Accreditation(**self._snake_case_keys(a)) for a in response]
    
    # ==================== Etapes ====================
    
    def get_etapes(self, page: int = 0, size: int = 20) -> PaginatedResponse[Etape]:
        """List all stages with pagination."""
        response = self._get_paginated('/etapes', page, size)
        return PaginatedResponse(
            content=[Etape(**self._snake_case_keys(e)) for e in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def get_etapes_by_accreditation(self, accreditation_id: int) -> List[Etape]:
        """Get all stages for an accreditation."""
        response = self._get(f'/etapes/by-accreditation/{accreditation_id}')
        return [Etape(**self._snake_case_keys(e)) for e in response]
    
    # ==================== Modules ====================
    
    def get_modules(self, page: int = 0, size: int = 20) -> PaginatedResponse[Module]:
        """List all modules with pagination."""
        response = self._get_paginated('/modules', page, size)
        return PaginatedResponse(
            content=[Module(**self._snake_case_keys(m)) for m in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def get_modules_by_accreditation(self, accreditation_id: int) -> List[Module]:
        """Get all modules for an accreditation."""
        response = self._get(f'/modules/by-accreditation/{accreditation_id}')
        return [Module(**self._snake_case_keys(m)) for m in response]
    
    def create_module(self, data: CreateModuleRequest) -> Module:
        """Create a new module."""
        response = self._post('/modules', {
            'titre': data.titre,
            'description': data.description,
            'accreditationId': data.accreditation_id
        })
        return Module(**self._snake_case_keys(response))
    
    # ==================== Elements ====================
    
    def get_elements(self, page: int = 0, size: int = 20) -> PaginatedResponse[ElementDeModule]:
        """List all module elements with pagination."""
        response = self._get_paginated('/elements', page, size)
        return PaginatedResponse(
            content=[ElementDeModule(**self._snake_case_keys(e)) for e in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def get_elements_by_module(self, module_id: int) -> List[ElementDeModule]:
        """Get all elements for a module."""
        response = self._get(f'/elements/by-module/{module_id}')
        return [ElementDeModule(**self._snake_case_keys(e)) for e in response]
    
    # ==================== Activities ====================
    
    def get_activites(self, page: int = 0, size: int = 20) -> PaginatedResponse[ActivitePedagogique]:
        """List all pedagogical activities with pagination."""
        response = self._get_paginated('/activites', page, size)
        return PaginatedResponse(
            content=[ActivitePedagogique(**self._snake_case_keys(a)) for a in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def get_activites_by_element(self, element_id: int) -> List[ActivitePedagogique]:
        """Get all activities for a module element."""
        response = self._get(f'/activites/by-element/{element_id}')
        return [ActivitePedagogique(**self._snake_case_keys(a)) for a in response]
    
    # ==================== Teachers ====================
    
    def get_enseignants(self, page: int = 0, size: int = 20) -> PaginatedResponse[Enseignant]:
        """List all teachers with pagination."""
        response = self._get_paginated('/enseignants', page, size)
        return PaginatedResponse(
            content=[Enseignant(**self._snake_case_keys(e)) for e in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def get_permanent_teachers(self) -> List[Enseignant]:
        """Get all permanent teachers."""
        response = self._get('/enseignants/permanent')
        return [Enseignant(**self._snake_case_keys(e)) for e in response]
    
    def get_vacataire_teachers(self) -> List[Enseignant]:
        """Get all adjunct teachers."""
        response = self._get('/enseignants/vacataire')
        return [Enseignant(**self._snake_case_keys(e)) for e in response]
    
    def search_teachers(self, query: str) -> List[Enseignant]:
        """Search teachers by name or email."""
        encoded_query = urllib.parse.quote(query)
        response = self._get(f'/enseignants/search?q={encoded_query}')
        return [Enseignant(**self._snake_case_keys(e)) for e in response]
    
    def create_enseignant_permanent(self, data: CreateEnseignantPermanentRequest) -> Enseignant:
        """Create a permanent teacher."""
        response = self._post('/enseignants/permanent', {
            'nom': data.nom,
            'prenom': data.prenom,
            'email': data.email,
            'grade': data.grade
        })
        return Enseignant(**self._snake_case_keys(response))
    
    def create_enseignant_vacataire(self, data: CreateEnseignantVacataireRequest) -> Enseignant:
        """Create an adjunct teacher."""
        response = self._post('/enseignants/vacataire', {
            'nom': data.nom,
            'prenom': data.prenom,
            'email': data.email,
            'codeCIN': data.code_cin
        })
        return Enseignant(**self._snake_case_keys(response))
    
    # ==================== Diplomas ====================
    
    def get_diplomes(self, page: int = 0, size: int = 20) -> PaginatedResponse[Diplome]:
        """List all diplomas with pagination."""
        response = self._get_paginated('/diplomes', page, size)
        return PaginatedResponse(
            content=[Diplome(**self._snake_case_keys(d)) for d in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def get_diplomes_by_enseignant(self, enseignant_id: int) -> List[Diplome]:
        """Get all diplomas for a teacher."""
        response = self._get(f'/diplomes/by-enseignant/{enseignant_id}')
        return [Diplome(**self._snake_case_keys(d)) for d in response]
    
    # ==================== Academic Years ====================
    
    def get_annees_universitaires(self, page: int = 0, size: int = 20) -> PaginatedResponse[AnneeUniversitaire]:
        """List all academic years with pagination."""
        response = self._get_paginated('/annees-universitaires', page, size)
        return PaginatedResponse(
            content=[AnneeUniversitaire(**self._snake_case_keys(a)) for a in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    # ==================== Periods ====================
    
    def get_periodes(self, page: int = 0, size: int = 20) -> PaginatedResponse[PeriodeEnseignement]:
        """List all teaching periods with pagination."""
        response = self._get_paginated('/periodes', page, size)
        return PaginatedResponse(
            content=[PeriodeEnseignement(**self._snake_case_keys(p)) for p in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def get_periodes_by_annee(self, annee_id: int) -> List[PeriodeEnseignement]:
        """Get all periods for an academic year."""
        response = self._get(f'/periodes/by-annee/{annee_id}')
        return [PeriodeEnseignement(**self._snake_case_keys(p)) for p in response]
    
    # ==================== Meetings ====================
    
    def get_reunions(self, page: int = 0, size: int = 20) -> PaginatedResponse[Reunion]:
        """List all meetings with pagination."""
        response = self._get_paginated('/reunions', page, size)
        return PaginatedResponse(
            content=[Reunion(**self._snake_case_keys(r)) for r in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def add_participant_to_reunion(self, reunion_id: int, enseignant_id: int) -> Reunion:
        """Add a participant to a meeting."""
        response = self._post(f'/reunions/{reunion_id}/participants/{enseignant_id}', None)
        return Reunion(**self._snake_case_keys(response))
    
    def remove_participant_from_reunion(self, reunion_id: int, enseignant_id: int) -> None:
        """Remove a participant from a meeting."""
        self._delete(f'/reunions/{reunion_id}/participants/{enseignant_id}')
    
    # ==================== Coordinations ====================
    
    def get_coordinations(self, page: int = 0, size: int = 20) -> PaginatedResponse[Coordination]:
        """List all coordinations with pagination."""
        response = self._get_paginated('/coordinations', page, size)
        return PaginatedResponse(
            content=[Coordination(**self._snake_case_keys(c)) for c in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def get_coordinations_by_module(self, module_id: int) -> List[Coordination]:
        """Get all coordinations for a module."""
        response = self._get(f'/coordinations/by-module/{module_id}')
        return [Coordination(**self._snake_case_keys(c)) for c in response]
    
    def get_coordinations_by_enseignant(self, enseignant_id: int) -> List[Coordination]:
        """Get all coordinations for a teacher."""
        response = self._get(f'/coordinations/by-enseignant/{enseignant_id}')
        return [Coordination(**self._snake_case_keys(c)) for c in response]
    
    # ==================== Teaching Assignments ====================
    
    def get_affectations(self, page: int = 0, size: int = 20) -> PaginatedResponse[AffectationEnseignement]:
        """List all teaching assignments with pagination."""
        response = self._get_paginated('/affectations-enseignement', page, size)
        return PaginatedResponse(
            content=[AffectationEnseignement(**self._snake_case_keys(a)) for a in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def get_affectations_by_enseignant(self, enseignant_id: int) -> List[AffectationEnseignement]:
        """Get all teaching assignments for a teacher."""
        response = self._get(f'/affectations-enseignement/by-enseignant/{enseignant_id}')
        return [AffectationEnseignement(**self._snake_case_keys(a)) for a in response]
    
    # ==================== Dashboard ====================
    
    def get_dashboard_stats(self) -> DashboardStats:
        """Get dashboard statistics."""
        response = self._get('/dashboard/stats')
        return DashboardStats(
            total_departments=response['totalDepartments'],
            total_programs=response['totalPrograms'],
            total_modules=response['totalModules'],
            total_teachers=response['totalTeachers'],
            active_accreditations=response['activeAccreditations'],
            upcoming_activities=response['upcomingActivities'],
            department_stats=response.get('departmentStats', []),
            monthly_trends=response.get('monthlyTrends', [])
        )
    
    # ==================== Search ====================
    
    def global_search(self, query: str) -> List[SearchResult]:
        """Search across all entities."""
        encoded_query = urllib.parse.quote(query)
        response = self._get(f'/search?q={encoded_query}')
        return [SearchResult(**self._snake_case_keys(r)) for r in response]
    
    # ==================== Notifications ====================
    
    def get_notifications(self, user_id: int, page: int = 0, size: int = 20) -> PaginatedResponse[Notification]:
        """Get notifications for a user."""
        response = self._get_paginated(f'/notifications/user/{user_id}', page, size)
        return PaginatedResponse(
            content=[Notification(**self._snake_case_keys(n)) for n in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    def get_unread_notification_count(self, user_id: int) -> int:
        """Get the count of unread notifications."""
        response = self._get(f'/notifications/user/{user_id}/unread-count')
        return response['count']
    
    def mark_notification_as_read(self, notification_id: int) -> None:
        """Mark a notification as read."""
        self._put(f'/notifications/{notification_id}/read', None)
    
    def mark_all_notifications_as_read(self, user_id: int) -> None:
        """Mark all notifications for a user as read."""
        self._put(f'/notifications/user/{user_id}/read-all', None)
    
    # ==================== Export ====================
    
    def export_departments(self, format: str = 'pdf') -> bytes:
        """Export departments in the specified format (pdf, excel, csv)."""
        return self._download(f'/export/departments/{format}')
    
    def export_teachers(self, format: str = 'pdf') -> bytes:
        """Export teachers in the specified format (pdf, excel)."""
        return self._download(f'/export/teachers/{format}')
    
    def export_modules(self, format: str = 'pdf') -> bytes:
        """Export modules in the specified format (pdf, excel)."""
        return self._download(f'/export/modules/{format}')
    
    # ==================== Audit Logs ====================
    
    def get_audit_logs(
        self,
        page: int = 0,
        size: int = 20,
        entity_name: Optional[str] = None,
        action: Optional[str] = None
    ) -> PaginatedResponse[AuditLog]:
        """Get audit logs with optional filters."""
        url = f'/audit-logs?page={page}&size={size}'
        if entity_name:
            url += f'&entityName={urllib.parse.quote(entity_name)}'
        if action:
            url += f'&action={urllib.parse.quote(action)}'
        
        response = self._get_paginated(url, page, size)
        return PaginatedResponse(
            content=[AuditLog(**self._snake_case_keys(a)) for a in response['content']],
            page=response['page'],
            size=response['size'],
            total_elements=response['totalElements'],
            total_pages=response['totalPages']
        )
    
    # ==================== Internal HTTP Methods ====================
    
    def _get(self, path: str) -> Any:
        """Make a GET request with retry logic."""
        return self._execute_with_retry(lambda: self._raw_request('GET', path))
    
    def _post(self, path: str, data: Any) -> Any:
        """Make a POST request with retry logic."""
        return self._execute_with_retry(lambda: self._raw_request('POST', path, data))
    
    def _put(self, path: str, data: Any) -> Any:
        """Make a PUT request with retry logic."""
        return self._execute_with_retry(lambda: self._raw_request('PUT', path, data))
    
    def _delete(self, path: str) -> None:
        """Make a DELETE request with retry logic."""
        self._execute_with_retry(lambda: self._raw_request('DELETE', path))
    
    def _download(self, path: str) -> bytes:
        """Download a file with retry logic."""
        return self._execute_with_retry(lambda: self._raw_request('GET', path, return_bytes=True))
    
    def _get_paginated(self, path: str, page: int, size: int) -> Any:
        """Make a paginated GET request."""
        separator = '&' if '?' in path else '?'
        paginated_path = f'{path}{separator}page={page}&size={size}'
        return self._get(paginated_path)
    
    def _raw_request(self, method: str, path: str, data: Any = None, return_bytes: bool = False) -> Any:
        """Make a raw HTTP request."""
        url = f'{self.base_url}{path}'

        # SECURITY: urllib accepts non-HTTP schemes (file://, gopher://...) which
        # could read arbitrary local files. Enforce an http/https allowlist.
        parsed_url = urllib.parse.urlparse(url)
        if parsed_url.scheme not in ('http', 'https'):
            raise SmartCampusError(
                f'Unsupported URL scheme: {parsed_url.scheme!r}. Only http/https are allowed.'
            )

        headers = {
            'Accept': 'application/json',
        }
        
        if self.access_token:
            headers['Authorization'] = f'Bearer {self.access_token}'
        
        body = None
        if data is not None:
            headers['Content-Type'] = 'application/json'
            body = json.dumps(data).encode('utf-8')
        
        request = Request(url, data=body, headers=headers, method=method)
        
        try:
            response = urlopen(request, timeout=self.request_timeout)  # nosemgrep: python.lang.security.audit.dynamic-urllib-use-detected.dynamic-urllib-use-detected
            # URL is allowlisted to http/https above; file:// and other schemes are rejected.
            
            if return_bytes:
                return response.read()
            
            if response.status == 204:
                return None
            
            response_data = response.read().decode('utf-8')
            if response_data:
                return json.loads(response_data)
            return None
            
        except HTTPError as e:
            error_body = e.read().decode('utf-8')
            error_message = f'Request failed with status: {e.code}'
            
            try:
                error_data = json.loads(error_body)
                if 'message' in error_data:
                    error_message = error_data['message']
            except json.JSONDecodeError:
                pass
            
            raise SmartCampusError(error_message, status_code=e.code, response=error_body)
        
        except URLError as e:
            raise SmartCampusError(f'Connection error: {str(e)}')
    
    def _execute_with_retry(self, operation):
        """Execute an operation with retry logic."""
        last_exception = None
        
        for attempt in range(self.max_retries + 1):
            try:
                return operation()
            except SmartCampusError as e:
                last_exception = e
                
                # Handle 401 - try token refresh
                if e.status_code == 401 and self.refresh_token:
                    try:
                        self.refresh_access_token()
                        continue
                    except SmartCampusError:
                        raise SmartCampusError('Token refresh failed')
                
                # Handle 5xx - retry with exponential backoff
                if e.status_code and e.status_code >= 500 and attempt < self.max_retries:
                    time.sleep(2 ** attempt)
                    continue
                
                raise
        
        raise last_exception
    
    def _snake_case_keys(self, data: Dict[str, Any]) -> Dict[str, Any]:
        """Convert camelCase keys to snake_case."""
        if not isinstance(data, dict):
            return data
        
        result = {}
        for key, value in data.items():
            # Convert camelCase to snake_case
            snake_key = ''
            for i, char in enumerate(key):
                if char.isupper() and i > 0:
                    snake_key += '_'
                snake_key += char.lower()
            result[snake_key] = value
        
        return result


# ==================== Convenience Factory ====================

def create_smartCampus_client(
    base_url: str = "http://localhost:8080/api",
    **kwargs
) -> SmartCampusClient:
    """
    Create a SmartCampus client with the given configuration.
    
    Args:
        base_url: Base URL of the SmartCampus API
        **kwargs: Additional configuration parameters
        
    Returns:
        SmartCampusClient instance
    """
    config = SmartCampusConfig(base_url=base_url, **kwargs)
    return SmartCampusClient(config)


# ==================== Module Exports ====================

__all__ = [
    'SmartCampusClient',
    'SmartCampusConfig',
    'SmartCampusError',
    'AuthResponse',
    'User',
    'Department',
    'Filiere',
    'Accreditation',
    'Etape',
    'Module',
    'ElementDeModule',
    'ActivitePedagogique',
    'Enseignant',
    'Diplome',
    'AnneeUniversitaire',
    'PeriodeEnseignement',
    'Reunion',
    'Coordination',
    'AffectationEnseignement',
    'DashboardStats',
    'SearchResult',
    'Notification',
    'AuditLog',
    'PaginatedResponse',
    'CreateDepartmentRequest',
    'CreateFiliereRequest',
    'CreateModuleRequest',
    'CreateEnseignantPermanentRequest',
    'CreateEnseignantVacataireRequest',
    'create_smartCampus_client',
]
