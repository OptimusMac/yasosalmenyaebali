package ru.optimus.optishop.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;
import ru.optimus.optishop.dto.LogoutMessage;
import ru.optimus.optishop.token.TokenContainer;
import ru.optimus.optishop.ws.CustomUserRegistry;

@Controller
public class WebSocketLogoutController {

    @Autowired
    private TokenContainer tokenContainer;

    @Autowired
    private CustomUserRegistry customUserRegistry;

    /**
     * Обработка logout от клиента
     */
    @MessageMapping("/player/logout")
    public void handlePlayerLogout(LogoutMessage logoutMessage) {
        String username = logoutMessage.getUsername();

        if (username == null || username.trim().isEmpty()) {
            System.err.println("❌ [LOGOUT] Received logout message with null or empty username");
            return;
        }

        System.out.println("🚪 [LOGOUT] Player " + username + " requested logout. Reason: " + logoutMessage.getReason());

        tokenContainer.invalidateUserTokens(username);

        customUserRegistry.userDisconnectedByUsername(username);

        System.out.println("✅ [LOGOUT] User " + username + " tokens invalidated and removed from registry");
        System.out.println("📊 [LOGOUT] Remaining active tokens: " + tokenContainer.getActiveTokensCount());
        System.out.println("📊 [LOGOUT] Remaining connected users: " + customUserRegistry.getConnectedUsersCount());
    }
}