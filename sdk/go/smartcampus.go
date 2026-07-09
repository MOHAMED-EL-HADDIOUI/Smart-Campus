// Package smartcampus provides a Go client for the SmartCampus PaaS Platform.
//
// Features:
//   - Full type definitions for all entities
//   - Builder pattern for configuration
//   - Automatic JWT token management
//   - Retry logic with exponential backoff
//   - Pagination support
//   - Comprehensive error handling
package smartcampus

import (
	"bytes"
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"net/url"
	"time"
)

// Version is the SDK version
const Version = "4.0.0"

// Config holds the client configuration
type Config struct {
	BaseURL        string
	MaxRetries     int
	RequestTimeout time.Duration
	ConnectTimeout time.Duration
}

// DefaultConfig returns a default configuration
func DefaultConfig() Config {
	return Config{
		BaseURL:        "http://localhost:8080/api",
		MaxRetries:     3,
		RequestTimeout: 30 * time.Second,
		ConnectTimeout: 10 * time.Second,
	}
}

// Client is the SmartCampus API client
type Client struct {
	config      Config
	httpClient  *http.Client
	accessToken string
	refreshToken string
}

// NewClient creates a new SmartCampus client
func NewClient(baseURL string) *Client {
	config := DefaultConfig()
	config.BaseURL = baseURL

	return &Client{
		config: config,
		httpClient: &http.Client{
			Timeout: config.ConnectTimeout,
		},
	}
}

// NewClientWithConfig creates a new SmartCampus client with custom configuration
func NewClientWithConfig(config Config) *Client {
	return &Client{
		config: config,
		httpClient: &http.Client{
			Timeout: config.ConnectTimeout,
		},
	}
}

// ==================== Entity Types ====================

// AuthResponse represents the authentication response
type AuthResponse struct {
	AccessToken  string `json:"accessToken"`
	RefreshToken string `json:"refreshToken"`
	TokenType    string `json:"tokenType"`
	ExpiresIn    int64  `json:"expiresIn"`
}

// User represents a user entity
type User struct {
	ID        int64  `json:"id"`
	Username  string `json:"username"`
	Email     string `json:"email"`
	FirstName string `json:"firstName"`
	LastName  string `json:"lastName"`
	Role      string `json:"role"`
	Enabled   bool   `json:"enabled"`
	CreatedAt string `json:"createdAt"`
	UpdatedAt string `json:"updatedAt"`
}

// Department represents a department entity
type Department struct {
	ID        int64  `json:"id"`
	Nom       string `json:"nom"`
	CreatedAt string `json:"createdAt"`
	UpdatedAt string `json:"updatedAt"`
}

// Filiere represents a program entity
type Filiere struct {
	ID            int64  `json:"id"`
	Titre         string `json:"titre"`
	DepartementID int64  `json:"departementId"`
	CreatedAt     string `json:"createdAt"`
	UpdatedAt     string `json:"updatedAt"`
}

// Accreditation represents an accreditation entity
type Accreditation struct {
	ID         int64  `json:"id"`
	DateDebut  string `json:"dateDebut"`
	DateFin    string `json:"dateFin"`
	FiliereID  int64  `json:"filiereId"`
}

// Etape represents a stage entity
type Etape struct {
	ID              int64  `json:"id"`
	Intitule        string `json:"intitule"`
	Abreviation     string `json:"abreviation"`
	AccreditationID int64  `json:"accreditationId"`
}

// Module represents a module entity
type Module struct {
	ID              int64  `json:"id"`
	Titre           string `json:"titre"`
	Description     string `json:"description"`
	AccreditationID int64  `json:"accreditationId"`
}

// ElementDeModule represents a module element entity
type ElementDeModule struct {
	ID       int64  `json:"id"`
	Titre    string `json:"titre"`
	ModuleID int64  `json:"moduleId"`
}

// ActivitePedagogique represents a pedagogical activity entity
type ActivitePedagogique struct {
	ID                  int64  `json:"id"`
	Type                string `json:"type"`
	VolumeHoraire       int    `json:"volumeHoraire"`
	ElementDeModuleID   int64  `json:"elementDeModuleId"`
}

// Enseignant represents a teacher entity
type Enseignant struct {
	ID      int64  `json:"id"`
	Nom     string `json:"nom"`
	Prenom  string `json:"prenom"`
	Email   string `json:"email"`
	Type    string `json:"type"`
	Grade   string `json:"grade,omitempty"`
	CodeCIN string `json:"codeCIN,omitempty"`
}

