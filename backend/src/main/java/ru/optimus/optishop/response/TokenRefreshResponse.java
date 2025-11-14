package ru.optimus.optishop.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenRefreshResponse {
    private String jwtToken;
    private String expiresAt; // Используем String вместо Instant
    private String message;

    public TokenRefreshResponse(String jwtToken, String expiresAt) {
        this.jwtToken = jwtToken;
        this.expiresAt = expiresAt;
        this.message = "Token refreshed automatically";
    }
}