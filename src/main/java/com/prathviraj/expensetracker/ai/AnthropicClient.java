package com.prathviraj.expensetracker.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.prathviraj.expensetracker.exception.AiOutputException;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/** Thin HTTP client for the Anthropic Messages API, with bounded retries and backoff. */
@Component
@ConditionalOnProperty(name = "ai.provider", havingValue = "anthropic")
public class AnthropicClient {

    private static final Logger log = LoggerFactory.getLogger(AnthropicClient.class);

    private final RestClient http;
    private final String model;
    private final int maxAttempts;

    public AnthropicClient(RestClient.Builder builder,
                           @Value("${ai.anthropic.api-key}") String apiKey,
                           @Value("${ai.anthropic.model}") String model,
                           @Value("${ai.anthropic.base-url:https://api.anthropic.com}") String baseUrl,
                           @Value("${ai.anthropic.max-attempts:3}") int maxAttempts) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Set ANTHROPIC_API_KEY when ai.provider=anthropic");
        }
        this.http = builder
                .baseUrl(baseUrl)
                .defaultHeader("x-api-key", apiKey)
                .defaultHeader("anthropic-version", "2023-06-01")
                .build();
        this.model = model;
        this.maxAttempts = Math.max(1, maxAttempts);
    }

    public String complete(String system, String user, int maxTokens) {
        Map<String, Object> body = Map.of(
                "model", model,
                "max_tokens", maxTokens,
                "system", system,
                "messages", List.of(Map.of("role", "user", "content", user)));

        RuntimeException last = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                JsonNode response = http.post()
                        .uri("/v1/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .body(JsonNode.class);
                String text = response == null ? "" : response.path("content").path(0).path("text").asText("");
                if (text.isBlank()) {
                    throw new AiOutputException("The model returned an empty response");
                }
                return text;
            } catch (RestClientResponseException e) {
                int status = e.getStatusCode().value();
                if (!(status == 429 || status >= 500)) {
                    throw new AiOutputException("The model API rejected the request (HTTP " + status + ")", e);
                }
                last = e;
                log.warn("Model API returned HTTP {} (attempt {}/{})", status, attempt, maxAttempts);
            } catch (ResourceAccessException e) {
                last = e;
                log.warn("Model API not reachable (attempt {}/{}): {}", attempt, maxAttempts, e.getMessage());
            }
            pause(attempt);
        }
        throw new AiOutputException("The model API is unavailable after " + maxAttempts + " attempts", last);
    }

    private static void pause(int attempt) {
        try {
            Thread.sleep(300L * attempt * attempt);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
