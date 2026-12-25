package com.railways.superapp.model;

import com.railways.superapp.util.TimeUtils;

/**
 * Encapsulates a station-to-station train query result with travel metrics.
 */
public class TrainSearchResult {

    private final Train train;
    private final TrainStop fromStop;
    private final TrainStop toStop;
    private final String departureTime;
    private final String arrivalTime;
    private final String duration;
    private final int distanceKm;
    private final int dayDifference;

    public TrainSearchResult(Train train, TrainStop fromStop, TrainStop toStop) {
        this.train = train;
        this.fromStop = fromStop;
        this.toStop = toStop;

        this.departureTime = fromStop.getDepartureTime().equals("--") ? fromStop.getArrivalTime() : fromStop.getDepartureTime();
        this.arrivalTime = toStop.getArrivalTime().equals("--") ? toStop.getDepartureTime() : toStop.getArrivalTime();

        this.dayDifference = Math.max(0, toStop.getDayNumber() - fromStop.getDayNumber());
        this.duration = TimeUtils.calculateDuration(departureTime, arrivalTime, dayDifference);
        this.distanceKm = Math.max(0, toStop.getDistanceKm() - fromStop.getDistanceKm());
    }

    public Train getTrain() { return train; }
    public TrainStop getFromStop() { return fromStop; }
    public TrainStop getToStop() { return toStop; }
    public String getDepartureTime() { return departureTime; }
    public String getArrivalTime() { return arrivalTime; }
    public String getDuration() { return duration; }
    public int getDistanceKm() { return distanceKm; }
    public int getDayDifference() { return dayDifference; }

    public String getDayDifferenceBadge() {
        if (dayDifference == 1) return "+1D";
        if (dayDifference == 2) return "+2D";
        if (dayDifference > 2) return "+" + dayDifference + "D";
        return "";
    }
}
