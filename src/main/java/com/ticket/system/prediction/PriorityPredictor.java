package com.ticket.system.prediction;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class PriorityPredictor {

    private final RestClient restClient;

    public PriorityPredictor() {
        this.restClient = RestClient.builder()
                .baseUrl("http://127.0.0.1:5000")
                .build();
    }

    public Map<String, Object> predict(
            String title,
            String description) {

        Map<String, String> request = Map.of(
                "title", title,
                "description", description
        );

        return restClient.post()
                .uri("/predict")
                .body(request)
                .retrieve()
                .body(Map.class);
    }
}