// Diplome represents a diploma entity
type Diplome struct {
	ID                    int64  `json:"id"`
	AnneeObtention        int    `json:"anneeObtention"`
	Type                  string `json:"type"`
	EnseignantVacataireID int64  `json:"enseignantVacataireId"`
}

// AnneeUniversitaire represents an academic year entity
type AnneeUniversitaire struct {
	ID        int64  `json:"id"`
	Libelle   string `json:"libelle"`
	DateDebut string `json:"dateDebut"`
	DateFin   string `json:"dateFin"`
}

// PeriodeEnseignement represents a teaching period entity
type PeriodeEnseignement struct {
	ID                    int64  `json:"id"`
	Libelle               string `json:"libelle"`
	DateDebut             string `json:"dateDebut"`
	DateFin               string `json:"dateFin"`
	AnneeUniversitaireID  int64  `json:"anneeUniversitaireId"`
}

// Reunion represents a meeting entity
type Reunion struct {
	ID                    int64  `json:"id"`
	DateReunion           string `json:"dateReunion"`
	Lieu                  string `json:"lieu"`
	AnneeUniversitaireID  int64  `json:"anneeUniversitaireId"`
}

// Coordination represents a coordination entity
type Coordination struct {
	ID                    int64  `json:"id"`
	DateDebut             string `json:"dateDebut"`
	DateFin               string `json:"dateFin"`
	ModuleID              int64  `json:"moduleId"`
	EnseignantID          int64  `json:"enseignantId"`
	AnneeUniversitaireID  int64  `json:"anneeUniversitaireId"`
}

// AffectationEnseignement represents a teaching assignment entity
type AffectationEnseignement struct {
	ID                        int64  `json:"id"`
	DateDebut                 string `json:"dateDebut"`
	DateFin                   string `json:"dateFin"`
	ActivitePedagogiqueID     int64  `json:"activitePedagogiqueId"`
	EnseignantID              int64  `json:"enseignantId"`
	AnneeUniversitaireID      int64  `json:"anneeUniversitaireId"`
}

// DashboardStats represents dashboard statistics
type DashboardStats struct {
	TotalDepartments      int `json:"totalDepartments"`
	TotalPrograms         int `json:"totalPrograms"`
	TotalModules          int `json:"totalModules"`
	TotalTeachers         int `json:"totalTeachers"`
	ActiveAccreditations  int `json:"activeAccreditations"`
	UpcomingActivities    int `json:"upcomingActivities"`
}

// SearchResult represents a search result entity
type SearchResult struct {
	EntityType string `json:"entityType"`
	EntityID   int64  `json:"entityId"`
	Name       string `json:"name"`
	Description string `json:"description"`
}

// Notification represents a notification entity
type Notification struct {
	ID        int64  `json:"id"`
	Message   string `json:"message"`
	Read      bool   `json:"read"`
	CreatedAt string `json:"createdAt"`
}

// AuditLog represents an audit log entity
type AuditLog struct {
	ID          int64  `json:"id"`
	EntityName  string `json:"entityName"`
	Action      string `json:"action"`
	PerformedBy string `json:"performedBy"`
	Timestamp   string `json:"timestamp"`
}

// PaginatedResponse represents a paginated response
type PaginatedResponse[T any] struct {
	Content      []T   `json:"content"`
	Page         int   `json:"page"`
	Size         int   `json:"size"`
	TotalElements int64 `json:"totalElements"`
	TotalPages   int   `json:"totalPages"`
}

// SmartCampusError represents an API error
type SmartCampusError struct {
	Message    string
	StatusCode int
	Response   interface{}
}

func (e *SmartCampusError) Error() string {
	return fmt.Sprintf("SmartCampus API error %d: %s", e.StatusCode, e.Message)
}

// ==================== Authentication ====================

// Authenticate logs in a user and stores JWT tokens
func (c *Client) Authenticate(username, password string) (*AuthResponse, error) {
	body := map[string]string{
		"username": username,
		"password": password,
	}

	var response AuthResponse
	err := c.post("/auth/login", body, &response)
	if err != nil {
		return nil, err
	}

	c.accessToken = response.AccessToken
	c.refreshToken = response.RefreshToken

	return &response, nil
}

// RefreshAccessToken refreshes the access token
func (c *Client) RefreshAccessToken() (*AuthResponse, error) {
	if c.refreshToken == "" {
		return nil, &SmartCampusError{Message: "No refresh token available"}
	}

	body := map[string]string{
		"refreshToken": c.refreshToken,
	}

	var response AuthResponse
	err := c.post("/auth/refresh", body, &response)
	if err != nil {
		return nil, err
	}

	c.accessToken = response.AccessToken
	c.refreshToken = response.RefreshToken

	return &response, nil
}

