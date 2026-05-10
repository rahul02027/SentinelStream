package com.rahul.projects.fraudengine.strategy.implementation;

import com.rahul.projects.model.EventPayload;
import org.springframework.stereotype.Component;
import com.rahul.projects.fraudengine.strategy.FraudStrategy;

@Component
public class HighAmountStrategy implements FraudStrategy {

    @Override
    public int calculateRisk(EventPayload payload) {
        return payload.getAmount() > 1000 ? 80 : 0;
    }

    @Override
    public String getStrategyName() {
        return "High Transaction Amount Rule";
    }
}
