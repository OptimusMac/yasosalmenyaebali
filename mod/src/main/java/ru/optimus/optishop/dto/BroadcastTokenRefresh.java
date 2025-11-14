package ru.optimus.optishop.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BroadcastTokenRefresh {
    private String targetUsername;
    private TokenRefreshResponse refreshResponse;
}