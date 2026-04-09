package com.example.iot.model;

public class AlertEvent {
    private String severity;
    private String machineId;
    private String message;
    private long timestamp;

    public AlertEvent() {
    }

    public AlertEvent(String severity, String machineId, String message, long timestamp) {
        this.severity = severity;
        this.machineId = machineId;
        this.message = message;
        this.timestamp = timestamp;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getMachineId() {
        return machineId;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "AlertEvent{" +
            "severity='" + severity + '\'' +
            ", machineId='" + machineId + '\'' +
            ", message='" + message + '\'' +
            ", timestamp=" + timestamp +
            '}';
    }
}
