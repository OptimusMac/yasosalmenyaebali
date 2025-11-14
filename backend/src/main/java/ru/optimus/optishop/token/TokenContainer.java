package ru.optimus.optishop.token;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.optimus.optishop.response.TokenRefreshResponse;
import ru.optimus.optishop.service.JwtService;
import ru.optimus.optishop.ws.CustomUserRegistry;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class TokenContainer {
    private final ConcurrentHashMap<String, UserToken> userTokens = new ConcurrentHashMap<>();
    private final ApplicationContext applicationContext;
    private final JwtService jwtService;
    private final SimpUserRegistry simpUserRegistry;
    private final CustomUserRegistry customUserRegistry; // Добавляем
    private SimpMessagingTemplate messagingTemplate;

    public TokenContainer(ApplicationContext applicationContext, JwtService jwtService,
                          SimpUserRegistry simpUserRegistry, CustomUserRegistry customUserRegistry) {
        this.applicationContext = applicationContext;
        this.jwtService = jwtService;
        this.simpUserRegistry = simpUserRegistry;
        this.customUserRegistry = customUserRegistry; // Инициализируем
    }
    @Autowired
    public void setMessagingTemplate(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }


    public UserToken createToken(String username, Instant joinTime) {
        // Создаем токен через applicationContext и инициализируем
        UserToken token = applicationContext.getBean(UserToken.class).init(username, joinTime);

        invalidateUserTokens(username);
        userTokens.put(token.getTokenId(), token);

        cleanupExpiredTokens();

        return token;
    }

    public Optional<UserToken> refreshToken(String oldTokenId) {
        Optional<UserToken> oldToken = findValidToken(oldTokenId);
        if (oldToken.isPresent()) {
            UserToken userToken = oldToken.get();

            // Создаем новый токен
            UserToken newToken = createToken(userToken.getUsername(), Instant.now());

            // Инвалидируем старый токен
            invalidateToken(oldTokenId);

            // Отправляем новый JWT токен через WebSocket
            sendTokenRefresh(userToken.getUsername(), newToken);

            return Optional.of(newToken);
        }
        return Optional.empty();
    }

    private void sendTokenRefresh(String username, UserToken newToken) {
        if (messagingTemplate == null) {
            System.err.println("❌ MessagingTemplate not initialized");
            return;
        }

        try {
            TokenRefreshResponse refreshResponse = new TokenRefreshResponse(
                    newToken.getTransactionId(),
                    newToken.getExpiresAt().toString(),
                    "Token refreshed automatically"
            );

            System.out.println("🔄 [SERVER] Preparing to send token refresh to user: " + username);

            System.out.println("🔄 [SERVER] Sending via convertAndSendToUser with username...");
            messagingTemplate.convertAndSendToUser(
                    username,
                    "/queue/token-refresh",
                    refreshResponse
            );

            System.out.println("✅ [SERVER] Token refresh sent via convertAndSendToUser");

            // ВАРИАНТ 2: Broadcast для отладки (убедитесь, что класс BroadcastTokenRefresh существует)
            System.out.println("🔄 [SERVER] Also sending via broadcast for debugging...");
            messagingTemplate.convertAndSend(
                    "/topic/token-refresh",
                    new BroadcastTokenRefresh(username, refreshResponse)
            );

            System.out.println("✅ [SERVER] Broadcast sent for user: " + username);

        } catch (Exception e) {
            System.err.println("❌ [SERVER] Failed to send token refresh to user: " + username);
            e.printStackTrace();
        }
    }

    // DTO для broadcast сообщений
    @Data
    @AllArgsConstructor
    static
    class BroadcastTokenRefresh {
        private String targetUsername;
        private TokenRefreshResponse refreshResponse;
    }

    // Добавьте этот метод в CustomUserRegistry
    public String findSessionIdByUsername(String username) {
        return customUserRegistry.getUserSessions().entrySet().stream()
                .filter(entry -> username.equals(entry.getValue()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    public int getActiveTokensCount() {
        return (int) userTokens.values().stream()
                .filter(UserToken::isValid)
                .count();
    }

    public List<UserToken> getAllActiveTokens() {
        return userTokens.values().stream()
                .filter(UserToken::isValid)
                .collect(Collectors.toList());
    }

    public Optional<UserToken> findValidTokenByJwt(String jwtToken) {
        System.out.println("=== Searching token by JWT ===");
        System.out.println("JWT Token: " + jwtToken.substring(0, Math.min(30, jwtToken.length())) + "...");

        if (!jwtService.validateToken(jwtToken)) {
            System.err.println("❌ JWT validation failed");
            return Optional.empty();
        }

        String username = jwtService.getUsernameFromToken(jwtToken);
        String transactionIdFromJwt = jwtService.getTransactionIdFromToken(jwtToken);


        Optional<UserToken> foundToken = userTokens.values().stream()
                .filter(UserToken::isValid)
                .filter(token -> {
                    System.out.println("Checking token: " + token.getTokenId() +
                            ", transactionId: " + token.getTransactionId() +
                            ", username: " + token.getUsername());
                    return token.getTransactionId().equals(jwtToken) &&
                            token.getUsername().equals(username);
                })
                .findFirst();

        System.out.println("Token found: " + foundToken.isPresent());
        System.out.println("Total tokens in storage: " + userTokens.size());
        System.out.println("Active tokens: " + getActiveTokensCount());

        return foundToken;
    }

    @Scheduled(fixedRate = 1800000)
    public void scheduledCleanup() {
        cleanupExpiredTokens();
    }

    public void cleanupExpiredTokens() {
        int initialSize = userTokens.size();

        // Находим просроченные токены
        List<UserToken> expiredTokens = userTokens.values().stream()
                .filter(token -> !token.isValid())
                .toList();

        // Группируем по пользователям
        Map<String, List<UserToken>> expiredByUser = expiredTokens.stream()
                .collect(Collectors.groupingBy(UserToken::getUsername));

        expiredByUser.forEach((username, tokens) -> {
            System.out.println("🔄 User " + username + " has expired tokens, checking connection...");

            // Проверяем есть ли активные WebSocket соединения для этого пользователя
            if (isUserConnected(username)) {
                System.out.println("✅ User " + username + " is connected, refreshing token...");
                Optional<UserToken> latestToken = tokens.stream()
                        .max(Comparator.comparing(UserToken::getCreatedAt));

                latestToken.ifPresent(token -> {
                    UserToken newToken = refreshTokenForConnectedUser(username, token);
                    System.out.println("✅ Refreshed token for connected user: " + username);
                });
            } else {
                System.out.println("ℹ️ User " + username + " is NOT connected, token will expire without refresh");
                // Просто удаляем токен без обновления
                tokens.forEach(token -> {
                    System.out.println("🗑️ Removing expired token for disconnected user: " + username);
                    userTokens.remove(token.getTokenId());
                });
            }
        });

        // Удаляем просроченные токены для отключенных пользователей
        userTokens.entrySet().removeIf(entry -> !entry.getValue().isValid());

        int cleanedCount = initialSize - userTokens.size();
        if (cleanedCount > 0) {
            System.out.println("🧹 Cleaned up " + cleanedCount + " expired tokens");
        }
    }

    private UserToken refreshTokenForConnectedUser(String username, UserToken oldToken) {
        // Создаем новый токен
        UserToken newToken = createToken(username, Instant.now());

        // Отправляем новый токен через WebSocket
        sendTokenRefresh(username, newToken);

        return newToken;
    }

    private boolean isUserConnected(String username) {
        // Используем КАСТОМНЫЙ registry вместо SimpUserRegistry
        boolean isConnected = customUserRegistry.isUserConnected(username);
        System.out.println("🔍 User " + username + " connected (custom registry): " + isConnected);
        return isConnected;
    }


    public Optional<UserToken> findValidToken(String tokenId) {
        UserToken token = userTokens.get(tokenId);
        return (token != null && token.isValid()) ? Optional.of(token) : Optional.empty();
    }

    public Optional<UserToken> findValidTokenByUsername(String username) {
        return userTokens.values().stream()
                .filter(UserToken::isValid)
                .filter(token -> token.getUsername().equals(username))
                .findFirst();
    }

    public Optional<UserToken> findValidTokenByTransactionId(String transactionId) {
        return userTokens.values().stream()
                .filter(UserToken::isValid)
                .filter(token -> token.getTransactionId().equals(transactionId))
                .findFirst();
    }

    public void invalidateUserTokens(String username) {
        userTokens.values().stream()
                .filter(token -> token.getUsername().equals(username))
                .forEach(UserToken::invalidate);

        userTokens.entrySet().removeIf(entry ->
                entry.getValue().getUsername().equals(username));
    }

    public void invalidateToken(String tokenId) {
        Optional<UserToken> token = findValidToken(tokenId);
        token.ifPresent(UserToken::invalidate);
        userTokens.remove(tokenId);
    }
}