package fr.smartcampus.integration;

import fr.smartcampus.domain.entity.User;
import fr.smartcampus.infrastructure.persistence.repository.UserRepository;
import fr.smartcampus.shared.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthenticationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .username("testuser")
                .password(passwordEncoder.encode("TestPass123!"))
                .email("test@example.com")
                .role(UserRole.TEACHER)
                .build();
        userRepository.save(testUser);
    }

    @Test
    void login_shouldReturnTokens() throws Exception {
        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"testuser\",\"password\":\"TestPass123!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    @Test
    void login_shouldFailWithWrongPassword() throws Exception {
        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"testuser\",\"password\":\"wrongpassword\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_shouldFailWithNonexistentUser() throws Exception {
        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"nonexistent\",\"password\":\"TestPass123!\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void accessProtectedEndpoint_shouldRequireAuthentication() throws Exception {
        mockMvc.perform(get("/v1/departements"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void accessProtectedEndpoint_shouldAllowAuthenticatedUser() throws Exception {
        // First login to get token
        String token = performLogin("testuser", "TestPass123!");

        mockMvc.perform(get("/v1/departements")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    private String performLogin(String username, String password) throws Exception {
        String response = mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // Extract token from response
        return response.contains("accessToken") ?
                response.split("\"accessToken\":\"")[1].split("\"")[0] : "";
    }
}
