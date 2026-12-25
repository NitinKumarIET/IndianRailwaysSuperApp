package com.railways.superapp.model;

/**
 * Represents an individual berth booking or allocation in a coach.
 */
public class BerthAllocation {

    private String coachId;
    private CoachType coachType;
    private int berthNumber;
    private BerthType berthType;
    private boolean booked;
    private String bookingStatus; // CNF, RAC, VACANT
    private String boardingStation;
    private String destinationStation;

    public BerthAllocation() {}

    public BerthAllocation(String coachId, CoachType coachType, int berthNumber,
                           BerthType berthType, boolean booked, String bookingStatus,
                           String boardingStation, String destinationStation) {
        this.coachId = coachId;
        this.coachType = coachType;
        this.berthNumber = berthNumber;
        this.berthType = berthType;
        this.booked = booked;
        this.bookingStatus = bookingStatus;
        this.boardingStation = boardingStation != null ? boardingStation.toUpperCase() : "";
        this.destinationStation = destinationStation != null ? destinationStation.toUpperCase() : "";
    }

    public String getCoachId() { return coachId; }
    public void setCoachId(String coachId) { this.coachId = coachId; }

    public CoachType getCoachType() { return coachType; }
    public void setCoachType(CoachType coachType) { this.coachType = coachType; }

    public int getBerthNumber() { return berthNumber; }
    public void setBerthNumber(int berthNumber) { this.berthNumber = berthNumber; }

    public BerthType getBerthType() { return berthType; }
    public void setBerthType(BerthType berthType) { this.berthType = berthType; }

    public boolean isBooked() { return booked; }
    public void setBooked(boolean booked) { this.booked = booked; }

    public String getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }

    public String getBoardingStation() { return boardingStation; }
    public void setBoardingStation(String boardingStation) { this.boardingStation = boardingStation != null ? boardingStation.toUpperCase() : ""; }

    public String getDestinationStation() { return destinationStation; }
    public void setDestinationStation(String destinationStation) { this.destinationStation = destinationStation != null ? destinationStation.toUpperCase() : ""; }
}
