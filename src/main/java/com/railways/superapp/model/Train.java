package com.railways.superapp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Domain entity representing an Indian Railways train with full route schedule,
 * operating days, category, and onboard amenities.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Train {

    @SerializedName(value = "trainNumber", alternate = {"train_number", "number"})
    private String trainNumber;

    @SerializedName(value = "trainName", alternate = {"train_name", "name"})
    private String trainName;

    @SerializedName(value = "sourceCode", alternate = {"source_code", "sourceStation", "source"})
    private String sourceCode;

    @SerializedName(value = "sourceName", alternate = {"source_name"})
    private String sourceName;

    @SerializedName(value = "destinationCode", alternate = {"destination_code", "destinationStation", "destination"})
    private String destinationCode;

    @SerializedName(value = "destinationName", alternate = {"destination_name"})
    private String destinationName;

    @SerializedName(value = "trainType", alternate = {"train_type", "type"})
    private String trainType = "Express";

    @SerializedName(value = "runningDays", alternate = {"running_days", "days"})
    private List<String> runningDays = new ArrayList<>();

    @SerializedName(value = "classes", alternate = {"availableClasses"})
    private List<String> classes = new ArrayList<>();

    @SerializedName(value = "pantryAvailable", alternate = {"pantry_available", "hasPantry"})
    private boolean pantryAvailable = false;

    @SerializedName(value = "totalDistanceKm", alternate = {"total_distance_km", "distanceKm"})
    private int totalDistanceKm = 0;

    @SerializedName(value = "totalDuration", alternate = {"total_duration", "duration"})
    private String totalDuration = "";

    @SerializedName("schedule")
    private List<TrainStop> schedule = new ArrayList<>();

    public Train() {}

    public Train(String trainNumber, String trainName, String sourceCode, String sourceName,
                 String destinationCode, String destinationName, String trainType,
                 List<String> runningDays, List<String> classes, boolean pantryAvailable,
                 int totalDistanceKm, String totalDuration, List<TrainStop> schedule) {
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.sourceCode = sourceCode;
        this.sourceName = sourceName;
        this.destinationCode = destinationCode;
        this.destinationName = destinationName;
        this.trainType = trainType;
        if (runningDays != null) this.runningDays = runningDays;
        if (classes != null) this.classes = classes;
        this.pantryAvailable = pantryAvailable;
        this.totalDistanceKm = totalDistanceKm;
        this.totalDuration = totalDuration;
        if (schedule != null) this.schedule = schedule;
    }

    public String getTrainNumber() { return trainNumber != null ? trainNumber.trim() : ""; }
    public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }

    public String getTrainName() { return trainName != null ? trainName.trim() : ""; }
    public void setTrainName(String trainName) { this.trainName = trainName; }

    public String getSourceCode() { return sourceCode != null ? sourceCode.toUpperCase() : ""; }
    public void setSourceCode(String sourceCode) { this.sourceCode = sourceCode; }

    public String getSourceName() { return sourceName != null ? sourceName : ""; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }

    public String getSourceStation() { return getSourceCode(); }

    public String getDestinationCode() { return destinationCode != null ? destinationCode.toUpperCase() : ""; }
    public void setDestinationCode(String destinationCode) { this.destinationCode = destinationCode; }

    public String getDestinationName() { return destinationName != null ? destinationName : ""; }
    public void setDestinationName(String destinationName) { this.destinationName = destinationName; }

    public String getDestinationStation() { return getDestinationCode(); }

    public String getTrainType() { return trainType != null ? trainType : "Express"; }
    public void setTrainType(String trainType) { this.trainType = trainType; }

    public List<String> getRunningDays() { return runningDays != null ? runningDays : new ArrayList<>(); }
    public void setRunningDays(List<String> runningDays) { this.runningDays = runningDays; }

    public List<String> getClasses() { return classes != null ? classes : new ArrayList<>(); }
    public void setClasses(List<String> classes) { this.classes = classes; }

    public List<String> getAvailableClasses() { return getClasses(); }
    public void setAvailableClasses(List<String> availableClasses) { setClasses(availableClasses); }

    public boolean isPantryAvailable() { return pantryAvailable; }
    public void setPantryAvailable(boolean pantryAvailable) { this.pantryAvailable = pantryAvailable; }

    public boolean isHasPantry() { return isPantryAvailable(); }
    public void setHasPantry(boolean hasPantry) { setPantryAvailable(hasPantry); }

    public int getTotalDistanceKm() { return totalDistanceKm; }
    public void setTotalDistanceKm(int totalDistanceKm) { this.totalDistanceKm = totalDistanceKm; }

    public String getTotalDuration() { return totalDuration != null ? totalDuration : ""; }
    public void setTotalDuration(String totalDuration) { this.totalDuration = totalDuration; }

    public double getAverageSpeedKmph() {
        if (totalDistanceKm <= 0) return 0.0;
        // Parse duration like "8h 35m"
        int mins = 0;
        if (totalDuration != null && totalDuration.contains("h")) {
            try {
                String[] parts = totalDuration.split("h");
                mins += Integer.parseInt(parts[0].trim()) * 60;
                if (parts.length > 1 && parts[1].contains("m")) {
                    mins += Integer.parseInt(parts[1].replace("m", "").trim());
                }
            } catch (Exception ignored) {}
        }
        if (mins <= 0) mins = 600;
        return (double) totalDistanceKm / (mins / 60.0);
    }

    public List<TrainStop> getSchedule() { return schedule != null ? schedule : new ArrayList<>(); }
    public void setSchedule(List<TrainStop> schedule) { this.schedule = schedule; }

    public int getTotalHalts() {
        return Math.max(0, schedule.size() - 2);
    }

    public boolean runsOnDay(String dayOfWeek) {
        if (runningDays == null || runningDays.isEmpty()) return true;
        if (runningDays.size() >= 7) return true;
        String dayUpper = dayOfWeek.trim().toUpperCase();
        for (String d : runningDays) {
            if (d.equalsIgnoreCase("Daily") || d.equalsIgnoreCase("ALL") || d.toUpperCase().startsWith(dayUpper.substring(0, Math.min(3, dayUpper.length())))) {
                return true;
            }
        }
        return false;
    }

    public String getRunningDaysSummary() {
        if (runningDays == null || runningDays.isEmpty() || runningDays.size() >= 7) {
            return "Daily";
        }
        return String.join(", ", runningDays);
    }

    public String getClassesSummary() {
        if (classes == null || classes.isEmpty()) {
            return "General";
        }
        return String.join(", ", classes);
    }

    public String getFullDisplayString() {
        return getTrainNumber() + " - " + getTrainName() + " (" + getTrainType() + ")";
    }

    @Override
    public String toString() {
        return getFullDisplayString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Train other)) return false;
        return Objects.equals(getTrainNumber(), other.getTrainNumber());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getTrainNumber());
    }
}
