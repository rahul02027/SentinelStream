package com.rahul.projects.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FraudResult {

    private String eventId;
    private String userId;
    private String eventType;
    private Double amount;
    private Integer riskScore;
    private String status;
    private List<String> reasons;
    private Long processedAt;

}
