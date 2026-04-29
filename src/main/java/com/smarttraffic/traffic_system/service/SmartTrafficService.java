package com.smarttraffic.traffic_system.service;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

import com.smarttraffic.traffic_system.model.Violation;
import com.smarttraffic.traffic_system.repository.ViolationRepository;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class SmartTrafficService {

    @Autowired
    private ViolationRepository repository;

    // =========================
    // INNER CLASSES
    // =========================

    public static class VehicleEvent {
        public String vehicleId;
        public double speed;
        public String zone;
        public boolean isEmergencyVehicle;

        public VehicleEvent(String vehicleId, double speed, String zone, boolean isEmergencyVehicle) {
            this.vehicleId = vehicleId;
            this.speed = speed;
            this.zone = zone;
            this.isEmergencyVehicle = isEmergencyVehicle;
        }
    }

    public static class ViolationRecord {
        public String vehicleId;
        public double speed;
        public String zone;
        public int fine;

        public ViolationRecord(String vehicleId, double speed, String zone, int fine) {
            this.vehicleId = vehicleId;
            this.speed = speed;
            this.zone = zone;
            this.fine = fine;
        }
    }

    // =========================
    // RULES
    // =========================

    Predicate<VehicleEvent> violationFilter = event ->
            event.speed > 80 && !event.isEmergencyVehicle;

    Function<Double, Integer> fineCalculator = speed -> {
        if (speed > 120) return 5000;
        else if (speed > 100) return 2000;
        else return 1000;
    };

    // =========================
    // MAIN METHOD (UPDATED)
    // =========================

    public ViolationRecord processEvent(String vehicleId, double speed, String zone, boolean isEmergency) {

        VehicleEvent event = new VehicleEvent(vehicleId, speed, zone, isEmergency);

        // No violation case
        if (!violationFilter.test(event)) {
            return null;
        }

        String safeVehicleId = Optional.ofNullable(event.vehicleId).orElse("UNKNOWN");
        String safeZone = Optional.ofNullable(event.zone).orElse("UNKNOWN_ZONE");

        int fine = fineCalculator.apply(event.speed);

        // ✅ SAVE TO DATABASE
        Violation violation = new Violation(safeVehicleId, event.speed, safeZone, fine);
        repository.save(violation);

        return new ViolationRecord(safeVehicleId, event.speed, safeZone, fine);
    }
    public List<Violation> getAllViolations() {
        return repository.findAll();
    }
}