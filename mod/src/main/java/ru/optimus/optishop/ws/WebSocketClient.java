package ru.optimus.optishop.ws;

import lombok.Getter;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;
import ru.optimus.optishop.dto.BroadcastTokenRefresh;
import ru.optimus.optishop.dto.LogoutMessage;
import ru.optimus.optishop.dto.MessageDto;
import ru.optimus.optishop.dto.TokenRefreshResponse;
import ru.optimus.optishop.user.User;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class WebSocketClient {
    private static final String WS_URL = "http://localhost:8080/websocket";
    private final CountDownLatch connectionLatch = new CountDownLatch(1);
    private boolean connected = false;
    private StompSession stompSession;

    @Getter
    private User user;

    public boolean connect(User user) {
        this.user = user;

        try {
            System.out.println("=== WebSocket Client ===");
            System.out.println("JWT Token: " + user.getTransactionId().substring(0, Math.min(30, user.getTransactionId().length())) + "...");

            List<org.springframework.web.socket.sockjs.client.Transport> transports =
                    Collections.singletonList(new WebSocketTransport(new StandardWebSocketClient()));

            SockJsClient sockJsClient = new SockJsClient(transports);
            WebSocketStompClient stompClient = new WebSocketStompClient(sockJsClient);
            stompClient.setMessageConverter(new MappingJackson2MessageConverter());

            String urlWithToken = WS_URL + "?token=" + user.getTransactionId();

            StompSessionHandler sessionHandler = new StompSessionHandlerAdapter() {
                @Override
                public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                    stompSession = session;
                    connected = true;

                    System.out.println("✅ [CLIENT] WebSocket connected successfully to session: " + session.getSessionId());

                    session.subscribe("/user/queue/token-refresh", new StompFrameHandler() {
                        @Override
                        public Type getPayloadType(StompHeaders headers) {
                            return TokenRefreshResponse.class;
                        }

                        @Override
                        public void handleFrame(StompHeaders headers, Object payload) {
                            System.out.println("🔄 [CLIENT] ✅✅✅ RECEIVED TOKEN REFRESH MESSAGE! ✅✅✅");
                            TokenRefreshResponse refresh = (TokenRefreshResponse) payload;
                            handleTokenRefresh(refresh);
                        }
                    });


                    System.out.println("✅ [CLIENT] All subscriptions completed");
                    connectionLatch.countDown();
                }

                @Override
                public void handleFrame(StompHeaders headers, Object payload) {
                    System.out.println("📨 [CLIENT] Received frame: " + payload);
                }

                @Override
                public void handleException(StompSession session, StompCommand command,
                                            StompHeaders headers, byte[] payload, Throwable exception) {
                    System.err.println("❌ [CLIENT] STOMP exception: " + exception.getMessage());
                    exception.printStackTrace();
                }

                @Override
                public void handleTransportError(StompSession session, Throwable exception) {
                    System.err.println("❌ [CLIENT] Transport error: " + exception.getMessage());
                    connected = false;
                    connectionLatch.countDown();
                }
            };

            System.out.println("🔗 [CLIENT] Connecting to: " + urlWithToken);
            stompClient.connect(urlWithToken, sessionHandler);

            boolean success = connectionLatch.await(30, TimeUnit.SECONDS);
            if (success && connected) {
                System.out.println("✅ [CLIENT] Connection established successfully");
                return true;
            } else {
                System.err.println("❌ [CLIENT] Failed to establish connection within timeout");
                if (stompSession != null && stompSession.isConnected()) {
                    System.out.println("⚠️ [CLIENT] Connection established after timeout");
                    connected = true;
                    return true;
                }
                return false;
            }

        } catch (Exception e) {
            System.err.println("❌ [CLIENT] Connection failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Отправляет logout сообщение на сервер
     */
    public void logout() {
        if (stompSession != null && stompSession.isConnected()) {
            try {
                LogoutMessage logoutMessage = new LogoutMessage(
                        user.getUsername(),
                        "manual"
                );

                stompSession.send("/app/player/logout", logoutMessage);
                System.out.println("🚪 [CLIENT] Logout message sent to server");
                disconnect();

            } catch (Exception e) {
                System.err.println("❌ [CLIENT] Failed to send logout message: " + e.getMessage());
            }
        } else {
            System.err.println("❌ [CLIENT] Cannot logout - WebSocket not connected");
        }
    }

    /**
     * Отправляет logout и полностью отключается
     */
    public void logoutAndDisconnect() {
        System.out.println("🚪 [CLIENT] Starting logout and disconnect...");
        logout();
        disconnect();
    }

    private void handleTokenRefresh(TokenRefreshResponse refresh) {
        String newToken = refresh.getJwtToken();
        System.out.println("🔄 [CLIENT] Token refresh received: " + newToken.substring(0, Math.min(30, newToken.length())) + "...");

        this.user.setTransactionId(newToken);

        System.out.println("✅ [CLIENT] Token updated successfully in client");
        System.out.println("🔄 [CLIENT] Reconnecting with new token...");
        reconnect();
    }

    private void reconnect() {
        System.out.println("🔄 [CLIENT] Starting reconnect...");
        disconnect();
        try {
            Thread.sleep(2000);
            boolean success = connect(this.user);
            if (success) {
                System.out.println("✅ [CLIENT] Reconnected successfully");
            } else {
                System.err.println("❌ [CLIENT] Reconnect failed");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("❌ [CLIENT] Reconnect interrupted");
        }
    }

    public void sendMessage(String content) {
        if (stompSession != null && stompSession.isConnected()) {
            MessageDto message = new MessageDto();
            message.setContent(content);
            message.setType("CHAT");

            stompSession.send("/app/user/message", message);
            System.out.println("📤 [CLIENT] Sent message: " + content);
        } else {
            System.err.println("❌ [CLIENT] Cannot send message - WebSocket not connected");
        }
    }

    public void disconnect() {
        if (stompSession != null) {
            try {
                stompSession.disconnect();
                System.out.println("🔌 [CLIENT] WebSocket disconnected");
            } catch (Exception e) {
                System.err.println("❌ [CLIENT] Error during disconnect: " + e.getMessage());
            }
        }
        connected = false;
    }

    public boolean isConnected() {
        return stompSession != null && stompSession.isConnected() && connected;
    }
}