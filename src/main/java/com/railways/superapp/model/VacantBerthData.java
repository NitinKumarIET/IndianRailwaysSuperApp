package com.railways.superapp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Root wrapper object for IRCTC vbd vacant berth chart JSON files.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class VacantBerthData {

    private String trainNumber;
    private String trainName;
    private String source;
    private String destination;
    private List<BerthRecord> vbd = new ArrayList<>();

    public VacantBerthData() {}

    public String getTrainNumber() { return trainNumber; }
    public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }

    public String getTrainName() { return trainName; }
    public void setTrainName(String trainName) { this.trainName = trainName; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public List<BerthRecord> getVbd() { return vbd; }
    public void setVbd(List<BerthRecord> vbd) { this.vbd = vbd != null ? vbd : new ArrayList<>(); }
}
