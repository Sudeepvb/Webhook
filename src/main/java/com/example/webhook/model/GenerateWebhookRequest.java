package com.example.webhook.model;

import lombok.Data;

@Data
public class GenerateWebhookRequest {
    private String event;
    private String payload;
}