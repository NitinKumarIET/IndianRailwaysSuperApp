package com.railways.superapp.model;

/**
 * Official Ministry of Railways Commercial Station Categories (NSG 1-6, SG 1-3, HG 1-3).
 */
public enum StationCategory {
    NSG_1("NSG-1", "Non-Suburban Group 1 (Earnings > ₹500 Cr or Pax > 20 Million)"),
    NSG_2("NSG-2", "Non-Suburban Group 2 (Earnings ₹100-500 Cr or Pax 10-20 Million)"),
    NSG_3("NSG-3", "Non-Suburban Group 3 (Earnings ₹20-100 Cr or Pax 5-10 Million)"),
    NSG_4("NSG-4", "Non-Suburban Group 4 (Earnings ₹10-20 Cr or Pax 2-5 Million)"),
    NSG_5("NSG-5", "Non-Suburban Group 5 (Earnings ₹1-10 Cr or Pax 1-2 Million)"),
    NSG_6("NSG-6", "Non-Suburban Group 6 (Earnings <= ₹1 Cr and Pax <= 1 Million)"),
    SG_1("SG-1", "Suburban Group 1 (Earnings > ₹25 Cr or Pax > 30 Million)"),
    SG_2("SG-2", "Suburban Group 2 (Earnings ₹10-25 Cr or Pax 10-30 Million)"),
    SG_3("SG-3", "Suburban Group 3 (Earnings <= ₹10 Cr and Pax <= 10 Million)"),
    HG_1("HG-1", "Halt Group 1 (Earnings > ₹50 Lakh)"),
    HG_2("HG-2", "Halt Group 2 (Earnings ₹5-50 Lakh)"),
    HG_3("HG-3", "Halt Group 3 (Earnings <= ₹5 Lakh)");

    private final String code;
    private final String description;

    StationCategory(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() { return code; }
    public String getDescription() { return description; }

    public static StationCategory fromCode(String code) {
        if (code == null) return NSG_5;
        String clean = code.trim().toUpperCase().replace("-", "").replace(" ", "");
        for (StationCategory cat : values()) {
            if (cat.name().replace("_", "").equalsIgnoreCase(clean)) {
                return cat;
            }
        }
        return NSG_5;
    }
}
