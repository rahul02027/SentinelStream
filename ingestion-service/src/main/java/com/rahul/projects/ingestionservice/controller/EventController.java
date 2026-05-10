package com.rahul.projects.ingestionservice.controller;

import com.rahul.projects.model.EventPayload;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;


@RestController
@RequestMapping("api/v1/events")
@RequiredArgsConstructor
public class EventController {
    private final KafkaTemplate<String, EventPayload> kafkaTemplate;

    @PostMapping
    public ResponseEntity<String>ingestEvent(@Valid @RequestBody EventPayload event) {

        System.out.println("ingest event:" + event);
        if(event.getEventId() == null)
        {
            event.setEventId(UUID.randomUUID().toString());
        }

        try {
            kafkaTemplate.send("fraud-check-topic", event.getUserId(), event);
            return ResponseEntity.accepted()
                    .body("Event queued for processing: " + event.getEventId());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Failed to queue event. Please try again.");
        }
    }
}
