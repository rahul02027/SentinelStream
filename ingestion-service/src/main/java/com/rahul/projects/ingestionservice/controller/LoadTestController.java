package com.rahul.projects.ingestionservice.controller;

import com.rahul.projects.ingestionservice.service.LoadTestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@Slf4j
public class LoadTestController {

    private final LoadTestService loadTestService;

    @PostMapping("/load")
    public ResponseEntity<String> triggerLoad(
            @RequestParam(defaultValue = "100") int count,
            @RequestParam(defaultValue = "test-user") String userId) {

        log.info("REST request to trigger load test: count={}, userId={}", count, userId);

        // Non-blocking trigger
        loadTestService.runParallelLoadTest(count, userId);

        return ResponseEntity.ok("Load test started for " + count + " messages. Check Fraud Engine logs/metrics.");
    }
}
