package com.rahul.projects.analyticsservice.entity;

import jakarta.persistence.*;
import lombok.*;


import java.util.List;

@Entity
@Table(name = "fraud_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FraudEventRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String eventType;
    private Double amount;
    private Integer riskScore;
    private String status;
    @ElementCollection
    @CollectionTable(name = "fraud_event_reasons", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name="reason")
    private List<String> reasons;
    private Long analyzedAt;
}
