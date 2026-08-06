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
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String REFRESH_COOKIE_NAME = "sc_refresh";

    private final AuthService authService;
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;
    private final Environment environment;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request,
                                               HttpServletRequest httpRequest) {
        TokenResponse response = authService.login(request);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, buildRefreshCookie(response.getRefreshToken(),
                        jwtTokenProvider.getRefreshExpirationMs(), httpRequest))
                .body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody(required = false) RefreshTokenRequest request,
                                                 HttpServletRequest httpRequest) {
        String refreshToken = readRefreshToken(request, httpRequest);
        RefreshTokenRequest effective = new RefreshTokenRequest(refreshToken);
        TokenResponse response = authService.refresh(effective);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, buildRefreshCookie(response.getRefreshToken(),
                        jwtTokenProvider.getRefreshExpirationMs(), httpRequest))
                .body(response);
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authorizationHeader,
                                       HttpServletResponse httpResponse) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.getCurrentUser(username);
        String accessToken = authorizationHeader != null && authorizationHeader.startsWith("Bearer ")
                ? authorizationHeader.substring(7) : null;
        authService.logout(accessToken, user.getId());
        clearRefreshCookie(httpResponse);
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

    private String readRefreshToken(RefreshTokenRequest request, HttpServletRequest httpRequest) {
        if (request != null && request.getRefreshToken() != null && !request.getRefreshToken().isBlank()) {
            return request.getRefreshToken();
        }
        jakarta.servlet.http.Cookie[] cookies = httpRequest.getCookies();
        if (cookies != null) {
            for (jakarta.servlet.http.Cookie cookie : cookies) {
                if (REFRESH_COOKIE_NAME.equals(cookie.getName()) && cookie.getValue() != null
                        && !cookie.getValue().isBlank()) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    private String buildRefreshCookie(String refreshToken, long maxAgeMs, HttpServletRequest request) {
        return ResponseCookie.from(REFRESH_COOKIE_NAME, refreshToken == null ? "" : refreshToken)
                .httpOnly(true)
                .secure(isHttps(request))
                .sameSite("Strict")
                .path("/api/v1/auth")
                .maxAge(maxAgeMs > 0 ? maxAgeMs / 1000 : -1)
                .build()
                .toString();
    }

    private void clearRefreshCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, "")
                .httpOnly(true)
                .path("/api/v1/auth")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private boolean isHttps(HttpServletRequest request) {
        if (Arrays.asList(environment.getActiveProfiles()).contains("production")) {
            return true;
        }
        String forwardedProto = request.getHeader("X-Forwarded-Proto");
        return request.isSecure() || "https".equalsIgnoreCase(forwardedProto);
    }
}
