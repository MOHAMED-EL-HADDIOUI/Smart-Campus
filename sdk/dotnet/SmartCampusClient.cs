using System.Net.Http.Json;
using System.Text.Json;
using System.Text.Json.Serialization;

namespace SmartCampus.SDK;

/// <summary>
/// SmartCampus .NET SDK client for the SmartCampus PaaS Platform.
/// </summary>
public class SmartCampusClient : IDisposable
{
    private readonly HttpClient _httpClient;
    private readonly string _baseUrl;
    private readonly int _maxRetries;
    private string? _accessToken;
    private string? _refreshToken;
    private bool _disposed;

    /// <summary>
    /// Initialize a new SmartCampusClient.
    /// </summary>
    /// <param name="baseUrl">The base URL of the SmartCampus API.</param>
    /// <param name="maxRetries">Maximum number of retries for failed requests.</param>
    public SmartCampusClient(string baseUrl, int maxRetries = 3)
    {
        _baseUrl = baseUrl.TrimEnd('/');
        _maxRetries = maxRetries;
        _httpClient = new HttpClient
        {
            Timeout = TimeSpan.FromSeconds(30)
        };
    }

    // ==================== Authentication ====================

    /// <summary>
    /// Authenticate a user and store JWT tokens.
    /// </summary>
    public async Task<AuthResponse> AuthenticateAsync(string username, string password)
    {
        var body = new { username, password };
        var response = await PostAsync<AuthResponse>("/auth/login", body);
        _accessToken = response.AccessToken;
        _refreshToken = response.RefreshToken;
        return response;
    }

    /// <summary>
    /// Refresh the access token.
    /// </summary>
    public async Task<AuthResponse> RefreshAccessTokenAsync()
    {
        if (string.IsNullOrEmpty(_refreshToken))
            throw new SmartCampusException("No refresh token available.");

        var body = new { refreshToken = _refreshToken };
        var response = await PostAsync<AuthResponse>("/auth/refresh", body);
        _accessToken = response.AccessToken;
        _refreshToken = response.RefreshToken;
        return response;
    }

    /// <summary>
    /// Get the current user's profile.
    /// </summary>
    public async Task<User> GetProfileAsync()
    {
        return await GetAsync<User>("/auth/me");
    }

    /// <summary>
    /// Clear stored authentication tokens.
    /// </summary>
    public void Logout()
    {
        _accessToken = null;
        _refreshToken = null;
    }

    // ==================== Departments ====================

    /// <summary>
    /// List all departments with pagination.
    /// </summary>
    public async Task<PaginatedResponse<Department>> GetDepartmentsAsync(int page = 0, int size = 20)
    {
        return await GetPaginatedAsync<Department>($"/departements?page={page}&size={size}");
    }

    /// <summary>
    /// Get a department by ID.
    /// </summary>
    public async Task<Department> GetDepartmentAsync(long id)
    {
        return await GetAsync<Department>($"/departements/{id}");
    }

    /// <summary>
    /// Create a new department.
    /// </summary>
    public async Task<Department> CreateDepartmentAsync(string nom)
    {
        return await PostAsync<Department>("/departements", new { nom });
    }

    /// <summary>
    /// Update a department.
    /// </summary>
    public async Task<Department> UpdateDepartmentAsync(long id, string nom)
    {
        return await PutAsync<Department>($"/departements/{id}", new { nom });
    }

    /// <summary>
    /// Delete a department.
    /// </summary>
    public async Task DeleteDepartmentAsync(long id)
    {
        await DeleteAsync($"/departements/{id}");
    }

    // ==================== Filieres ====================

    /// <summary>
    /// List all programs with pagination.
    /// </summary>
    public async Task<PaginatedResponse<Filiere>> GetFilieresAsync(int page = 0, int size = 20)
    {
        return await GetPaginatedAsync<Filiere>($"/filieres?page={page}&size={size}");
    }

    /// <summary>
    /// Get programs by department.
    /// </summary>
    public async Task<List<Filiere>> GetFilieresByDepartmentAsync(long departmentId)
    {
        return await GetListAsync<Filiere>($"/filieres/by-departement/{departmentId}");
    }

    /// <summary>
    /// Create a new program.
    /// </summary>
    public async Task<Filiere> CreateFiliereAsync(string titre, long departementId)
    {
        return await PostAsync<Filiere>("/filieres", new { titre, departementId });
    }

