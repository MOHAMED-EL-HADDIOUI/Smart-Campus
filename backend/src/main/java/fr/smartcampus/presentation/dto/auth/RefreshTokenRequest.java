package fr.smartcampus.presentation.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefreshTokenRequest {

    // Optional: the refresh token may also be supplied via the HttpOnly
    // "sc_refresh" cookie (web clients). The cookie takes precedence when
    // this field is blank.
    private String refreshToken;
}
