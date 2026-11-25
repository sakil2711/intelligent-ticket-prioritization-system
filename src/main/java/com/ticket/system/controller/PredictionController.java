package com.ticket.system.controller;

import com.ticket.system.dto.PriorityPredictionRequest;
import com.ticket.system.dto.PriorityPredictionResponse;
import com.ticket.system.prediction.PriorityPredictor;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/predict")
public class PredictionController {

    private final PriorityPredictor priorityPredictor;

    public PredictionController(PriorityPredictor priorityPredictor) {
        this.priorityPredictor = priorityPredictor;
    }

    @PostMapping("/priority")
    public PriorityPredictionResponse predictPriority(
            @Valid @RequestBody PriorityPredictionRequest request) {

        Map<String, Object> prediction =
                priorityPredictor.predict(
                        request.getTitle(),
                        request.getDescription()
                );

        String priority =
                prediction.get("priority").toString();

        int slaHours =
                Integer.parseInt(
                        prediction.get("sla_hours").toString()
                );

        return new PriorityPredictionResponse(
                priority,
                slaHours
        );
    }
}