    // ==================== Accreditations ====================

    /// <summary>
    /// List all accreditations with pagination.
    /// </summary>
    public async Task<PaginatedResponse<Accreditation>> GetAccreditationsAsync(int page = 0, int size = 20)
    {
        return await GetPaginatedAsync<Accreditation>($"/accreditations?page={page}&size={size}");
    }

    /// <summary>
    /// Get accreditations by program.
    /// </summary>
    public async Task<List<Accreditation>> GetAccreditationsByFiliereAsync(long filiereId)
    {
        return await GetListAsync<Accreditation>($"/accreditations/by-filiere/{filiereId}");
    }

    // ==================== Modules ====================

    /// <summary>
    /// List all modules with pagination.
    /// </summary>
    public async Task<PaginatedResponse<Module>> GetModulesAsync(int page = 0, int size = 20)
    {
        return await GetPaginatedAsync<Module>($"/modules?page={page}&size={size}");
    }

    /// <summary>
    /// Get modules by accreditation.
    /// </summary>
    public async Task<List<Module>> GetModulesByAccreditationAsync(long accreditationId)
    {
        return await GetListAsync<Module>($"/modules/by-accreditation/{accreditationId}");
    }

    /// <summary>
    /// Create a new module.
    /// </summary>
    public async Task<Module> CreateModuleAsync(string titre, string description, long accreditationId)
    {
        return await PostAsync<Module>("/modules", new { titre, description, accreditationId });
    }

    // ==================== Teachers ====================

    /// <summary>
    /// List all teachers with pagination.
    /// </summary>
    public async Task<PaginatedResponse<Enseignant>> GetEnseignantsAsync(int page = 0, int size = 20)
    {
        return await GetPaginatedAsync<Enseignant>($"/enseignants?page={page}&size={size}");
    }

    /// <summary>
    /// Get all permanent teachers.
    /// </summary>
    public async Task<List<Enseignant>> GetPermanentTeachersAsync()
    {
        return await GetListAsync<Enseignant>("/enseignants/permanent");
    }

    /// <summary>
    /// Get all adjunct teachers.
    /// </summary>
    public async Task<List<Enseignant>> GetVacataireTeachersAsync()
    {
        return await GetListAsync<Enseignant>("/enseignants/vacataire");
    }

    /// <summary>
    /// Search teachers by name or email.
    /// </summary>
    public async Task<List<Enseignant>> SearchTeachersAsync(string query)
    {
        return await GetListAsync<Enseignant>($"/enseignants/search?q={Uri.EscapeDataString(query)}");
    }

    // ==================== Dashboard ====================

    /// <summary>
    /// Get dashboard statistics.
    /// </summary>
    public async Task<DashboardStats> GetDashboardStatsAsync()
    {
        return await GetAsync<DashboardStats>("/dashboard/stats");
    }

    // ==================== Search ====================

    /// <summary>
    /// Search across all entities.
    /// </summary>
    public async Task<List<SearchResult>> GlobalSearchAsync(string query)
    {
        return await GetListAsync<SearchResult>($"/search?q={Uri.EscapeDataString(query)}");
    }

    // ==================== Internal HTTP Methods ====================

    private async Task<T> GetAsync<T>(string path)
    {
        return await ExecuteWithRetryAsync(async () =>
        {
            var request = new HttpRequestMessage(HttpMethod.Get, _baseUrl + path);
            request.Headers.Add("Accept", "application/json");
            if (!string.IsNullOrEmpty(_accessToken))
                request.Headers.Add("Authorization", $"Bearer {_accessToken}");

            var response = await _httpClient.SendAsync(request);
            return await HandleResponseAsync<T>(response);
        });
    }

    private async Task<T> PostAsync<T>(string path, object body)
    {
        return await ExecuteWithRetryAsync(async () =>
        {
            var request = new HttpRequestMessage(HttpMethod.Post, _baseUrl + path)
            {
                Content = JsonContent.Create(body)
            };
            request.Headers.Add("Accept", "application/json");
            if (!string.IsNullOrEmpty(_accessToken))
                request.Headers.Add("Authorization", $"Bearer {_accessToken}");

            var response = await _httpClient.SendAsync(request);
            return await HandleResponseAsync<T>(response);
        });
    }

