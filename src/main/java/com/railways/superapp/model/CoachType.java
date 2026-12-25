package com.railways.superapp.model;

/**
 * Train accommodation class types in Indian Railways.
 */
public enum CoachType {
    FIRST_AC("1A", "AC First Class", 24),
    SECOND_AC("2A", "AC 2-Tier", 48),
    THIRD_AC("3A", "AC 3-Tier", 64),
    THIRD_AC_ECONOMY("3E", "AC 3-Tier Economy", 72),
    AC_CHAIR_CAR("CC", "AC Chair Car", 78),
    EXEC_CHAIR_CAR("EC", "Executive Chair Car", 56),
    SLEEPER("SL", "Sleeper Class", 72),
    SECOND_SEATING("2S", "Second Seating", 108),
    GENERAL_UNRESERVED("GEN", "General Unreserved", 100);

    private final String code;
    private final String description;
    private final int defaultCapacity;

    CoachType(String code, String description, int defaultCapacity) {
        this.code = code;
        this.description = description;
        this.defaultCapacity = defaultCapacity;
    }

    public String getCode() { return code; }
    public String getDescription() { return description; }
    public int getDefaultCapacity() { return defaultCapacity; }

    public static CoachType fromCode(String code) {
        if (code == null) return SLEEPER;
        String clean = code.trim().toUpperCase();
        for (CoachType type : values()) {
            if (type.code.equalsIgnoreCase(clean)) {
                return type;
            }
        }
        if (clean.startsWith("H")) return FIRST_AC;
        if (clean.startsWith("A")) return SECOND_AC;
        if (clean.startsWith("B")) return THIRD_AC;
        if (clean.startsWith("M")) return THIRD_AC_ECONOMY;
        if (clean.startsWith("C")) return AC_CHAIR_CAR;
        if (clean.startsWith("E")) return EXEC_CHAIR_CAR;
        if (clean.startsWith("S")) return SLEEPER;
        if (clean.startsWith("D")) return SECOND_SEATING;
        return SLEEPER;
    }
}
