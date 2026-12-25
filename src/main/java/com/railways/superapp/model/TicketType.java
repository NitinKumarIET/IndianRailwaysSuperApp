package com.railways.superapp.model;

/**
 * Passenger ticketing streams recognized across the Indian Railways network.
 */
public enum TicketType {
    UTS_DAILY("UTS Daily Unreserved", "Unreserved Single-Journey Suburban/Non-suburban Ticket"),
    UTS_SEASON("UTS Season Pass", "Monthly/Quarterly Commuter Pass (MST/QST)"),
    PRS_RESERVED("PRS Reserved Berth", "Passenger Reservation System Charted Passenger"),
    UTS_PLATFORM_PASS("Platform Visitor", "Station Concourse Non-Travelling Platform Pass"),
    INTERCHANGE_TRANSIT("Interchange Transit", "Junction Platform Transfer Passenger");

    private final String displayName;
    private final String description;

    TicketType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
}
