package com.railways.superapp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Ordered list of commercial stoppages for a train journey.
 */
public class TrainSchedule {

    private String trainNumber;
    private String trainName;
    private List<Station> commercialStoppages = new ArrayList<>();

    public TrainSchedule() {}

    public TrainSchedule(String trainNumber, String trainName, List<Station> commercialStoppages) {
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.commercialStoppages = commercialStoppages != null ? commercialStoppages : new ArrayList<>();
    }

    public String getTrainNumber() { return trainNumber; }
    public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }

    public String getTrainName() { return trainName; }
    public void setTrainName(String trainName) { this.trainName = trainName; }

    public List<Station> getCommercialStoppages() { return commercialStoppages; }
    public void setCommercialStoppages(List<Station> commercialStoppages) { this.commercialStoppages = commercialStoppages; }

    public Station getOrigin() {
        return commercialStoppages.isEmpty() ? null : commercialStoppages.get(0);
    }

    public Station getDestination() {
        return commercialStoppages.isEmpty() ? null : commercialStoppages.get(commercialStoppages.size() - 1);
    }
}
