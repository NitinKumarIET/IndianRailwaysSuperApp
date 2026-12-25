package com.railways.superapp.model;

import java.time.LocalDateTime;

/**
 * Real-time station capacity stress alarm and actionable Standard Operating Procedure (SOP).
 */
public class CongestionAlert {

    private String alertId;
    private String stationCode;
    private String stationName;
    private String zone;
    private LocalDateTime timestamp;
    private CongestionLevel severity;
    private String title;
    private String description;
    private double capacityUtilizationPercent;
    private String recommendedAction;

    public CongestionAlert() {}

    public CongestionAlert(String alertId, String stationCode, String stationName, String zone,
                           LocalDateTime timestamp, CongestionLevel severity, String title,
                           String description, double capacityUtilizationPercent, String recommendedAction) {
        this.alertId = alertId;
        this.stationCode = stationCode;
        this.stationName = stationName;
        this.zone = zone;
        this.timestamp = timestamp;
        this.severity = severity;
        this.title = title;
        this.description = description;
        this.capacityUtilizationPercent = capacityUtilizationPercent;
        this.recommendedAction = recommendedAction;
    }

    public String getAlertId() { return alertId; }
    public void setAlertId(String alertId) { this.alertId = alertId; }

    public String getStationCode() { return stationCode; }
    public void setStationCode(String stationCode) { this.stationCode = stationCode; }

    public String getStationName() { return stationName; }
    public void setStationName(String stationName) { this.stationName = stationName; }

    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public CongestionLevel getSeverity() { return severity; }
    public void setSeverity(CongestionLevel severity) { this.severity = severity; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getCapacityUtilizationPercent() { return capacityUtilizationPercent; }
    public void setCapacityUtilizationPercent(double capacityUtilizationPercent) { this.capacityUtilizationPercent = capacityUtilizationPercent; }

    public String getRecommendedAction() { return recommendedAction; }
    public void setRecommendedAction(String recommendedAction) { this.recommendedAction = recommendedAction; }
}
