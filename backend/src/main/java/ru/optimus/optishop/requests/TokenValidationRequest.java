package ru.optimus.optishop.requests;


import lombok.Data;

@Data
public class TokenValidationRequest {
    private String tokenId;
}