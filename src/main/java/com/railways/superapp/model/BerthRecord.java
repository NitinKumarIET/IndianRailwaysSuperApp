package com.railways.superapp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Individual vacant berth record extracted from IRCTC vbd reservation charts.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BerthRecord {

    private String coachName;
    private String cabinCoupe;
    private Integer cabinCoupeNo;
    private String berthCode;
    private int berthNumber;
    private String from;
    private String to;
    private int splitNo = 1;

    public BerthRecord() {}

    public BerthRecord(String coachName, int berthNumber, String berthCode, String from, String to) {
        this.coachName = coachName;
        this.berthNumber = berthNumber;
        this.berthCode = berthCode;
        this.from = from != null ? from.toUpperCase() : "";
        this.to = to != null ? to.toUpperCase() : "";
    }

    public String getCoachName() { return coachName != null ? coachName : ""; }
    public void setCoachName(String coachName) { this.coachName = coachName; }

    public String getCabinCoupe() { return cabinCoupe; }
    public void setCabinCoupe(String cabinCoupe) { this.cabinCoupe = cabinCoupe; }

    public Integer getCabinCoupeNo() { return cabinCoupeNo; }
    public void setCabinCoupeNo(Integer cabinCoupeNo) { this.cabinCoupeNo = cabinCoupeNo; }

    public String getBerthCode() { return berthCode != null ? berthCode : " "; }
    public void setBerthCode(String berthCode) { this.berthCode = berthCode; }

    public int getBerthNumber() { return berthNumber; }
    public void setBerthNumber(int berthNumber) { this.berthNumber = berthNumber; }

    public String getFrom() { return from != null ? from.toUpperCase() : ""; }
    public void setFrom(String from) { this.from = from != null ? from.toUpperCase() : ""; }

    public String getTo() { return to != null ? to.toUpperCase() : ""; }
    public void setTo(String to) { this.to = to != null ? to.toUpperCase() : ""; }

    public int getSplitNo() { return splitNo; }
    public void setSplitNo(int splitNo) { this.splitNo = splitNo; }

    public String getSeatIdentifier() {
        return getCoachName() + "-" + getBerthNumber();
    }

    public String getSeatPosition() {
        // Indian Railways Chair Car 78-seat 3x2 layout standard
        int mod = berthNumber % 5;
        return switch (mod) {
            case 1 -> "Window (Left)";
            case 2 -> "Middle (Left)";
            case 3 -> "Aisle (Left)";
            case 4 -> "Aisle (Right)";
            case 0 -> "Window (Right)";
            default -> "Seat " + berthNumber;
        };
    }

    public String getSeatPositionShort() {
        int mod = berthNumber % 5;
        return switch (mod) {
            case 1, 0 -> "Window";
            case 2 -> "Middle";
            case 3, 4 -> "Aisle";
            default -> "Seat";
        };
    }
}
