package ru.optimus.optishop.jwt;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import ru.optimus.optishop.service.JwtService;
import ru.optimus.optishop.service.TokenService;
import ru.optimus.optishop.token.UserToken;

import java.util.Map;
import java.util.Optional;

@Component
public class AuthHandshakeInterceptor implements HandshakeInterceptor {

    private final TokenService tokenService;
    private final JwtService jwtService;

    public AuthHandshakeInterceptor(TokenService tokenService, JwtService jwtService) {
        this.tokenService = tokenService;
        this.jwtService = jwtService;
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        System.out.println("=== WebSocket Handshake ===");

        // Пробуем получить токен из query параметров
        if (request instanceof ServletServerHttpRequest) {
            ServletServerHttpRequest servletRequest = (ServletServerHttpRequest) request;
            String token = servletRequest.getServletRequest().getParameter("token");

            System.out.println("Token from query: " + (token != null ? token.substring(0, Math.min(20, token.length())) + "..." : "null"));

            if (token != null) {
                // Сначала валидируем JWT токен
                if (!jwtService.validateToken(token)) {
                    System.err.println("❌ Invalid JWT token in handshake");
                    response.setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
                    return false;
                }

                // Затем ищем в нашей системе
                Optional<UserToken> userToken = tokenService.findValidTokenByJwt(token);
                if (userToken.isPresent()) {
                    String username = userToken.get().getUsername();
                    attributes.put("username", username);
                    attributes.put("token", token);
                    System.out.println("✅ Handshake successful for user: " + username);
                    return true;
                } else {
                    System.err.println("❌ User token not found in system");
                    response.setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
                    return false;
                }
            }
        }

        System.err.println("❌ No token found in handshake");
        response.setStatusCode(org.springframework.http.HttpStatus.UNAUTHORIZED);
        return false;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        if (exception != null) {
            System.err.println("❌ Handshake failed: " + exception.getMessage());
        } else {
            System.out.println("✅ Handshake completed successfully");
        }
    }
}