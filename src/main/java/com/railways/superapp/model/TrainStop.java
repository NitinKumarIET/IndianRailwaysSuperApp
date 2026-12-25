package com.railways.superapp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.gson.annotations.SerializedName;

/**
 * Model representing an individual commercial stoppage or halt along a train route.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TrainStop {

    @SerializedName(value = "stopNumber", alternate = {"stop_number", "stopNo"})
    private int stopNumber;

    @SerializedName(value = "stationCode", alternate = {"station_code", "code"})
    private String stationCode;

    @SerializedName(value = "stationName", alternate = {"station_name", "name"})
    private String stationName;

    @SerializedName(value = "arrivalTime", alternate = {"arrival_time", "arrival", "arr"})
    private String arrivalTime;

    @SerializedName(value = "departureTime", alternate = {"departure_time", "departure", "dep"})
    private String departureTime;

    @SerializedName(value = "haltMinutes", alternate = {"halt_minutes", "halt"})
    private int haltMinutes;

    @SerializedName(value = "distanceKm", alternate = {"distance_km", "distance"})
    private int distanceKm;

    @SerializedName(value = "day", alternate = {"dayNumber", "day_number"})
    private int day = 1;

    @SerializedName(value = "platform", alternate = {"platformNumber", "pf"})
    private String platform = "1";

    public TrainStop() {}

    public TrainStop(int stopNumber, String stationCode, String stationName,
                     String arrivalTime, String departureTime, int haltMinutes,
                     int distanceKm, int day, String platform) {
        this.stopNumber = stopNumber;
        this.stationCode = stationCode != null ? stationCode.trim().toUpperCase() : "";
        this.stationName = stationName != null ? stationName.trim() : "";
        this.arrivalTime = arrivalTime != null ? arrivalTime.trim() : "--";
        this.departureTime = departureTime != null ? departureTime.trim() : "--";
        this.haltMinutes = haltMinutes;
        this.distanceKm = distanceKm;
        this.day = day > 0 ? day : 1;
        this.platform = platform != null ? platform.trim() : "1";
    }

    public int getStopNumber() { return stopNumber; }
    public void setStopNumber(int stopNumber) { this.stopNumber = stopNumber; }

    public String getStationCode() { return stationCode != null ? stationCode.toUpperCase() : ""; }
    public void setStationCode(String stationCode) { this.stationCode = stationCode; }

    public String getStationName() { return stationName != null ? stationName : ""; }
    public void setStationName(String stationName) { this.stationName = stationName; }

    public String getArrivalTime() { return arrivalTime != null ? arrivalTime : "--"; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }

    public String getDepartureTime() { return departureTime != null ? departureTime : "--"; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }

    public int getHaltMinutes() { return haltMinutes; }
    public void setHaltMinutes(int haltMinutes) { this.haltMinutes = haltMinutes; }

    public int getDistanceKm() { return distanceKm; }
    public void setDistanceKm(int distanceKm) { this.distanceKm = distanceKm; }

    public int getDay() { return day > 0 ? day : 1; }
    public void setDay(int day) { this.day = day; }

    public int getDayNumber() { return getDay(); }
    public void setDayNumber(int dayNumber) { setDay(dayNumber); }

    public String getPlatform() { return platform != null && !platform.isEmpty() ? platform : "--"; }
    public void setPlatform(String platform) { this.platform = platform; }

    public boolean isSource() {
        return "SOURCE".equalsIgnoreCase(arrivalTime) || stopNumber == 1;
    }

    public boolean isDestination() {
        return "DESTINATION".equalsIgnoreCase(departureTime);
    }

    public String getHaltSummary() {
        if (isSource()) return "Starts";
        if (isDestination()) return "Ends";
        if (haltMinutes <= 0) return "--";
        return haltMinutes + " min";
    }

    public String getDayDisplay() {
        return "Day " + getDay();
    }
}
