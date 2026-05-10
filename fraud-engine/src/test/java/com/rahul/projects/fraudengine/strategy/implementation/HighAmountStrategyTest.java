package com.rahul.projects.fraudengine.strategy.implementation;

import com.rahul.projects.model.EventPayload;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


public class HighAmountStrategyTest {

    private HighAmountStrategy highAmountStrategy;

    @BeforeEach
    void setUp() {
        highAmountStrategy = new HighAmountStrategy();
    }
    @Test
    void shouldReturn80WhenAmountGreaterThan1000() {
        EventPayload payload = new EventPayload();
        payload.setAmount(1209.00);

        int riskScore = highAmountStrategy.calculateRisk(payload);

        Assertions.assertEquals(80, riskScore);
    }

    @Test
    void shouldReturn0WhenAmountLessThan1000() {
        EventPayload payload = new EventPayload();
        payload.setAmount(500.00);

        int riskScore = highAmountStrategy.calculateRisk(payload);

        Assertions.assertEquals(0, riskScore);
    }

    @Test
    void shouldReturn0WhenAmountIsExactly1000() {
        EventPayload payload = new EventPayload();
        payload.setAmount(1000.00);

        int riskScore = highAmountStrategy.calculateRisk(payload);

        Assertions.assertEquals(0, riskScore);
    }

    @Test
    void shouldReturn0WhenAmountIsNegative() {
        EventPayload payload = new EventPayload();
        payload.setAmount(-1209.00);

        int riskScore = highAmountStrategy.calculateRisk(payload);

        Assertions.assertEquals(0, riskScore);
    }

    @Test
    void shouldReturnCorrectStrategyName() {
        Assertions.assertEquals("High Transaction Amount Rule", highAmountStrategy.getStrategyName());
    }

}
