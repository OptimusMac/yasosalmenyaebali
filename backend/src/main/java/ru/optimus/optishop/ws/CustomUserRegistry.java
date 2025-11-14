package ru.optimus.optishop.ws;

import lombok.Getter;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CustomUserRegistry {
    private final ConcurrentHashMap<String, Instant> connectedUsers = new ConcurrentHashMap<>();
    @Getter
    private final ConcurrentHashMap<String, String> userSessions = new ConcurrentHashMap<>();

    public void userConnected(String username, String sessionId) {
        connectedUsers.put(username, Instant.now());
        userSessions.put(sessionId, username);
        System.out.println("✅ [CustomRegistry] User connected: " + username + ", session: " + sessionId);
        System.out.println("📊 [CustomRegistry] Total connected users: " + connectedUsers.size());
    }

    public void userDisconnected(String sessionId) {
        String username = userSessions.remove(sessionId);
        if (username != null) {
            connectedUsers.remove(username);
            System.out.println("❌ [CustomRegistry] User disconnected: " + username + ", session: " + sessionId);
        }
    }

    /**
     * Удаляет пользователя по username (для logout)
     */
    public void userDisconnectedByUsername(String username) {
        // Находим sessionId по username
        String sessionId = findSessionIdByUsername(username);
        if (sessionId != null) {
            userSessions.remove(sessionId);
        }
        connectedUsers.remove(username);
        System.out.println("🚪 [CustomRegistry] User manually logged out: " + username);
    }

    public boolean isUserConnected(String username) {
        boolean connected = connectedUsers.containsKey(username);
        System.out.println("🔍 [CustomRegistry] User " + username + " connected: " + connected);
        return connected;
    }

    public String findSessionIdByUsername(String username) {
        return userSessions.entrySet().stream()
                .filter(entry -> username.equals(entry.getValue()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    public int getConnectedUsersCount() {
        return connectedUsers.size();
    }

    public List<String> getConnectedUsers() {
        return new ArrayList<>(connectedUsers.keySet());
    }
}