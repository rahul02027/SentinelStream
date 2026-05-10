package com.rahul.projects.analyticsservice.service;

import com.rahul.projects.analyticsservice.entity.FraudEventRecord;
import com.rahul.projects.analyticsservice.repository.FraudEventRepository;
import com.rahul.projects.model.FraudResult;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.stereotype.Service;



@Service
@Slf4j
@RequiredArgsConstructor
public class AnalyticsListener {

    private final FraudEventRepository repository;
    @RetryableTopic(
            attempts = "3",
            backOff = @BackOff(delay = 1000, multiplier = 2.0),
            dltStrategy = DltStrategy.FAIL_ON_ERROR,
            autoStartDltHandler = "true"
    )
    @KafkaListener(topics = "fraud-result-topic", groupId = "analytics-group")
    @Transactional
    public void consumeFraudResult(FraudResult result){
        log.info("Analytics received result: EventId={}, Approved={}",
                result.getEventId(), result.getStatus());
        // Logic: Update a daily counter or save to a Time-Series DB
        if (!result.getStatus().equals("Approved")) {
            log.warn("ALERT: Fraud detected for user {}. Incrementing alert metrics.",
                    result.getUserId());
        }

        FraudEventRecord record = FraudEventRecord.builder()
                .eventType(result.getEventType())
                .amount(result.getAmount())
                .riskScore(result.getRiskScore())
                .status(result.getStatus())
                .reasons(result.getReasons())
                .analyzedAt(System.currentTimeMillis())
                .build();   
        System.out.println(record);
        repository.save(record);

        // metrics.recordTransaction(result.getAmount(), !result.getStatus().equals("Approved"));
    }
    @DltHandler
    public void handleAnalyticsDlt(FraudResult result) {
        // Log this specifically so you know your Database is having issues
        log.error("CRITICAL: Result lost to Analytics DLT: {}", result.getEventId());
    }
}
