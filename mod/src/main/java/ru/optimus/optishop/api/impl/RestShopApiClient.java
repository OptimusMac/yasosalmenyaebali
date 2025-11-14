package ru.optimus.optishop.api.impl;

import com.google.gson.Gson;
import lombok.Getter;
import lombok.Setter;
import okhttp3.*;
import ru.optimus.optishop.api.ShopApiClient;
import ru.optimus.optishop.api.ApiException;
import ru.optimus.optishop.response.AuthResponse;
import ru.optimus.optishop.user.User;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class RestShopApiClient implements ShopApiClient {
    private static final String BASE_URL = "http://localhost:8080/api";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final Gson gson;

    public RestShopApiClient() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }

    @Override
    public User registerUser(User user) {
        Response response = null;
        try {
            RegistrationRequest registrationRequest = new RegistrationRequest();
            registrationRequest.setUsername(user.getUsername());

            String requestBody = gson.toJson(registrationRequest);
            RequestBody body = RequestBody.create(requestBody, JSON);

            Request request = new Request.Builder()
                    .url(BASE_URL + "/auth/register")
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .build();

            response = httpClient.newCall(request).execute();

            if (response.isSuccessful() && response.body() != null) {
                String responseBody = response.body().string();
                AuthResponse authResponse = gson.fromJson(responseBody, AuthResponse.class);

                if (authResponse != null && authResponse.getTransactionId() != null) {
                    // transactionId теперь JWT токен - используй его для WebSocket
                    user.setTransactionId(authResponse.getTransactionId());
                    System.out.println("✅ Received JWT token: " + authResponse.getTransactionId());
                    return user;
                } else {
                    throw new ApiException("AuthResponse is null or transactionId is null");
                }
            } else {
                String errorBody = response.body() != null ? response.body().string() : "Empty response";
                throw new ApiException("HTTP " + response.code() + ": " + errorBody);
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new ApiException("Registration failed: " + e.getMessage(), e);
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    @Override
    public boolean isConnected() {
        try {
            Request request = new Request.Builder()
                    .url(BASE_URL + "/auth/health")
                    .get()
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                boolean connected = response.isSuccessful();
                return connected;
            }
        } catch (Exception e) {
            return false;
        }
    }

    @Setter
    @Getter
    private static class RegistrationRequest {
        private String username;

    }
}