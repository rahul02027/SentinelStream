package com.rahul.projects.fraudengine.service;

import com.rahul.projects.service.VelocityService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class VelocityGuard {

    private final VelocityService velocityService;

    @CircuitBreaker(name = "redisVelocity" , fallbackMethod = "fallbackVelocity")
    public long checkVelocity(String userId , int windowSeconds){
        // This is the call that might fail if Redis is down
        return velocityService.recordAndGetCountWithLock(userId,windowSeconds);
    }

    public long fallbackVelocity(String userId , Throwable t){
        log.error("CIRCUIT BREAKER ACTIVE! Redis is down or slow. Falling back. Error: {}", t.getMessage());
        return -500;
    }

}
