package com.railways.superapp.model;

/**
 * Congestion severity levels for station holding capacity stress.
 */
public enum CongestionLevel {
    NORMAL("Normal", "#16a34a", "Under 50% station holding capacity. Standard operations."),
    MODERATE("Moderate", "#eab308", "50% - 75% holding capacity. Increased concourse footfall."),
    HIGH("High Congestion", "#f97316", "75% - 90% capacity. Concourse queueing, close monitoring."),
    CRITICAL("Crush Load", "#dc2626", "Above 90% capacity. RPF crowd control, platform pass freeze.");

    private final String label;
    private final String colorHex;
    private final String description;

    CongestionLevel(String label, String colorHex, String description) {
        this.label = label;
        this.colorHex = colorHex;
        this.description = description;
    }

    public String getLabel() { return label; }
    public String getColorHex() { return colorHex; }
    public String getDescription() { return description; }

    public static CongestionLevel fromRatio(double ratio) {
        if (ratio < 0.50) return NORMAL;
        if (ratio < 0.75) return MODERATE;
        if (ratio < 0.90) return HIGH;
        return CRITICAL;
    }
}
