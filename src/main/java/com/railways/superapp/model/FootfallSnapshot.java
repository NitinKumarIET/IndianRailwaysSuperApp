package com.railways.superapp.model;

import java.time.LocalDate;

/**
 * Aggregated passenger footfall metrics and holding capacity stress snapshot for a station.
 */
public class FootfallSnapshot {

    private String stationCode;
    private LocalDate date;
    private int utsDailyBoarding;
    private int utsSeasonBoarding;
    private int prsBoarding;
    private int prsDeboarding;
    private int platformVisitors;
    private int interchangeTransit;
    private int holdingCapacity;

    public FootfallSnapshot() {}

    public FootfallSnapshot(String stationCode, LocalDate date, int utsDailyBoarding,
                            int utsSeasonBoarding, int prsBoarding, int prsDeboarding,
                            int platformVisitors, int interchangeTransit, int holdingCapacity) {
        this.stationCode = stationCode;
        this.date = date;
        this.utsDailyBoarding = utsDailyBoarding;
        this.utsSeasonBoarding = utsSeasonBoarding;
        this.prsBoarding = prsBoarding;
        this.prsDeboarding = prsDeboarding;
        this.platformVisitors = platformVisitors;
        this.interchangeTransit = interchangeTransit;
        this.holdingCapacity = holdingCapacity;
    }

    public String getStationCode() { return stationCode; }
    public void setStationCode(String stationCode) { this.stationCode = stationCode; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public int getUtsDailyBoarding() { return utsDailyBoarding; }
    public void setUtsDailyBoarding(int utsDailyBoarding) { this.utsDailyBoarding = utsDailyBoarding; }

    public int getUtsSeasonBoarding() { return utsSeasonBoarding; }
    public void setUtsSeasonBoarding(int utsSeasonBoarding) { this.utsSeasonBoarding = utsSeasonBoarding; }

    public int getPrsBoarding() { return prsBoarding; }
    public void setPrsBoarding(int prsBoarding) { this.prsBoarding = prsBoarding; }

    public int getPrsDeboarding() { return prsDeboarding; }
    public void setPrsDeboarding(int prsDeboarding) { this.prsDeboarding = prsDeboarding; }

    public int getPlatformVisitors() { return platformVisitors; }
    public void setPlatformVisitors(int platformVisitors) { this.platformVisitors = platformVisitors; }

    public int getInterchangeTransit() { return interchangeTransit; }
    public void setInterchangeTransit(int interchangeTransit) { this.interchangeTransit = interchangeTransit; }

    public int getHoldingCapacity() { return holdingCapacity; }
    public void setHoldingCapacity(int holdingCapacity) { this.holdingCapacity = holdingCapacity; }

    public int getTotalFootfall() {
        return utsDailyBoarding + utsSeasonBoarding + prsBoarding + prsDeboarding + platformVisitors + interchangeTransit;
    }

    public double getCapacityStressRatio() {
        if (holdingCapacity <= 0) return 0.0;
        return (double) getTotalFootfall() / holdingCapacity;
    }

    public double getCapacityUtilizationPercent() {
        return getCapacityStressRatio() * 100.0;
    }

    public CongestionLevel getCongestionLevel() {
        return CongestionLevel.fromRatio(getCapacityStressRatio());
    }
}
