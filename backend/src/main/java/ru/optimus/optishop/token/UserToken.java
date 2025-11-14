package ru.optimus.optishop.token;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import ru.optimus.optishop.service.JwtService;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Component
@Scope("prototype")
public class UserToken {
    @Getter
    private final String tokenId;
    @Getter
    private final String username;
    @Getter
    private final Instant createdAt;
    @Getter
    private final Instant expiresAt;
    @Getter
    private String transactionId;
    @Getter
    private TokenStatus status;
    @Setter
    private String jwtToken;

    private final JwtService jwtService;

    @Autowired
    public UserToken(JwtService jwtService) {
        this.tokenId = UUID.randomUUID().toString();
        this.jwtService = jwtService;
        this.username = null;
        this.createdAt = Instant.now();
        this.expiresAt = null;
        this.transactionId = null;
        this.status = TokenStatus.ACTIVE;
    }

    public UserToken init(String username, Instant joinTime) {
        try {
            var usernameField = this.getClass().getDeclaredField("username");
            usernameField.setAccessible(true);
            usernameField.set(this, username);

            var expiresAtField = this.getClass().getDeclaredField("expiresAt");
            expiresAtField.setAccessible(true);
            expiresAtField.set(this, createdAt.plus(1, ChronoUnit.HOURS));

            // Генерируем transactionId через JWT
            var transactionIdField = this.getClass().getDeclaredField("transactionId");
            transactionIdField.setAccessible(true);
            String jwtToken = jwtService.generateToken(username, this.tokenId);
            transactionIdField.set(this, jwtToken);

            this.jwtToken = jwtToken;

        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize UserToken", e);
        }

        return this;
    }

    public boolean isValid() {
        // 1. Проверяем статус токена
        if (status != TokenStatus.ACTIVE) {
            System.out.println("❌ Token " + tokenId + " invalid: status = " + status);
            return false;
        }

        // 2. Проверяем JWT токен через JwtService
        if (jwtToken != null) {
            boolean isJwtValid = jwtService.isTokenValid(jwtToken);
            if (!isJwtValid) {
                System.out.println("❌ Token " + tokenId + " invalid: JWT expired");
                this.status = TokenStatus.INVALIDATED;
                return false;
            }
        } else {
            System.out.println("❌ Token " + tokenId + " invalid: JWT is null");
            return false;
        }

        // 3. Дополнительная проверка на базе локального времени
        if (expiresAt != null && Instant.now().isAfter(expiresAt)) {
            System.out.println("❌ Token " + tokenId + " invalid: local expiration reached");
            this.status = TokenStatus.INVALIDATED;
            return false;
        }

        System.out.println("✅ Token " + tokenId + " is valid");
        return true;
    }

    public void invalidate() {
        this.status = TokenStatus.INVALIDATED;
        System.out.println("🗑️ Token " + tokenId + " manually invalidated");
    }

    // Добавим метод для отладки
    public void printDebugInfo() {
        System.out.println("=== Token Debug Info ===");
        System.out.println("Token ID: " + tokenId);
        System.out.println("Username: " + username);
        System.out.println("Status: " + status);
        System.out.println("Created: " + createdAt);
        System.out.println("Expires: " + expiresAt);
        System.out.println("JWT exists: " + (jwtToken != null));
        System.out.println("Is valid: " + isValid());
        System.out.println("========================");
    }
}