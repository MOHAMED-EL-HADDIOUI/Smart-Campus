package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.PasswordResetToken;
import fr.smartcampus.domain.entity.RefreshToken;
import fr.smartcampus.domain.entity.TokenBlacklist;
import fr.smartcampus.domain.entity.User;
import fr.smartcampus.infrastructure.persistence.repository.*;
import fr.smartcampus.infrastructure.security.JwtTokenProvider;
import fr.smartcampus.presentation.dto.auth.LoginRequest;
import fr.smartcampus.presentation.dto.auth.RefreshTokenRequest;
import fr.smartcampus.presentation.dto.auth.TokenResponse;
import fr.smartcampus.shared.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private AuthenticationManager authenticationManager;
    @Mock private UserRepository userRepository;
    @Mock private EnseignantRepository enseignantRepository;
    @Mock private PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private TokenBlacklistRepository tokenBlacklistRepository;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private EmailService emailService;
    @Mock private fr.smartcampus.infrastructure.security.PasswordPolicy passwordPolicy;

    @Captor private ArgumentCaptor<User> userCaptor;

    private AuthService authService;
    private User testUser;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                authenticationManager, userRepository, enseignantRepository,
                passwordResetTokenRepository, refreshTokenRepository,
                tokenBlacklistRepository, jwtTokenProvider, passwordEncoder, emailService, passwordPolicy
        );

        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .password("encoded_password")
                .email("test@test.com")
                .role(UserRole.TEACHER)
                .enabled(true)
                .failedLoginAttempts(0)
                .accountLockedUntil(null)
                .build();
    }

    @Nested
    @DisplayName("Login")
    class Login {

        @Test
        @DisplayName("should succeed with valid credentials")
        void shouldSucceedWithValidCredentials() {
            LoginRequest request = new LoginRequest("testuser", "correct_password");
            when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(mock(Authentication.class));
            when(jwtTokenProvider.generateAccessToken(any())).thenReturn("access-token");
            when(jwtTokenProvider.generateRefreshToken(any())).thenReturn("refresh-token");
            when(jwtTokenProvider.getJwtExpirationMs()).thenReturn(86400000L);
            when(jwtTokenProvider.getRefreshExpirationMs()).thenReturn(604800000L);

            TokenResponse response = authService.login(request);

            assertThat(response.getAccessToken()).isEqualTo("access-token");
            assertThat(response.getRefreshToken()).isEqualTo("refresh-token");
            assertThat(response.getTokenType()).isEqualTo("Bearer");

            verify(userRepository).save(userCaptor.capture());
            assertThat(userCaptor.getValue().getFailedLoginAttempts()).isZero();
        }

        @Test
        @DisplayName("should fail with wrong password")
        void shouldFailWithWrongPassword() {
            LoginRequest request = new LoginRequest("testuser", "wrong_password");
            when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
            when(authenticationManager.authenticate(any()))
                    .thenThrow(new BadCredentialsException("Bad credentials"));

            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(fr.smartcampus.shared.exception.BadRequestException.class)
                    .hasMessageContaining("Invalid username or password");

            verify(userRepository).save(userCaptor.capture());
            assertThat(userCaptor.getValue().getFailedLoginAttempts()).isEqualTo(1);
        }

        @Test
        @DisplayName("should reject login when account is locked")
        void shouldRejectLoginWhenAccountLocked() {
            testUser.setAccountLockedUntil(LocalDateTime.now().plusMinutes(15));
            LoginRequest request = new LoginRequest("testuser", "any_password");
            when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));

            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(fr.smartcampus.shared.exception.BadRequestException.class)
                    .hasMessageContaining("Account is locked");

            verify(authenticationManager, never()).authenticate(any());
        }

        @Test
        @DisplayName("should lock account after 5 failed attempts")
        void shouldLockAccountAfter5FailedAttempts() {
            testUser.setFailedLoginAttempts(4);
            LoginRequest request = new LoginRequest("testuser", "wrong_password");
            when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
            when(authenticationManager.authenticate(any()))
                    .thenThrow(new BadCredentialsException("Bad credentials"));

            assertThatThrownBy(() -> authService.login(request))
                    .isInstanceOf(fr.smartcampus.shared.exception.BadRequestException.class);

            verify(userRepository, times(1)).save(userCaptor.capture());
            User saved = userCaptor.getValue();
            assertThat(saved.getFailedLoginAttempts()).isEqualTo(5);
            assertThat(saved.isAccountLocked()).isTrue();
        }
    }

    @Nested
    @DisplayName("Logout")
    class Logout {

        @Test
        @DisplayName("should blacklist access token and revoke refresh tokens")
        void shouldBlacklistAccessTokenAndRevokeRefreshTokens() {
            when(jwtTokenProvider.validateToken("access-token")).thenReturn(true);
            when(jwtTokenProvider.getJwtExpirationMs()).thenReturn(86400000L);

            authService.logout("Bearer access-token", 1L);

            verify(tokenBlacklistRepository).save(any(TokenBlacklist.class));
            verify(refreshTokenRepository).revokeAllForUser(eq(1L), eq("logout"));
        }

        @Test
        @DisplayName("should handle null access token gracefully")
        void shouldHandleNullAccessToken() {
            authService.logout(null, 1L);

            verify(tokenBlacklistRepository, never()).save(any());
            verify(refreshTokenRepository).revokeAllForUser(eq(1L), eq("logout"));
        }
    }

    @Nested
    @DisplayName("Password Reset")
    class PasswordReset {

        @Test
        @DisplayName("should create reset token for valid email")
        void shouldCreateResetToken() {
            when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(testUser));

            authService.forgotPassword("test@test.com");

            verify(passwordResetTokenRepository).save(any(PasswordResetToken.class));
            verify(emailService).sendPasswordResetEmail(eq("test@test.com"), anyString());
        }

        @Test
        @DisplayName("should reject expired reset token")
        void shouldRejectExpiredResetToken() {
            PasswordResetToken expiredToken = PasswordResetToken.builder()
                    .token("expired-token")
                    .userId(1L)
                    .used(false)
                    .expiryDate(LocalDateTime.now().minusMinutes(5))
                    .build();

            when(passwordResetTokenRepository.findByToken("expired-token"))
                    .thenReturn(Optional.of(expiredToken));

            assertThatThrownBy(() -> authService.resetPassword("expired-token", "newpass123"))
                    .isInstanceOf(fr.smartcampus.shared.exception.BadRequestException.class)
                    .hasMessageContaining("expired");
        }

        @Test
        @DisplayName("should reject already used reset token")
        void shouldRejectAlreadyUsedResetToken() {
            PasswordResetToken usedToken = PasswordResetToken.builder()
                    .token("used-token")
                    .userId(1L)
                    .used(true)
                    .expiryDate(LocalDateTime.now().plusHours(1))
                    .build();

            when(passwordResetTokenRepository.findByToken("used-token"))
                    .thenReturn(Optional.of(usedToken));

            assertThatThrownBy(() -> authService.resetPassword("used-token", "newpass123"))
                    .isInstanceOf(fr.smartcampus.shared.exception.BadRequestException.class)
                    .hasMessageContaining("already been used");
        }
    }

    @Nested
    @DisplayName("Token Refresh")
    class TokenRefresh {

        @Test
        @DisplayName("should rotate refresh token")
        void shouldRotateRefreshToken() {
            RefreshTokenRequest request = new RefreshTokenRequest("valid-refresh-token");
            RefreshToken storedToken = RefreshToken.builder()
                    .token("valid-refresh-token")
                    .userId(1L)
                    .revoked(false)
                    .expiresAt(LocalDateTime.now().plusDays(7))
                    .build();

            when(jwtTokenProvider.validateToken("valid-refresh-token")).thenReturn(true);
            when(jwtTokenProvider.isRefreshToken("valid-refresh-token")).thenReturn(true);
            when(refreshTokenRepository.findByTokenAndRevokedFalse("valid-refresh-token"))
                    .thenReturn(Optional.of(storedToken));
            when(jwtTokenProvider.getUsernameFromToken("valid-refresh-token")).thenReturn("testuser");
            when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
            when(jwtTokenProvider.generateAccessToken(any())).thenReturn("new-access-token");
            when(jwtTokenProvider.generateRefreshToken(any())).thenReturn("new-refresh-token");
            when(jwtTokenProvider.getJwtExpirationMs()).thenReturn(86400000L);
            when(jwtTokenProvider.getRefreshExpirationMs()).thenReturn(604800000L);

            TokenResponse response = authService.refresh(request);

            assertThat(response.getAccessToken()).isEqualTo("new-access-token");
            assertThat(response.getRefreshToken()).isEqualTo("new-refresh-token");
        }

        @Test
        @DisplayName("should reject expired refresh token")
        void shouldRejectExpiredRefreshToken() {
            RefreshTokenRequest request = new RefreshTokenRequest("expired-refresh-token");
            RefreshToken expiredToken = RefreshToken.builder()
                    .token("expired-refresh-token")
                    .userId(1L)
                    .revoked(false)
                    .expiresAt(LocalDateTime.now().minusDays(1))
                    .build();

            when(jwtTokenProvider.validateToken("expired-refresh-token")).thenReturn(true);
            when(jwtTokenProvider.isRefreshToken("expired-refresh-token")).thenReturn(true);
            when(refreshTokenRepository.findByTokenAndRevokedFalse("expired-refresh-token"))
                    .thenReturn(Optional.of(expiredToken));

            assertThatThrownBy(() -> authService.refresh(request))
                    .isInstanceOf(fr.smartcampus.shared.exception.BadRequestException.class)
                    .hasMessageContaining("expired");
        }
    }
}
