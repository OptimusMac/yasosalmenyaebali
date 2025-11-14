package ru.optimus.optishop.ws;

import lombok.Data;
import ru.optimus.optishop.user.User;

@Data
public class WebSocketWrapper {

    private WebSocketClient webSocketClient;

    public WebSocketWrapper() {
        this.webSocketClient = new WebSocketClient();
    }


    public void connect(User user) {
        boolean success = webSocketClient.connect(user);
        if (success) {
            System.out.println("✅ WebSocket connected successfully!");
        } else {
            System.err.println("❌ WebSocket connection failed!");
        }
    }

    public void logout(){
        webSocketClient.logoutAndDisconnect();
    }

    public boolean isConnected(){
        return webSocketClient.isConnected();
    }

}
