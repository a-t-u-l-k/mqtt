package com.example.iot.model;

public class DeviceTelemetry {
    private String site;
    private String line;
    private String machineId;
    private long timestamp;
    private double temperatureC;
    private double vibrationMmS;
    private double powerKw;

    public DeviceTelemetry() {
    }

    public DeviceTelemetry(String site, String line, String machineId, long timestamp,
                           double temperatureC, double vibrationMmS, double powerKw) {
        this.site = site;
        this.line = line;
        this.machineId = machineId;
        this.timestamp = timestamp;
        this.temperatureC = temperatureC;
        this.vibrationMmS = vibrationMmS;
        this.powerKw = powerKw;
    }

    public String getSite() {
        return site;
    }

    public void setSite(String site) {
        this.site = site;
    }

    public String getLine() {
        return line;
    }

    public void setLine(String line) {
        this.line = line;
    }

    public String getMachineId() {
        return machineId;
    }

    public void setMachineId(String machineId) {
        this.machineId = machineId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public double getTemperatureC() {
        return temperatureC;
    }

    public void setTemperatureC(double temperatureC) {
        this.temperatureC = temperatureC;
    }

    public double getVibrationMmS() {
        return vibrationMmS;
    }

    public void setVibrationMmS(double vibrationMmS) {
        this.vibrationMmS = vibrationMmS;
    }

    public double getPowerKw() {
        return powerKw;
    }

    public void setPowerKw(double powerKw) {
        this.powerKw = powerKw;
    }

    @Override
    public String toString() {
        return "DeviceTelemetry{" +
            "site='" + site + '\'' +
            ", line='" + line + '\'' +
            ", machineId='" + machineId + '\'' +
            ", timestamp=" + timestamp +
            ", temperatureC=" + temperatureC +
            ", vibrationMmS=" + vibrationMmS +
            ", powerKw=" + powerKw +
            '}';
    }
}
