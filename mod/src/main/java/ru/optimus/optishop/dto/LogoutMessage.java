package ru.optimus.optishop.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogoutMessage {
    private String username;
    private String reason; // "manual", "disconnect", "timeout" и т.д.
}