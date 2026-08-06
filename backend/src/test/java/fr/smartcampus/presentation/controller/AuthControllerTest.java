package fr.smartcampus.presentation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.application.service.AuthService;
import fr.smartcampus.application.service.UserService;
import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.domain.entity.User;
import fr.smartcampus.infrastructure.security.JwtAuthenticationFilter;
import fr.smartcampus.infrastructure.security.JwtTokenProvider;
import fr.smartcampus.infrastructure.security.RateLimitFilter;
import fr.smartcampus.infrastructure.security.SecurityConfig;
import fr.smartcampus.presentation.dto.auth.LoginRequest;
import fr.smartcampus.presentation.dto.auth.RefreshTokenRequest;
import fr.smartcampus.presentation.dto.auth.RegisterRequest;
import fr.smartcampus.presentation.dto.auth.TokenResponse;
import fr.smartcampus.shared.enums.UserRole;
import fr.smartcampus.shared.dto.response.UserResponse;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@DisplayName("AuthController Tests")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private RateLimitFilter rateLimitFilter;

    @MockBean
    private fr.smartcampus.infrastructure.idempotency.IdempotencyService idempotencyService;

    @MockBean
    private fr.smartcampus.infrastructure.logging.StructuredLogger structuredLogger;

    @BeforeEach
    void passThroughFilters() throws Exception {
        doAnswer(invocation -> {
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());
        doAnswer(invocation -> {
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(rateLimitFilter).doFilter(any(), any(), any());
    }

    @Test
    @DisplayName("Should return 200 with token response on successful login")
    void login_shouldReturnTokenResponse() throws Exception {
        LoginRequest request = new LoginRequest("admin", "password123");
        TokenResponse tokenResponse = TokenResponse.builder()
                .accessToken("access-token")
                .refreshToken("refresh-token")
                .tokenType("Bearer")
                .expiresIn(3600)
                .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(tokenResponse);

        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", is("access-token")))
                .andExpect(jsonPath("$.refreshToken", is("refresh-token")))
                .andExpect(jsonPath("$.tokenType", is("Bearer")));
    }

    @Test
    @DisplayName("Should return 400 on login with blank username")
    void login_shouldReturn400WhenUsernameIsBlank() throws Exception {
        LoginRequest request = new LoginRequest("", "password123");

        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 on login with blank password")
    void login_shouldReturn400WhenPasswordIsBlank() throws Exception {
        LoginRequest request = new LoginRequest("admin", "");

        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 200 with token response on successful refresh")
    void refresh_shouldReturnTokenResponse() throws Exception {
        RefreshTokenRequest request = new RefreshTokenRequest("valid-refresh-token");
        TokenResponse tokenResponse = TokenResponse.builder()
                .accessToken("new-access-token")
                .refreshToken("new-refresh-token")
                .tokenType("Bearer")
                .expiresIn(3600)
                .build();

        when(authService.refresh(any(RefreshTokenRequest.class))).thenReturn(tokenResponse);

        mockMvc.perform(post("/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", is("new-access-token")))
                .andExpect(jsonPath("$.refreshToken", is("new-refresh-token")));
    }

    @Test
    @DisplayName("Should return 400 on refresh with blank token")
    void refresh_shouldReturn400WhenTokenIsBlank() throws Exception {
        RefreshTokenRequest request = new RefreshTokenRequest("");
        when(authService.refresh(any(RefreshTokenRequest.class)))
                .thenThrow(new fr.smartcampus.shared.exception.BadRequestException("Invalid refresh token"));

        mockMvc.perform(post("/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 201 on successful registration")
    void register_shouldReturn201() throws Exception {
        RegisterRequest request = new RegisterRequest("newuser", "password123", "new@univ.fr", "Jean", "Dupont");

        mockMvc.perform(post("/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("Should return 400 on registration with invalid email")
    void register_shouldReturn400WhenEmailIsInvalid() throws Exception {
        RegisterRequest request = new RegisterRequest("newuser", "password123", "invalid-email", "Jean", "Dupont");

        mockMvc.perform(post("/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 on registration with short username")
    void register_shouldReturn400WhenUsernameIsTooShort() throws Exception {
        RegisterRequest request = new RegisterRequest("ab", "password123", "new@univ.fr", "Jean", "Dupont");

        mockMvc.perform(post("/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 on registration with short password")
    void register_shouldReturn400WhenPasswordIsTooShort() throws Exception {
        RegisterRequest request = new RegisterRequest("newuser", "short", "new@univ.fr", "Jean", "Dupont");

        mockMvc.perform(post("/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return current user when authenticated")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void getCurrentUser_shouldReturnUser() throws Exception {
        Enseignant enseignant = Enseignant.builder()
                .id(1L)
                .nom("Dupont")
                .prenom("Jean")
                .email("jean.dupont@univ.fr")
                .build();
        User user = User.builder()
                .id(1L)
                .username("admin")
                .email("admin@univ.fr")
                .role(UserRole.ADMIN)
                .enabled(true)
                .enseignant(enseignant)
                .build();
        UserResponse userResponse = UserResponse.builder()
                .id(1L)
                .username("admin")
                .email("admin@univ.fr")
                .firstName("Jean")
                .lastName("Dupont")
                .role(UserRole.ADMIN)
                .enabled(true)
                .build();

        when(userService.getCurrentUser("admin")).thenReturn(user);
        when(userService.toResponse(user)).thenReturn(userResponse);

        mockMvc.perform(get("/v1/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("admin")))
                .andExpect(jsonPath("$.email", is("admin@univ.fr")));
    }
}
