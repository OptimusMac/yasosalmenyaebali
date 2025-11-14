package ru.optimus.optishop.requests;

import lombok.Data;

@Data
public class AuthResponse {
    private String tokenId;
    private String transactionId;
    private String username;
    private String expiresAt; // Измени Instant на String

    public AuthResponse() {}

    public AuthResponse(String tokenId, String transactionId, String username, String expiresAt) {
        this.tokenId = tokenId;
        this.transactionId = transactionId;
        this.username = username;
        this.expiresAt = expiresAt;
    }
}