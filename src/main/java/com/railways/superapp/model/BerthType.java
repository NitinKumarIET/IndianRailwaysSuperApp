package com.railways.superapp.model;

/**
 * Berth and seat position types in Indian Railways coaches.
 */
public enum BerthType {
    LOWER_BERTH("LB", "Lower Berth"),
    MIDDLE_BERTH("MB", "Middle Berth"),
    UPPER_BERTH("UB", "Upper Berth"),
    SIDE_LOWER("SL", "Side Lower"),
    SIDE_UPPER("SU", "Side Upper"),
    CABIN("CAB", "Cabin Berth"),
    COUPE("CP", "Coupe Berth"),
    WINDOW_SEAT("WS", "Window Seat"),
    AISLE_SEAT("AS", "Aisle Seat"),
    MIDDLE_SEAT("MS", "Middle Seat");

    private final String code;
    private final String description;

    BerthType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() { return code; }
    public String getDescription() { return description; }

    public static BerthType fromCode(String code) {
        if (code == null) return LOWER_BERTH;
        String clean = code.trim().toUpperCase();
        for (BerthType b : values()) {
            if (b.code.equalsIgnoreCase(clean)) return b;
        }
        if (clean.contains("WIN") || clean.startsWith("W")) return WINDOW_SEAT;
        if (clean.contains("AIS") || clean.startsWith("A")) return AISLE_SEAT;
        if (clean.contains("MID") || clean.startsWith("M")) return MIDDLE_SEAT;
        return LOWER_BERTH;
    }
}
