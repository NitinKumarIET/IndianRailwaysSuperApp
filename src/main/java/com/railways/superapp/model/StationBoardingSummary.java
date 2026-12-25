package com.railways.superapp.model;

import java.util.Map;
import java.util.TreeMap;

/**
 * Summary metrics of passenger boarding, deboarding, net load changes, and onboard occupancy
 * at an individual commercial stoppage.
 */
public class StationBoardingSummary {

    private Station station;
    private int haltOrder;
    private String arrivalTime;
    private String departureTime;
    private int distanceKm;
    private int boardingCount;
    private int deboardingCount;
    private int onboardOccupancy;
    private int totalCapacity;
    private int vacantBerths;
    private Map<String, Integer> coachWiseBoarding = new TreeMap<>();
    private Map<String, Integer> classWiseBoarding = new TreeMap<>();
    private Map<String, Integer> coachWiseDeboarding = new TreeMap<>();

    public StationBoardingSummary() {}

    public StationBoardingSummary(Station station, int boardingCount, int deboardingCount,
                                  int onboardOccupancy, int totalCapacity, int vacantBerths,
                                  Map<String, Integer> coachWiseBoarding,
                                  Map<String, Integer> classWiseBoarding,
                                  Map<String, Integer> coachWiseDeboarding) {
        this.station = station;
        this.boardingCount = boardingCount;
        this.deboardingCount = deboardingCount;
        this.onboardOccupancy = onboardOccupancy;
        this.totalCapacity = totalCapacity;
        this.vacantBerths = vacantBerths;
        this.coachWiseBoarding = coachWiseBoarding != null ? coachWiseBoarding : new TreeMap<>();
        this.classWiseBoarding = classWiseBoarding != null ? classWiseBoarding : new TreeMap<>();
        this.coachWiseDeboarding = coachWiseDeboarding != null ? coachWiseDeboarding : new TreeMap<>();
    }

    public Station getStation() { return station; }
    public void setStation(Station station) { this.station = station; }

    public int getHaltOrder() { return haltOrder; }
    public void setHaltOrder(int haltOrder) { this.haltOrder = haltOrder; }

    public String getArrivalTime() { return arrivalTime != null ? arrivalTime : "--"; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }

    public String getDepartureTime() { return departureTime != null ? departureTime : "--"; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }

    public int getDistanceKm() { return distanceKm; }
    public void setDistanceKm(int distanceKm) { this.distanceKm = distanceKm; }

    public int getBoardingCount() { return boardingCount; }
    public void setBoardingCount(int boardingCount) { this.boardingCount = boardingCount; }

    public int getDeboardingCount() { return deboardingCount; }
    public void setDeboardingCount(int deboardingCount) { this.deboardingCount = deboardingCount; }

    public int getNetChange() { return boardingCount - deboardingCount; }

    public int getOnboardOccupancy() { return onboardOccupancy; }
    public void setOnboardOccupancy(int onboardOccupancy) { this.onboardOccupancy = onboardOccupancy; }

    public int getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(int totalCapacity) { this.totalCapacity = totalCapacity; }

    public int getVacantBerths() { return vacantBerths; }
    public void setVacantBerths(int vacantBerths) { this.vacantBerths = vacantBerths; }

    public double getOccupancyPercent() {
        if (totalCapacity == 0) return 0.0;
        return ((double) onboardOccupancy / totalCapacity) * 100.0;
    }

    public Map<String, Integer> getCoachWiseBoarding() { return coachWiseBoarding; }
    public void setCoachWiseBoarding(Map<String, Integer> coachWiseBoarding) { this.coachWiseBoarding = coachWiseBoarding; }

    public Map<String, Integer> getClassWiseBoarding() { return classWiseBoarding; }
    public void setClassWiseBoarding(Map<String, Integer> classWiseBoarding) { this.classWiseBoarding = classWiseBoarding; }

    public Map<String, Integer> getCoachWiseDeboarding() { return coachWiseDeboarding; }
    public void setCoachWiseDeboarding(Map<String, Integer> coachWiseDeboarding) { this.coachWiseDeboarding = coachWiseDeboarding; }
}
