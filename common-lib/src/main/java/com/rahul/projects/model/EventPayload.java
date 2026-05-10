package com.rahul.projects.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class EventPayload {
    @Null
    private String eventId;

    @NotBlank(message = "userId is required")
    private String userId;

    @NotBlank(message = "eventType is required")
    private String eventType;

    @NotNull(message = "amount is required")
    @PositiveOrZero(message = "amount must be positive or zero")
    private Double amount;

    @NotNull(message = "timestamp is required")
    private Long timestamp;

    // Metadata holds domain-specific info (IP address, Device ID, etc.)
    private Map<String, String> metadata;
}
