package com.smarttraffic.traffic_system.controller;

import com.smarttraffic.traffic_system.model.Violation;
import com.smarttraffic.traffic_system.service.SmartTrafficService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/traffic")
public class TrafficController {

    @Autowired
    private SmartTrafficService service;

    // =========================
    // API 1: Process Violation
    // =========================

    @PostMapping("/process")
    public Object processViolation(
            @RequestParam String vehicleId,
            @RequestParam double speed,
            @RequestParam String zone,
            @RequestParam boolean isEmergency
    ) {

        SmartTrafficService.ViolationRecord result =
                service.processEvent(vehicleId, speed, zone, isEmergency);

        if (result == null) {
            return "No violation detected";
        }

        return result;
    }

    // =========================
    // API 2: Get All Violations
    // =========================

    @GetMapping("/all")
    public List<Violation> getAllViolations() {
        return service.getAllViolations();
    }
}