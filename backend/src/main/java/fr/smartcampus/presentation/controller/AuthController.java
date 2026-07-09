package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.AuthService;
import fr.smartcampus.application.service.UserService;
import fr.smartcampus.domain.entity.User;
import fr.smartcampus.infrastructure.security.JwtTokenProvider;
import fr.smartcampus.presentation.dto.auth.LoginRequest;
import fr.smartcampus.presentation.dto.auth.RefreshTokenRequest;
import fr.smartcampus.presentation.dto.auth.RegisterRequest;
import fr.smartcampus.presentation.dto.auth.TokenResponse;
import fr.smartcampus.shared.dto.request.ChangePasswordRequest;
import fr.smartcampus.shared.dto.request.ForgotPasswordRequest;
import fr.smartcampus.shared.dto.request.ResetPasswordRequest;
import fr.smartcampus.shared.dto.response.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authorizationHeader) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.getCurrentUser(username);
        String accessToken = authorizationHeader != null && authorizationHeader.startsWith("Bearer ")
                ? authorizationHeader.substring(7) : null;
        authService.logout(accessToken, user.getId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.getCurrentUser(username);
        return ResponseEntity.ok(userService.toResponse(user));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        authService.changePassword(username, request.getOldPassword(), request.getNewPassword());
        return ResponseEntity.ok().build();
    }

    /**
     * Returns JWT secret rotation status. Actual key rotation is done via
     * configuration (app.jwt.secret and app.jwt.rotation.legacy-secrets)
     * and application restart — this endpoint reports the current state.
     */
    @GetMapping("/jwt/rotation-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getJwtRotationStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("legacyKeyCount", jwtTokenProvider.getLegacyKeyCount());
        status.put("rotationInProgress", jwtTokenProvider.getLegacyKeyCount() > 0);
        status.put("instructions", """
                To rotate JWT secrets:
                1. Generate a new base64-encoded 512-bit secret.
                2. Set app.jwt.rotation.legacy-secrets to the current secret.
                3. Set app.jwt.secret to the new secret.
                4. Deploy and restart all instances.
                5. Once all tokens have expired (max refresh-expiration-ms), remove legacy secrets.
                """);
        return ResponseEntity.ok(status);
    }
}
