package ru.optimus.optishop.service;

import ru.optimus.optishop.Main;
import ru.optimus.optishop.api.ShopApiClient;
import ru.optimus.optishop.user.User;

public class UserRegistrationService {
    private final ShopApiClient apiClient;

    public UserRegistrationService(ShopApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public User registerUser(String username, Object serverData) {
        User user = User.create(username, (net.minecraft.client.multiplayer.ServerData) serverData);
        user = apiClient.registerUser(user);
        Main.instance.getWebSocketWrapper().connect(user);
        return user;
    }

    public boolean isServerAvailable() {
        return apiClient.isConnected();
    }
}