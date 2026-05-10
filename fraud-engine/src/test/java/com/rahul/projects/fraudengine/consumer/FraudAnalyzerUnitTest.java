package com.rahul.projects.fraudengine.consumer;

import com.rahul.projects.model.EventPayload;
import com.rahul.projects.model.FraudResult;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import com.rahul.projects.fraudengine.strategy.FraudStrategy;
import com.rahul.projects.fraudengine.strategy.implementation.HighAmountStrategy;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class FraudAnalyzerUnitTest {


    private List<FraudStrategy> strategies;

    @Mock
    private HighAmountStrategy highAmountStrategy;

    @InjectMocks
    private FraudAnalyzer fraudAnalyzer;

    private EventPayload payload;
    @BeforeEach
    void setUp() {

        strategies = List.of(highAmountStrategy); // Real list with mock strategy
        fraudAnalyzer = new FraudAnalyzer(strategies, null);

        payload = new EventPayload();

        payload.setEventId("evt-123");
        payload.setUserId("user-456");
        payload.setEventType("PURCHASE");
        payload.setAmount(1200.0);
    }


    @Test
    void calculateFraudResult_WithHighAmount_ShouldFlagWithReason() {

        Mockito.when(highAmountStrategy.calculateRisk(payload)).thenReturn(80);
        Mockito.when(highAmountStrategy.getStrategyName()).thenReturn("High Transaction Amount Rule");

        FraudResult result = fraudAnalyzer.calculateFraudResult(payload);

        Assertions.assertEquals(80,result.getRiskScore());
        Assertions.assertEquals("FLAGGED",result.getStatus());
        Assertions.assertEquals(1,result.getReasons().size());
        Assertions.assertEquals("High Transaction Amount Rule (Score: 80)", result.getReasons().get(0));

        Mockito.verify(highAmountStrategy).calculateRisk(payload);

    }

    @Test
    void calculateFraudResult_NoStrategies_ShouldApprove() {
        fraudAnalyzer = new FraudAnalyzer(List.of() , null);
        FraudResult result = fraudAnalyzer.calculateFraudResult(payload);
        Assertions.assertEquals(0,fraudAnalyzer.calculateFraudResult(payload).getRiskScore());
        Assertions.assertEquals("APPROVED",result.getStatus());
        Assertions.assertTrue(result.getReasons().isEmpty());
    }
    @Test
    void calculateFraudResult_MultipleStrategies_ShouldTakeMaxAndAllReasons()
    {
        FraudStrategy lowStrategy = Mockito.mock(FraudStrategy.class);

        Mockito.when(lowStrategy.calculateRisk(payload)).thenReturn(50);
        Mockito.when(lowStrategy.getStrategyName()).thenReturn("Low Transaction Amount Rule");

        Mockito.when(highAmountStrategy.calculateRisk(payload)).thenReturn(90);
        Mockito.when(highAmountStrategy.getStrategyName()).thenReturn("High Transaction Amount Rule");

        fraudAnalyzer = new FraudAnalyzer(List.of(highAmountStrategy , lowStrategy), null);

        FraudResult result = fraudAnalyzer.calculateFraudResult(payload);

        Assertions.assertEquals(90,result.getRiskScore());
        Assertions.assertEquals("BLOCKED",result.getStatus());
        Assertions.assertEquals(2,result.getReasons().size());
        Mockito.verify(highAmountStrategy).calculateRisk(payload);
        Mockito.verify(lowStrategy).calculateRisk(payload);


    }
}
