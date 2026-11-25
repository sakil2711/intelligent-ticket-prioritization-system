package com.ticket.system.prediction;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class DuplicatePredictor {

    private final RestClient restClient;

    public DuplicatePredictor() {

        this.restClient = RestClient.builder()
                .baseUrl("http://127.0.0.1:5000")
                .build();
    }

    public Map<String, Object> checkDuplicate(
            String title,
            String description,
            List<Map<String, Object>> existingTickets) {

        Map<String, Object> request = Map.of(
                "title", title,
                "description", description,
                "existingTickets", existingTickets
        );

        return restClient.post()
                .uri("/check-duplicate")
                .body(request)
                .retrieve()
                .body(Map.class);
    }
}