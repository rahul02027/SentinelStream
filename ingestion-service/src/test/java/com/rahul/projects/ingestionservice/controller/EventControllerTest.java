package com.rahul.projects.ingestionservice.controller;

import com.rahul.projects.model.EventPayload;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

import static org.hamcrest.Matchers.matchesPattern;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(EventController.class)
@AutoConfigureMockMvc(addFilters = false)
public class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private KafkaTemplate<String, EventPayload> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void ingestEvent_generatesUuidAndSendsToKafka() throws Exception {

        EventPayload eventPayload = EventPayload
                .builder()
                .userId("user123")
                .eventType("PURCHASE")
                .amount(5000.0)
                .timestamp(System.currentTimeMillis())
                .metadata(Map.of("ip", "192.168.1.1", "device", "iPhone"))
                .build();

        mockMvc.perform(post("/api/v1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("utf-8")
                        .content(objectMapper.writeValueAsString(eventPayload)))
                .andDo(print())
                .andExpect(status().isAccepted())
                .andExpect(content().string(matchesPattern("Event queued for processing: [0-9a-fA-F\\-]{36}")));

        verify(kafkaTemplate).send(eq("fraud-check-topic"), eq("user123"), any(EventPayload.class));
    }

    @Test
    void ingestEvent_returns503_whenKafkaFails() throws Exception {

        EventPayload eventPayload = EventPayload
                .builder()
                .userId("user123")
                .eventType("PURCHASE")
                .amount(5000.0)
                .timestamp(System.currentTimeMillis())
                .metadata(Map.of("ip", "192.168.1.1", "device", "iPhone"))
                .build();

        when(kafkaTemplate.send(anyString(), anyString(),  any(EventPayload.class)))
                .thenThrow(new RuntimeException("Kafka unavailable"));

        mockMvc.perform(post("/api/v1/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("utf-8")
                        .content(objectMapper.writeValueAsString(eventPayload)))
                .andDo(print())
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().string("Failed to queue event. Please try again."));

        verify(kafkaTemplate).send(anyString(), anyString(),  any(EventPayload.class));
    }
}