    private async Task<T> PutAsync<T>(string path, object body)
    {
        return await ExecuteWithRetryAsync(async () =>
        {
            var request = new HttpRequestMessage(HttpMethod.Put, _baseUrl + path)
            {
                Content = JsonContent.Create(body)
            };
            request.Headers.Add("Accept", "application/json");
            if (!string.IsNullOrEmpty(_accessToken))
                request.Headers.Add("Authorization", $"Bearer {_accessToken}");

            var response = await _httpClient.SendAsync(request);
            return await HandleResponseAsync<T>(response);
        });
    }

    private async Task DeleteAsync(string path)
    {
        await ExecuteWithRetryAsync(async () =>
        {
            var request = new HttpRequestMessage(HttpMethod.Delete, _baseUrl + path);
            if (!string.IsNullOrEmpty(_accessToken))
                request.Headers.Add("Authorization", $"Bearer {_accessToken}");

            var response = await _httpClient.SendAsync(request);
            if (!response.IsSuccessStatusCode && response.StatusCode != System.Net.HttpStatusCode.NoContent)
            {
                var error = await response.Content.ReadAsStringAsync();
                throw new SmartCampusException($"Delete failed: {response.StatusCode}", (int)response.StatusCode);
            }
        });
    }

    private async Task<PaginatedResponse<T>> GetPaginatedAsync<T>(string path)
    {
        return await GetAsync<PaginatedResponse<T>>(path);
    }

    private async Task<List<T>> GetListAsync<T>(string path)
    {
        return await GetAsync<List<T>>(path);
    }

    private async Task<T> HandleResponseAsync<T>(HttpResponseMessage response)
    {
        var content = await response.Content.ReadAsStringAsync();

        if (response.IsSuccessStatusCode)
        {
            if (response.StatusCode == System.Net.HttpStatusCode.NoContent)
                return default!;

            return JsonSerializer.Deserialize<T>(content, new JsonSerializerOptions
            {
                PropertyNameCaseInsensitive = true
            })!;
        }

        string message = $"Request failed: {response.StatusCode}";
        try
        {
            var error = JsonSerializer.Deserialize<ErrorResponse>(content, new JsonSerializerOptions
            {
                PropertyNameCaseInsensitive = true
            });
            if (error?.Message != null)
                message = error.Message;
        }
        catch { }

        throw new SmartCampusException(message, (int)response.StatusCode);
    }

    private async Task<T> ExecuteWithRetryAsync<T>(Func<Task<T>> operation)
    {
        Exception? lastException = null;

        for (int attempt = 0; attempt <= _maxRetries; attempt++)
        {
            try
            {
                return await operation();
            }
            catch (SmartCampusException ex)
            {
                lastException = ex;

                if (ex.StatusCode == 401 && !string.IsNullOrEmpty(_refreshToken))
                {
                    try
                    {
                        await RefreshAccessTokenAsync();
                        continue;
                    }
                    catch
                    {
                        throw new SmartCampusException("Token refresh failed");
                    }
                }

                if (ex.StatusCode >= 500 && attempt < _maxRetries)
                {
                    await Task.Delay((int)Math.Pow(2, attempt) * 1000);
                    continue;
                }

                throw;
            }
        }

        throw lastException!;
    }

    public void Dispose()
    {
        if (!_disposed)
        {
            _httpClient?.Dispose();
            _disposed = true;
        }
        GC.SuppressFinalize(this);
    }
}

// ==================== Entity Types ====================

public class AuthResponse
{
    [JsonPropertyName("accessToken")]
    public string AccessToken { get; set; } = string.Empty;

    [JsonPropertyName("refreshToken")]
    public string RefreshToken { get; set; } = string.Empty;

    [JsonPropertyName("tokenType")]
    public string TokenType { get; set; } = string.Empty;

    [JsonPropertyName("expiresIn")]
    public long ExpiresIn { get; set; }
}

public class User
{
    [JsonPropertyName("id")]
    public long Id { get; set; }

    [JsonPropertyName("username")]
    public string Username { get; set; } = string.Empty;

    [JsonPropertyName("email")]
    public string Email { get; set; } = string.Empty;

    [JsonPropertyName("firstName")]
    public string FirstName { get; set; } = string.Empty;

    [JsonPropertyName("lastName")]
    public string LastName { get; set; } = string.Empty;

