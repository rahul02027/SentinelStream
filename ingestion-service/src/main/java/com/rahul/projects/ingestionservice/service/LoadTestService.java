package com.rahul.projects.ingestionservice.service;

import com.rahul.projects.model.EventPayload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

@Service
@Slf4j
@RequiredArgsConstructor
public class LoadTestService {

    private final KafkaTemplate<String, EventPayload> kafkaTemplate;

    public void runParallelLoadTest(int totalMessages , String userId){

        log.info("Starting parallel load test: {} messages for user {}", totalMessages, userId);

        // Using Project Loom Virtual Threads to fire Kafka messages in parallel
        try(var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, totalMessages).forEach(i -> {
                executor.submit(() ->  {
                    EventPayload payload = EventPayload.builder()
                            .eventId(UUID.randomUUID().toString())
                            .userId(userId)
                            .amount(Math.random() * 100)
                            .eventType("PAYMENT")
                            .timestamp(System.currentTimeMillis())
                            .build();
                    // Sending with userId as key to ensure ordering within the same partition
                    kafkaTemplate.send("fraud-check-topic", userId, payload);

                });
            });

        }
        log.info("Finished submitting all load test tasks.");

    }
}
