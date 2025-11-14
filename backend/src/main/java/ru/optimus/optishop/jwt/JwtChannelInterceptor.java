package ru.optimus.optishop.jwt;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;
import ru.optimus.optishop.service.JwtService;
import ru.optimus.optishop.service.TokenService;
import ru.optimus.optishop.token.UserToken;
import ru.optimus.optishop.ws.CustomUserRegistry;

import java.security.Principal;
import java.util.Map;
import java.util.Optional;

@Component
public class JwtChannelInterceptor implements ChannelInterceptor {

    private final TokenService tokenService;
    private final JwtService jwtService;
    private final CustomUserRegistry customUserRegistry;
    private final SimpUserRegistry simpUserRegistry;

    public JwtChannelInterceptor(TokenService tokenService, JwtService jwtService,
                                 CustomUserRegistry customUserRegistry, SimpUserRegistry simpUserRegistry) {
        this.tokenService = tokenService;
        this.jwtService = jwtService;
        this.customUserRegistry = customUserRegistry;
        this.simpUserRegistry = simpUserRegistry;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        System.out.println("=== WebSocket Message ===");
        System.out.println("Command: " + accessor.getCommand());
        System.out.println("Session ID: " + accessor.getSessionId());

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            Map<String, Object> sessionAttributes = accessor.getSessionAttributes();

            System.out.println("🔄 Processing CONNECT command");

            if (sessionAttributes != null && sessionAttributes.containsKey("token")) {
                String jwtToken = (String) sessionAttributes.get("token");
                String username = (String) sessionAttributes.get("username");

                System.out.println("🔐 CONNECT for user: " + username);

                if (jwtService.validateToken(jwtToken)) {
                    // Регистрируем пользователя в нашем кастомном registry
                    customUserRegistry.userConnected(username, accessor.getSessionId());

                    // Устанавливаем Principal для Spring Security - ЭТО ВАЖНО!
                    Principal principal = new SimplePrincipal(username);
                    accessor.setUser(principal);

                    System.out.println("✅ User authenticated and registered: " + username);
                    System.out.println("✅ Principal set: " + principal.getName());

                    // Дополнительно логируем информацию о SimpUserRegistry
                    System.out.println("📊 SimpUserRegistry users: " + simpUserRegistry.getUserCount());
                    simpUserRegistry.getUsers().forEach(user -> {
                        System.out.println("👤 Registered in Spring: " + user.getName());
                    });
                } else {
                    System.err.println("❌ Invalid JWT token for user: " + username);
                }
            } else {
                System.err.println("❌ No token found in session attributes");
            }
        }

        return message;
    }

    private static class SimplePrincipal implements Principal {
        private final String name;
        public SimplePrincipal(String name) { this.name = name; }
        @Override public String getName() { return name; }
    }
}