    [JsonPropertyName("role")]
    public string Role { get; set; } = string.Empty;

    [JsonPropertyName("enabled")]
    public bool Enabled { get; set; }

    [JsonPropertyName("createdAt")]
    public string CreatedAt { get; set; } = string.Empty;

    [JsonPropertyName("updatedAt")]
    public string UpdatedAt { get; set; } = string.Empty;
}

public class Department
{
    [JsonPropertyName("id")]
    public long Id { get; set; }

    [JsonPropertyName("nom")]
    public string Nom { get; set; } = string.Empty;

    [JsonPropertyName("createdAt")]
    public string CreatedAt { get; set; } = string.Empty;

    [JsonPropertyName("updatedAt")]
    public string UpdatedAt { get; set; } = string.Empty;
}

public class Filiere
{
    [JsonPropertyName("id")]
    public long Id { get; set; }

    [JsonPropertyName("titre")]
    public string Titre { get; set; } = string.Empty;

    [JsonPropertyName("departementId")]
    public long DepartementId { get; set; }

    [JsonPropertyName("createdAt")]
    public string CreatedAt { get; set; } = string.Empty;

    [JsonPropertyName("updatedAt")]
    public string UpdatedAt { get; set; } = string.Empty;
}

public class Accreditation
{
    [JsonPropertyName("id")]
    public long Id { get; set; }

    [JsonPropertyName("dateDebut")]
    public string DateDebut { get; set; } = string.Empty;

    [JsonPropertyName("dateFin")]
    public string DateFin { get; set; } = string.Empty;

    [JsonPropertyName("filiereId")]
    public long FiliereId { get; set; }
}

public class Module
{
    [JsonPropertyName("id")]
    public long Id { get; set; }

    [JsonPropertyName("titre")]
    public string Titre { get; set; } = string.Empty;

    [JsonPropertyName("description")]
    public string Description { get; set; } = string.Empty;

    [JsonPropertyName("accreditationId")]
    public long AccreditationId { get; set; }
}

public class Enseignant
{
    [JsonPropertyName("id")]
    public long Id { get; set; }

    [JsonPropertyName("nom")]
    public string Nom { get; set; } = string.Empty;

    [JsonPropertyName("prenom")]
    public string Prenom { get; set; } = string.Empty;

    [JsonPropertyName("email")]
    public string Email { get; set; } = string.Empty;

    [JsonPropertyName("type")]
    public string Type { get; set; } = string.Empty;

    [JsonPropertyName("grade")]
    public string? Grade { get; set; }

    [JsonPropertyName("codeCIN")]
    public string? CodeCIN { get; set; }
}

public class DashboardStats
{
    [JsonPropertyName("totalDepartments")]
    public int TotalDepartments { get; set; }

    [JsonPropertyName("totalPrograms")]
    public int TotalPrograms { get; set; }

    [JsonPropertyName("totalModules")]
    public int TotalModules { get; set; }

    [JsonPropertyName("totalTeachers")]
    public int TotalTeachers { get; set; }

    [JsonPropertyName("activeAccreditations")]
    public int ActiveAccreditations { get; set; }

    [JsonPropertyName("upcomingActivities")]
    public int UpcomingActivities { get; set; }
}

public class SearchResult
{
    [JsonPropertyName("entityType")]
    public string EntityType { get; set; } = string.Empty;

    [JsonPropertyName("entityId")]
    public long EntityId { get; set; }

    [JsonPropertyName("name")]
    public string Name { get; set; } = string.Empty;

    [JsonPropertyName("description")]
    public string Description { get; set; } = string.Empty;
}

public class PaginatedResponse<T>
{
    [JsonPropertyName("content")]
    public List<T> Content { get; set; } = new();

    [JsonPropertyName("page")]
    public int Page { get; set; }

    [JsonPropertyName("size")]
    public int Size { get; set; }

    [JsonPropertyName("totalElements")]
    public long TotalElements { get; set; }

    [JsonPropertyName("totalPages")]
    public int TotalPages { get; set; }
}

public class ErrorResponse
{
    [JsonPropertyName("message")]
    public string Message { get; set; } = string.Empty;
}

public class SmartCampusException : Exception
{
    public int StatusCode { get; }

    public SmartCampusException(string message, int statusCode = 0)
        : base(message)
    {
        StatusCode = statusCode;
    }
}