// GetProfile gets the current user's profile
func (c *Client) GetProfile() (*User, error) {
	var user User
	err := c.get("/auth/me", &user)
	return &user, err
}

// Logout clears stored authentication tokens
func (c *Client) Logout() {
	c.accessToken = ""
	c.refreshToken = ""
}

// ==================== Departments ====================

// GetDepartments lists all departments with pagination
func (c *Client) GetDepartments(page, size int) (*PaginatedResponse[Department], error) {
	var response PaginatedResponse[Department]
	path := fmt.Sprintf("/departements?page=%d&size=%d", page, size)
	err := c.get(path, &response)
	return &response, err
}

// GetDepartment gets a department by ID
func (c *Client) GetDepartment(id int64) (*Department, error) {
	var dept Department
	err := c.get(fmt.Sprintf("/departements/%d", id), &dept)
	return &dept, err
}

// CreateDepartment creates a new department
func (c *Client) CreateDepartment(nom string) (*Department, error) {
	body := map[string]string{"nom": nom}
	var dept Department
	err := c.post("/departements", body, &dept)
	return &dept, err
}

// UpdateDepartment updates a department
func (c *Client) UpdateDepartment(id int64, nom string) (*Department, error) {
	body := map[string]string{"nom": nom}
	var dept Department
	err := c.put(fmt.Sprintf("/departements/%d", id), body, &dept)
	return &dept, err
}

// DeleteDepartment deletes a department
func (c *Client) DeleteDepartment(id int64) error {
	return c.delete(fmt.Sprintf("/departements/%d", id))
}

// ==================== Filieres ====================

// GetFilieres lists all programs with pagination
func (c *Client) GetFilieres(page, size int) (*PaginatedResponse[Filiere], error) {
	var response PaginatedResponse[Filiere]
	path := fmt.Sprintf("/filieres?page=%d&size=%d", page, size)
	err := c.get(path, &response)
	return &response, err
}

// GetFilieresByDepartment gets programs by department
func (c *Client) GetFilieresByDepartment(departmentID int64) ([]Filiere, error) {
	var filieres []Filiere
	err := c.get(fmt.Sprintf("/filieres/by-departement/%d", departmentID), &filieres)
	return filieres, err
}

// CreateFiliere creates a new program
func (c *Client) CreateFiliere(titre string, departmentID int64) (*Filiere, error) {
	body := map[string]interface{}{
		"titre":         titre,
		"departementId": departmentID,
	}
	var filiere Filiere
	err := c.post("/filieres", body, &filiere)
	return &filiere, err
}

// ==================== Modules ====================

// GetModules lists all modules with pagination
func (c *Client) GetModules(page, size int) (*PaginatedResponse[Module], error) {
	var response PaginatedResponse[Module]
	path := fmt.Sprintf("/modules?page=%d&size=%d", page, size)
	err := c.get(path, &response)
	return &response, err
}

// GetModulesByAccreditation gets modules by accreditation
func (c *Client) GetModulesByAccreditation(accreditationID int64) ([]Module, error) {
	var modules []Module
	err := c.get(fmt.Sprintf("/modules/by-accreditation/%d", accreditationID), &modules)
	return modules, err
}

// CreateModule creates a new module
func (c *Client) CreateModule(titre, description string, accreditationID int64) (*Module, error) {
	body := map[string]interface{}{
		"titre":           titre,
		"description":     description,
		"accreditationId": accreditationID,
	}
	var module Module
	err := c.post("/modules", body, &module)
	return &module, err
}

// ==================== Teachers ====================

// GetEnseignants lists all teachers with pagination
func (c *Client) GetEnseignants(page, size int) (*PaginatedResponse[Enseignant], error) {
	var response PaginatedResponse[Enseignant]
	path := fmt.Sprintf("/enseignants?page=%d&size=%d", page, size)
	err := c.get(path, &response)
	return &response, err
}

// GetPermanentTeachers gets all permanent teachers
func (c *Client) GetPermanentTeachers() ([]Enseignant, error) {
	var teachers []Enseignant
	err := c.get("/enseignants/permanent", &teachers)
	return teachers, err
}

// GetVacataireTeachers gets all adjunct teachers
func (c *Client) GetVacataireTeachers() ([]Enseignant, error) {
	var teachers []Enseignant
	err := c.get("/enseignants/vacataire", &teachers)
	return teachers, err
}

