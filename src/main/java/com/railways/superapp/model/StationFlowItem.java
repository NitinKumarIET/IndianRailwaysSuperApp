package com.railways.superapp.model;

/**
 * Summary row representing seats emptying and seats re-occupying at a station.
 */
public class StationFlowItem {

    private final String stationCode;
    private final String stationName;
    private final int emptyingCount;
    private final int occupyingCount;

    public StationFlowItem(String stationCode, String stationName, int emptyingCount, int occupyingCount) {
        this.stationCode = stationCode;
        this.stationName = stationName;
        this.emptyingCount = emptyingCount;
        this.occupyingCount = occupyingCount;
    }

    public String getStationCode() { return stationCode; }
    public String getStationName() { return stationName; }
    public int getEmptyingCount() { return emptyingCount; }
    public int getOccupyingCount() { return occupyingCount; }
}
