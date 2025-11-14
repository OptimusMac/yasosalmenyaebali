package ru.optimus.optishop.dto;


import lombok.Data;
import java.time.Instant;

@Data
public class TokenInfo {
    private String username;
    private String tokenId;
    private Instant issuedAt;
    private Instant expiresAt;
    private boolean valid;

    public TokenInfo() {}

    public TokenInfo(String username, String tokenId, Instant issuedAt, Instant expiresAt, boolean valid) {
        this.username = username;
        this.tokenId = tokenId;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
        this.valid = valid;
    }
}