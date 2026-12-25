package com.railways.superapp.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregated report of passenger boarding and occupancy across an entire train run.
 */
public class TrainBoardingReport {

    private String trainNumber;
    private String trainName;
    private LocalDate travelDate;
    private String sourceStation;
    private String destinationStation;
    private String chartStatus;
    private String dataSource;
    private LocalDateTime generatedAt = LocalDateTime.now();
    private int totalCapacity;
    private int totalBoarded;
    private int totalDeboarded;
    private List<StationBoardingSummary> stationSummaries = new ArrayList<>();
    private List<CoachComposition> coaches = new ArrayList<>();

    public TrainBoardingReport() {}

    public TrainBoardingReport(String trainNumber, String trainName, LocalDate travelDate,
                               String sourceStation, String destinationStation,
                               String chartStatus, String dataSource, int totalCapacity,
                               int totalBoarded, int totalDeboarded,
                               List<StationBoardingSummary> stationSummaries,
                               List<CoachComposition> coaches) {
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.travelDate = travelDate;
        this.sourceStation = sourceStation;
        this.destinationStation = destinationStation;
        this.chartStatus = chartStatus;
        this.dataSource = dataSource;
        this.totalCapacity = totalCapacity;
        this.totalBoarded = totalBoarded;
        this.totalDeboarded = totalDeboarded;
        this.stationSummaries = stationSummaries != null ? stationSummaries : new ArrayList<>();
        this.coaches = coaches != null ? coaches : new ArrayList<>();
    }

    public String getTrainNumber() { return trainNumber; }
    public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }

    public String getTrainName() { return trainName; }
    public void setTrainName(String trainName) { this.trainName = trainName; }

    public LocalDate getTravelDate() { return travelDate; }
    public void setTravelDate(LocalDate travelDate) { this.travelDate = travelDate; }

    public String getSourceStation() { return sourceStation; }
    public void setSourceStation(String sourceStation) { this.sourceStation = sourceStation; }

    public String getDestinationStation() { return destinationStation; }
    public void setDestinationStation(String destinationStation) { this.destinationStation = destinationStation; }

    public String getChartStatus() { return chartStatus; }
    public void setChartStatus(String chartStatus) { this.chartStatus = chartStatus; }

    public String getDataSource() { return dataSource; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }

    public int getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(int totalCapacity) { this.totalCapacity = totalCapacity; }

    public int getTotalBoarded() { return totalBoarded; }
    public void setTotalBoarded(int totalBoarded) { this.totalBoarded = totalBoarded; }

    public int getTotalDeboarded() { return totalDeboarded; }
    public void setTotalDeboarded(int totalDeboarded) { this.totalDeboarded = totalDeboarded; }

    public List<StationBoardingSummary> getStationSummaries() { return stationSummaries; }
    public void setStationSummaries(List<StationBoardingSummary> stationSummaries) { this.stationSummaries = stationSummaries; }

    public List<CoachComposition> getCoaches() { return coaches; }
    public void setCoaches(List<CoachComposition> coaches) { this.coaches = coaches; }

    public StationBoardingSummary getPeakOccupancyStation() {
        if (stationSummaries.isEmpty()) return null;
        StationBoardingSummary peak = stationSummaries.get(0);
        for (StationBoardingSummary s : stationSummaries) {
            if (s.getOnboardOccupancy() > peak.getOnboardOccupancy()) {
                peak = s;
            }
        }
        return peak;
    }
}
