package com.rahul.projects.fraudengine.strategy;

import com.rahul.projects.model.EventPayload;
import org.springframework.stereotype.Component;

@Component
public interface FraudStrategy {

    int calculateRisk(EventPayload payload);
    String getStrategyName();

}
