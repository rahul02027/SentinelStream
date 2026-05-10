package com.rahul.projects.fraudengine.consumer;

import com.rahul.projects.model.EventPayload;
import com.rahul.projects.model.FraudResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.stereotype.Service;
import com.rahul.projects.fraudengine.strategy.FraudStrategy;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class FraudAnalyzer {

    private final List<FraudStrategy> strategies;
    private final KafkaTemplate<String , FraudResult> fraudResultKafkaTemplate;
    @RetryableTopic(
            attempts = "3",
            backOff = @BackOff(delay = 2000 , multiplier = 2.0),
            dltStrategy = DltStrategy.FAIL_ON_ERROR,
            autoStartDltHandler = "true"
    )
    @KafkaListener(
            topics = "fraud-check-topic",
            groupId = "fraud-engine-group",
            containerFactory = "kafkaListenerContainerFactory"
    )

    public void analyze(EventPayload payload) {
        log.info("Starting analysis for Event ID: {} | User: {} | Thread: {}",
                payload.getEventId(), payload.getUserId(), Thread.currentThread().getName());

        // Simulating a crash for a specific "bad" ID to test the DLQ
            if ("fail-me-123".equals(payload.getUserId())) {
            throw new RuntimeException("Simulated Poison Pill!");
        }

        FraudResult result = calculateFraudResult(payload);
        fraudResultKafkaTemplate.send("fraud-result-topic" , payload.getUserId() , result);

        log.info("Analysis Complete for {}. Max Score: {} | Status: {} | Reasons: {}",
                result.getEventId(), result.getRiskScore(), result.getStatus(), result.getReasons());

    }

    @DltHandler
    public void handleDeadLetter(ConsumerRecord<String, ?> record) {
        Header exceptionHeader = record.headers().lastHeader("kafka_exception-message");
        String exceptionMessage = exceptionHeader != null
                ? new String(exceptionHeader.value(), StandardCharsets.UTF_8)
                : "n/a";

        Object value = record.value();

        EventPayload payload = null;
        if (value instanceof EventPayload eventPayload) {
            payload = eventPayload;
        }

        log.error("DLT received | topic={} | key={} | exception={} | payload={}",
                record.topic(),
                record.key(),
                exceptionMessage,
                value);

        if (payload == null) {
            log.error("Skipping failure-result publish because DLT payload is not EventPayload. Actual type={}",
                    value != null ? value.getClass().getName() : "null");
            return;
        }

        FraudResult failureResult = FraudResult.builder()
                .eventId(payload.getEventId())
                .userId(payload.getUserId())
                .eventType(payload.getEventType())
                .amount(payload.getAmount())
                .riskScore(0)
                .status("SYSTEM_FAILURE")
                .reasons(List.of("Moved to Dead Letter Queue after max retries",
                        "Cause: " + exceptionMessage))
                .processedAt(System.currentTimeMillis())
                .build();

        fraudResultKafkaTemplate.send("fraud-result-topic", payload.getUserId(), failureResult);

        log.error("EVENT MOVED TO DLT: {} from topic {}", payload.getEventId(), record.topic());
    }


    public FraudResult calculateFraudResult(EventPayload payload) {
        List<String>rejectionReasons = new ArrayList<>();
        int maxRiskScore = 0;

        for(FraudStrategy  strategy : strategies) {
            int score = strategy.calculateRisk(payload);
            if(score > 0) {
                maxRiskScore = Math.max(maxRiskScore , score);
                rejectionReasons.add(strategy.getStrategyName() + " (Score: " + score + ")");
            }
        }

        String status = determineScore(maxRiskScore);

        return  FraudResult.builder()
                .eventId(payload.getEventId())
                .userId(payload.getUserId())
                .eventType(payload.getEventType())
                .amount(payload.getAmount())
                .riskScore(maxRiskScore)
                .status(status)
                .reasons(rejectionReasons)
                .processedAt(System.currentTimeMillis())
                .build();



    }


    private String determineScore(int score) {
        if(score > 80) return "BLOCKED";
        if(score > 40) return "FLAGGED";
        return "APPROVED";
    }
}
