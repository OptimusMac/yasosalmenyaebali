package ru.optimus.optishop.api;

import ru.optimus.optishop.user.User;

public interface ShopApiClient {
    User registerUser(User user);
    boolean isConnected();
}