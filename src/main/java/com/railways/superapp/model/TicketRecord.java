package com.railways.superapp.model;

import java.time.LocalDateTime;

/**
 * Transaction record representing ticket issuances (UTS / PRS).
 */
public class TicketRecord {

    private String ticketId;
    private String pnrNumber;
    private TicketType ticketType;
    private String stationCode;
    private LocalDateTime timestamp;
    private int passengerCount;
    private PassengerClass passengerClass;
    private double fareAmount;

    public TicketRecord() {}

    public TicketRecord(String ticketId, String pnrNumber, TicketType ticketType,
                        String stationCode, LocalDateTime timestamp, int passengerCount,
                        PassengerClass passengerClass, double fareAmount) {
        this.ticketId = ticketId;
        this.pnrNumber = pnrNumber;
        this.ticketType = ticketType;
        this.stationCode = stationCode;
        this.timestamp = timestamp;
        this.passengerCount = passengerCount;
        this.passengerClass = passengerClass;
        this.fareAmount = fareAmount;
    }

    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }

    public String getPnrNumber() { return pnrNumber; }
    public void setPnrNumber(String pnrNumber) { this.pnrNumber = pnrNumber; }

    public TicketType getTicketType() { return ticketType; }
    public void setTicketType(TicketType ticketType) { this.ticketType = ticketType; }

    public String getStationCode() { return stationCode; }
    public void setStationCode(String stationCode) { this.stationCode = stationCode; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public int getPassengerCount() { return passengerCount; }
    public void setPassengerCount(int passengerCount) { this.passengerCount = passengerCount; }

    public PassengerClass getPassengerClass() { return passengerClass; }
    public void setPassengerClass(PassengerClass passengerClass) { this.passengerClass = passengerClass; }

    public double getFareAmount() { return fareAmount; }
    public void setFareAmount(double fareAmount) { this.fareAmount = fareAmount; }
}
