package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.domain.entity.PasswordResetToken;
import fr.smartcampus.domain.entity.RefreshToken;
import fr.smartcampus.domain.entity.TokenBlacklist;
import fr.smartcampus.domain.entity.User;
import fr.smartcampus.infrastructure.persistence.repository.EnseignantRepository;
import fr.smartcampus.infrastructure.persistence.repository.PasswordResetTokenRepository;
import fr.smartcampus.infrastructure.persistence.repository.RefreshTokenRepository;
import fr.smartcampus.infrastructure.persistence.repository.TokenBlacklistRepository;
import fr.smartcampus.infrastructure.persistence.repository.UserRepository;
import fr.smartcampus.infrastructure.security.JwtTokenProvider;
import fr.smartcampus.infrastructure.security.UserPrincipal;
import fr.smartcampus.presentation.dto.auth.LoginRequest;
import fr.smartcampus.presentation.dto.auth.RegisterRequest;
import fr.smartcampus.presentation.dto.auth.RefreshTokenRequest;
import fr.smartcampus.presentation.dto.auth.TokenResponse;
import fr.smartcampus.shared.enums.UserRole;
import fr.smartcampus.infrastructure.security.PasswordPolicy;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import java.time.Duration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final EnseignantRepository enseignantRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenBlacklistRepository tokenBlacklistRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final PasswordPolicy passwordPolicy;

    @Transactional
    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadRequestException("Invalid username or password"));

        if (user.isAccountLocked()) {
            throw new BadRequestException("Account is locked. Please try again later.");
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            user.resetFailedLoginAttempts();
            userRepository.save(user);

            log.info("User '{}' logged in successfully", request.getUsername());

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            return buildTokenResponse(userDetails, user.getId(), user.getPasswordChangeRequired());
        } catch (Exception e) {
            user.incrementFailedLoginAttempts();
            userRepository.save(user);
            log.warn("Failed login attempt for user '{}'. Attempts: {}", request.getUsername(), user.getFailedLoginAttempts());
            throw new BadRequestException("Invalid username or password");
        }
    }

    @Transactional
    public TokenResponse refresh(RefreshTokenRequest request) {
        String refreshTokenStr = request.getRefreshToken();

        if (!jwtTokenProvider.validateToken(refreshTokenStr)) {
            throw new BadRequestException("Invalid refresh token");
        }

        if (!jwtTokenProvider.isRefreshToken(refreshTokenStr)) {
            throw new BadRequestException("Token is not a refresh token");
        }

        RefreshToken storedToken = refreshTokenRepository.findByTokenAndRevokedFalse(refreshTokenStr)
                .orElseThrow(() -> new BadRequestException("Refresh token not found or revoked"));

        if (storedToken.isExpired()) {
            storedToken.revoke("expired");
            refreshTokenRepository.save(storedToken);
            throw new BadRequestException("Refresh token has expired");
        }

        // Revoke the old refresh token (rotation)
        storedToken.revoke("rotated");
        refreshTokenRepository.save(storedToken);

        // Blacklist the old access token if present
        String username = jwtTokenProvider.getUsernameFromToken(refreshTokenStr);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        UserDetails userDetails = UserPrincipal.create(user);
        return buildTokenResponse(userDetails, user.getId(), user.getPasswordChangeRequired());
    }

    @Transactional
    public void logout(String accessToken, Long userId) {
        if (accessToken != null) {
            String token = accessToken.startsWith("Bearer ") ? accessToken.substring(7) : accessToken;
            if (jwtTokenProvider.validateToken(token)) {
                try {
                    TokenBlacklist blacklisted = TokenBlacklist.builder()
                            .token(JwtTokenProvider.hashToken(token))
                            .userId(userId)
                            .expiresAt(LocalDateTime.now().plus(Duration.ofMillis(jwtTokenProvider.getJwtExpirationMs())))
                            .build();
                    tokenBlacklistRepository.save(blacklisted);
                } catch (Exception e) {
                    log.warn("Failed to blacklist access token: {}", e.getMessage());
                }
            }
        }

        // Revoke all refresh tokens for this user
        refreshTokenRepository.revokeAllForUser(userId, "logout");
        log.info("User {} logged out. All tokens revoked.", userId);
    }

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already taken");
        }

        // Validate password policy
        PasswordPolicy.PasswordValidationResult passwordResult = passwordPolicy.validate(request.getPassword());
        if (!passwordResult.isValid()) {
            throw new BadRequestException("Password does not meet security requirements: " +
                    String.join("; ", passwordResult.errors()));
        }

        Enseignant enseignant = Enseignant.builder()
                .nom(request.getLastName())
                .prenom(request.getFirstName())
                .email(request.getEmail())
                .build();
        enseignantRepository.save(enseignant);

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .role(UserRole.READ_ONLY)
                .enabled(true)
                .enseignant(enseignant)
                .build();
        userRepository.save(user);
        log.info("User '{}' registered successfully", request.getUsername());
    }

    @Transactional
    public void forgotPassword(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            // Uniform response: never reveal whether an account exists.
            log.info("Password reset requested for unknown email");
            return;
        }
        User user = userOpt.get();

        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .userId(user.getId())
                .expiryDate(LocalDateTime.now().plusMinutes(30))
                .used(false)
                .build();
        passwordResetTokenRepository.save(resetToken);

        emailService.sendPasswordResetEmail(email, token);
        log.info("Password reset requested for user '{}'", user.getUsername());
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(token)
                .orElseThrow(() -> new BadRequestException("Invalid reset token"));

        if (resetToken.isUsed()) {
            throw new BadRequestException("Reset token has already been used");
        }
        if (resetToken.isExpired()) {
            throw new BadRequestException("Reset token has expired");
        }

        // Validate password policy
        PasswordPolicy.PasswordValidationResult passwordResult = passwordPolicy.validate(newPassword);
        if (!passwordResult.isValid()) {
            throw new BadRequestException("Password does not meet security requirements: " +
                    String.join("; ", passwordResult.errors()));
        }

        User user = userRepository.findById(resetToken.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", resetToken.getUserId()));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);
        log.info("Password reset completed for user '{}'", user.getUsername());
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        // Validate password policy
        PasswordPolicy.PasswordValidationResult passwordResult = passwordPolicy.validate(newPassword);
        if (!passwordResult.isValid()) {
            throw new BadRequestException("Password does not meet security requirements: " +
                    String.join("; ", passwordResult.errors()));
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordChangeRequired(false);
        userRepository.save(user);
        log.info("Password changed for user '{}'", username);
    }

    private TokenResponse buildTokenResponse(UserDetails userDetails, Long userId, boolean passwordChangeRequired) {
        String accessToken = jwtTokenProvider.generateAccessToken(userDetails);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);

        // Store refresh token in DB for rotation/revocation
        RefreshToken storedRefreshToken = RefreshToken.builder()
                .token(refreshToken)
                .userId(userId)
                .expiresAt(LocalDateTime.now().plus(Duration.ofMillis(jwtTokenProvider.getRefreshExpirationMs())))
                .revoked(false)
                .build();
        refreshTokenRepository.save(storedRefreshToken);

        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getJwtExpirationMs() / 1000)
                .passwordChangeRequired(passwordChangeRequired)
                .build();
    }
}
