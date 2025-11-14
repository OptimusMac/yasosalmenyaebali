package ru.optimus.optishop.dto;

import lombok.Data;

@Data
public class BroadcastMessage {
    private String title;
    private String content;
    private String sender;
}