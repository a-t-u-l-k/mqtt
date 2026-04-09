package com.example.iot;

import com.example.iot.model.AlertEvent;
import com.example.iot.model.DeviceTelemetry;

import java.util.Optional;

public class RuleEngine {

    public Optional<AlertEvent> evaluate(DeviceTelemetry telemetry) {
        String severity = null;
        String message = null;

        // Example production-style composite condition for predictive maintenance
        if (telemetry.getTemperatureC() > 80.0 && telemetry.getVibrationMmS() > 6.5) {
            severity = "CRITICAL";
            message = "High temperature + vibration risk (possible bearing failure)";
        } else if (telemetry.getTemperatureC() > 75.0) {
            severity = "HIGH";
            message = "Temperature above safe threshold";
        } else if (telemetry.getVibrationMmS() > 5.0) {
            severity = "MEDIUM";
            message = "Vibration trend abnormal";
        } else if (telemetry.getPowerKw() > 12.0) {
            severity = "LOW";
            message = "Power draw above baseline";
        }

        if (severity == null) {
            return Optional.empty();
        }

        return Optional.of(new AlertEvent(
            severity,
            telemetry.getMachineId(),
            message,
            System.currentTimeMillis()
        ));
    }
}
