package com.example.webhook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import com.example.webhook.service.WebhookService;

@SpringBootApplication
public class WebhookApp {

    public static void main(String[] args) {
        SpringApplication.run(WebhookApp.class, args);
    }

    // CommandLineRunner executes on startup automatically (no controller required)
    @Bean
    CommandLineRunner runner(WebhookService webhookService) {
        return args -> {
            webhookService.executeFlow();
        };
    }
}