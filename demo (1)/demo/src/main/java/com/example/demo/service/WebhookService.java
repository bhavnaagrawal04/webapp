package com.example.demo.service;

import com.example.demo.dto.QueryRequest;
import com.example.demo.dto.WebHookRequest;
import com.example.demo.dto.WebhookResponce;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class WebhookService {

    private final WebClient webClient;

    @Value("${app.generateWebhookUrl}")
    private String generateWebhookUrl;

    @Value("${app.submitWebhookUrl}")
    private String submitWebhookUrl;

    public WebhookService(WebClient.Builder builder) {
        this.webClient = builder.build();
    }

    public WebhookResponce generateWebhook(WebHookRequest request) {
        return webClient.post()
                .uri(generateWebhookUrl)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(WebhookResponce.class)
                .block();
    }

    public String submitFinalQuery(String webhookUrl, String token, String sql) {
        return webClient.post()
                .uri(webhookUrl)
                .header("Authorization", token)
                .bodyValue(new QueryRequest(sql))
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

}


