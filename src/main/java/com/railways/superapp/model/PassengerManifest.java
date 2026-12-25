package com.railways.superapp.model;

import java.time.LocalTime;

/**
 * Passenger manifest for arriving/terminating or departing trains at a station.
 */
public class PassengerManifest {

    private String manifestId;
    private String trainNumber;
    private String trainName;
    private LocalTime arrivalTime;
    private LocalTime departureTime;
    private int alightingPassengers;
    private int boardingPassengers;
    private int coachCount;

    public PassengerManifest() {}

    public PassengerManifest(String manifestId, String trainNumber, String trainName,
                             LocalTime arrivalTime, LocalTime departureTime,
                             int alightingPassengers, int boardingPassengers, int coachCount) {
        this.manifestId = manifestId;
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.alightingPassengers = alightingPassengers;
        this.boardingPassengers = boardingPassengers;
        this.coachCount = coachCount;
    }

    public String getManifestId() { return manifestId; }
    public void setManifestId(String manifestId) { this.manifestId = manifestId; }

    public String getTrainNumber() { return trainNumber; }
    public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }

    public String getTrainName() { return trainName; }
    public void setTrainName(String trainName) { this.trainName = trainName; }

    public LocalTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalTime arrivalTime) { this.arrivalTime = arrivalTime; }

    public LocalTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalTime departureTime) { this.departureTime = departureTime; }

    public int getAlightingPassengers() { return alightingPassengers; }
    public void setAlightingPassengers(int alightingPassengers) { this.alightingPassengers = alightingPassengers; }

    public int getBoardingPassengers() { return boardingPassengers; }
    public void setBoardingPassengers(int boardingPassengers) { this.boardingPassengers = boardingPassengers; }

    public int getCoachCount() { return coachCount; }
    public void setCoachCount(int coachCount) { this.coachCount = coachCount; }
}
