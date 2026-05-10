package com.rahul.projects.service;

import com.rahul.projects.util.StateConstants;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class VelocityService {

    private final StringRedisTemplate redisTemplate;
    private final RedissonClient redissonClient;
    private final MeterRegistry meterRegistry;

    public long recordAndGetCountWithLock(String userId, int windowSeconds) {

        String lockKey = StateConstants.LOCK_PREFIX + userId;
        RLock lock = redissonClient.getLock(lockKey);

        try
        {
            // Attempt to acquire lock for 2 seconds, hold for 5 seconds max
            if(lock.tryLock(2,5, TimeUnit.SECONDS)) {
                try {
                    return recordAndGetCount(userId, windowSeconds);
                }
                finally {
                    lock.unlock();
                }
            }
            else {
                // --- THIS IS THE ELSE CASE ---
                meterRegistry.counter("fraud.velocity.lock.timeout", "user_id", userId).increment();
                log.warn("Lock timeout for user: {}. System under heavy load.", userId);
                return -1; // Special flag indicating "System Busy"
            }
        }

        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            log.error("Locking interrupted for user: {}", userId);
            return -1;
        }


    }

    public long recordAndGetCount(String userId , int windowSeconds) {

        String key = StateConstants.VELOCITY_PREFIX + userId;
        long now =  Instant.now().toEpochMilli();
        long windowStart = now - (windowSeconds * 1000L);

        // 1. Remove events older than the window
        redisTemplate.opsForZSet().removeRangeByScore(key, 0, windowStart);

        // 2. Add current event (using current time as score and value)
        // We add a random suffix to the value to ensure uniqueness if 2 events happen at the same ms
        redisTemplate.opsForZSet().add(key, now + ":" + Math.random(), now);
        // 3. Get total count in the window
        Long count = redisTemplate.opsForZSet().zCard(key);

        redisTemplate.expire(key, java.time.Duration.ofSeconds(windowSeconds + 5));

        return count != null ? count : 0;


    }

}
