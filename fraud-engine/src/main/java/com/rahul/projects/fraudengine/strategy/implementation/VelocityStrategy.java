package com.rahul.projects.fraudengine.strategy.implementation;

import com.rahul.projects.fraudengine.strategy.FraudStrategy;
import com.rahul.projects.model.EventPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.rahul.projects.fraudengine.service.VelocityGuard;

@Component
@RequiredArgsConstructor
public class VelocityStrategy implements FraudStrategy {

    private final VelocityGuard velocityGuard;

    @Override
    public int calculateRisk(EventPayload payload) {
        long count = velocityGuard.checkVelocity(payload.getUserId(),60);

        if(count > 10) return 100;
        if(count > 5) return 50;
        if(count == -500) {
            return payload.getAmount() > 100 ? 100 : 50;
        }

        return 0;
    }

    @Override
    public String getStrategyName() {
        return "High Velocity Detection";
    }
}
