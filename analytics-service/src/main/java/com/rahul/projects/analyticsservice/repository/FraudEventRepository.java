package com.rahul.projects.analyticsservice.repository;

import com.rahul.projects.analyticsservice.entity.FraudEventRecord;
import org.springframework.data.jpa.repository.JpaRepository;


public interface FraudEventRepository extends JpaRepository<FraudEventRecord , Long> {
}