// SearchTeachers searches teachers by name or email
func (c *Client) SearchTeachers(query string) ([]Enseignant, error) {
	var teachers []Enseignant
	err := c.get(fmt.Sprintf("/enseignants/search?q=%s", url.QueryEscape(query)), &teachers)
	return teachers, err
}

// ==================== Dashboard ====================

// GetDashboardStats gets dashboard statistics
func (c *Client) GetDashboardStats() (*DashboardStats, error) {
	var stats DashboardStats
	err := c.get("/dashboard/stats", &stats)
	return &stats, err
}

// ==================== Search ====================

// GlobalSearch searches across all entities
func (c *Client) GlobalSearch(query string) ([]SearchResult, error) {
	var results []SearchResult
	err := c.get(fmt.Sprintf("/search?q=%s", url.QueryEscape(query)), &results)
	return results, err
}

// ==================== Internal HTTP Methods ====================

func (c *Client) get(path string, result interface{}) error {
	return c.executeWithRetry(func() error {
		req, err := http.NewRequest("GET", c.config.BaseURL+path, nil)
		if err != nil {
			return err
		}
		return c.doRequest(req, result)
	})
}

func (c *Client) post(path string, body interface{}, result interface{}) error {
	return c.executeWithRetry(func() error {
		jsonBody, err := json.Marshal(body)
		if err != nil {
			return err
		}

		req, err := http.NewRequest("POST", c.config.BaseURL+path, bytes.NewBuffer(jsonBody))
		if err != nil {
			return err
		}
		req.Header.Set("Content-Type", "application/json")
		return c.doRequest(req, result)
	})
}

func (c *Client) put(path string, body interface{}, result interface{}) error {
	return c.executeWithRetry(func() error {
		jsonBody, err := json.Marshal(body)
		if err != nil {
			return err
		}

		req, err := http.NewRequest("PUT", c.config.BaseURL+path, bytes.NewBuffer(jsonBody))
		if err != nil {
			return err
		}
		req.Header.Set("Content-Type", "application/json")
		return c.doRequest(req, result)
	})
}

func (c *Client) delete(path string) error {
	return c.executeWithRetry(func() error {
		req, err := http.NewRequest("DELETE", c.config.BaseURL+path, nil)
		if err != nil {
			return err
		}
		return c.doRequest(req, nil)
	})
}

func (c *Client) doRequest(req *http.Request, result interface{}) error {
	req.Header.Set("Accept", "application/json")
	if c.accessToken != "" {
		req.Header.Set("Authorization", "Bearer "+c.accessToken)
	}

	resp, err := c.httpClient.Do(req)
	if err != nil {
		return err
	}
	defer resp.Body.Close()

	body, err := io.ReadAll(resp.Body)
	if err != nil {
		return err
	}

	if resp.StatusCode >= 400 {
		var errorResponse struct {
			Message string `json:"message"`
		}
		json.Unmarshal(body, &errorResponse)
		return &SmartCampusError{
			Message:    errorResponse.Message,
			StatusCode: resp.StatusCode,
		}
	}

	if result != nil && len(body) > 0 {
		return json.Unmarshal(body, result)
	}

	return nil
}

func (c *Client) executeWithRetry(operation func() error) error {
	var lastErr error

	for attempt := 0; attempt <= c.config.MaxRetries; attempt++ {
		err := operation()
		if err == nil {
			return nil
		}

		lastErr = err

		if smartCampusErr, ok := err.(*SmartCampusError); ok {
			// Handle 401 - try token refresh
			if smartCampusErr.StatusCode == 401 && c.refreshToken != "" {
				refreshErr := c.refreshAccessTokenInternal()
				if refreshErr == nil {
					continue
				}
			}

			// Handle 5xx - retry with backoff
			if smartCampusErr.StatusCode >= 500 && attempt < c.config.MaxRetries {
				time.Sleep(time.Duration(1<<uint(attempt)) * time.Second)
				continue
			}
		}

		return err
	}

	return lastErr
}

func (c *Client) refreshAccessTokenInternal() error {
	if c.refreshToken == "" {
		return fmt.Errorf("no refresh token")
	}

	body := map[string]string{
		"refreshToken": c.refreshToken,
	}

	var response AuthResponse
	err := c.post("/auth/refresh", body, &response)
	if err != nil {
		return err
	}

	c.accessToken = response.AccessToken
	c.refreshToken = response.RefreshToken

	return nil
}
