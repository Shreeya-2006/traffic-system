package com.smarttraffic.traffic_system.repository;

import com.smarttraffic.traffic_system.model.Violation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ViolationRepository extends JpaRepository<Violation, Long> {
}