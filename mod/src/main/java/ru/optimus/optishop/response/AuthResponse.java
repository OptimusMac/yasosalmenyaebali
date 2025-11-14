package ru.optimus.optishop.response;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AuthResponse {
    private String tokenId;
    private String transactionId;
    private String username;
    private String expiresAt;

    public AuthResponse() {}

    @Override
    public String toString() {
        return "AuthResponse{" +
                "tokenId='" + tokenId + '\'' +
                ", transactionId='" + transactionId + '\'' +
                ", username='" + username + '\'' +
                ", expiresAt='" + expiresAt + '\'' +
                '}';
    }
}