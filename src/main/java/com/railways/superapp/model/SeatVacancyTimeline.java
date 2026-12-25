package com.railways.superapp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Tracks sequential vacancy and occupancy status of a specific seat across all stations of a route.
 */
public class SeatVacancyTimeline {

    private final String coach;
    private final int seatNumber;
    private final List<BerthRecord> records = new ArrayList<>();
    private final List<Station> routeStations = new ArrayList<>();

    public SeatVacancyTimeline(String coach, int seatNumber, List<Station> routeStations) {
        this.coach = coach;
        this.seatNumber = seatNumber;
        if (routeStations != null) {
            this.routeStations.addAll(routeStations);
        }
    }

    public String getCoach() { return coach; }
    public int getSeatNumber() { return seatNumber; }
    public String getSeatKey() { return coach + "-" + seatNumber; }
    public List<BerthRecord> getRecords() { return records; }

    public void addRecord(BerthRecord record) {
        this.records.add(record);
    }

    public boolean isVacantDepartingFrom(String stationCode) {
        if (stationCode == null) return false;
        int stationIdx = findStationIndex(stationCode);
        if (stationIdx < 0 || stationIdx >= routeStations.size() - 1) return false;

        for (BerthRecord r : records) {
            int fromIdx = findStationIndex(r.getFrom());
            int toIdx = findStationIndex(r.getTo());
            if (fromIdx != -1 && toIdx != -1 && stationIdx >= fromIdx && stationIdx < toIdx) {
                return true;
            }
        }
        return false;
    }

    public boolean isVacantForSegment(String fromCode, String toCode) {
        int reqFrom = findStationIndex(fromCode);
        int reqTo = findStationIndex(toCode);
        if (reqFrom == -1 || reqTo == -1 || reqFrom >= reqTo) return false;

        for (int i = reqFrom; i < reqTo; i++) {
            if (!isVacantDepartingFrom(routeStations.get(i).getCode())) {
                return false;
            }
        }
        return true;
    }

    private int findStationIndex(String code) {
        if (code == null) return -1;
        for (int i = 0; i < routeStations.size(); i++) {
            if (routeStations.get(i).getCode().equalsIgnoreCase(code)) {
                return i;
            }
        }
        return -1;
    }

    public String getSeatPosition() {
        int mod = seatNumber % 5;
        return switch (mod) {
            case 1 -> "Window (Left)";
            case 2 -> "Middle (Left)";
            case 3 -> "Aisle (Left)";
            case 4 -> "Aisle (Right)";
            case 0 -> "Window (Right)";
            default -> "Seat " + seatNumber;
        };
    }

    public String getEmptyingSummary() {
        if (records.isEmpty()) {
            return "Seat " + getSeatKey() + ": Occupied throughout route.";
        }
        StringBuilder sb = new StringBuilder("Seat ").append(getSeatKey()).append(": ");
        for (int i = 0; i < records.size(); i++) {
            BerthRecord r = records.get(i);
            if (i > 0) sb.append(" | ");
            sb.append("Empties at ").append(r.getFrom())
              .append(" and remains vacant until ").append(r.getTo());
        }
        return sb.toString();
    }
}
