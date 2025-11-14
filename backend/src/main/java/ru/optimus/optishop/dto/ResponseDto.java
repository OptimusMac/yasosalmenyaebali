package ru.optimus.optishop.dto;


import lombok.Data;

import java.time.Instant;

@Data
public class ResponseDto {
    private String message;
    private Instant timestamp;

    public ResponseDto(String message) {
        this.message = message;
        this.timestamp = Instant.now();
    }
}