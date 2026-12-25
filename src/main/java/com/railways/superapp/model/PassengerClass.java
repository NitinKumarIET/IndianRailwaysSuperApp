package com.railways.superapp.model;

/**
 * Passenger booking travel classes for Indian Railways footfall streams.
 */
public enum PassengerClass {
    UNRESERVED_SECOND("2S/GEN", "Second Class General"),
    SLEEPER("SL", "Sleeper Class"),
    AC_3_TIER("3A", "AC 3-Tier"),
    AC_3_ECONOMY("3E", "AC 3-Tier Economy"),
    AC_2_TIER("2A", "AC 2-Tier"),
    AC_1_TIER("1A", "AC First Class"),
    AC_CHAIR_CAR("CC", "AC Chair Car"),
    EXEC_CHAIR_CAR("EC", "Executive Chair Car");

    private final String code;
    private final String label;

    PassengerClass(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() { return code; }
    public String getLabel() { return label; }
}
