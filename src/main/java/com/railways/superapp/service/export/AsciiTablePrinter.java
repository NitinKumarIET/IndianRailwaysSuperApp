package com.railways.superapp.service.export;

import com.railways.superapp.model.StationBoardingSummary;
import com.railways.superapp.model.TrainBoardingReport;
import com.railways.superapp.model.TrainStop;

import java.util.List;

/**
 * Generates beautifully aligned ASCII tables for terminal output or clipboard export.
 */
public class AsciiTablePrinter {

    public static String printTimetable(String trainNumber, String trainName, List<TrainStop> stops) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Timetable: %s - %s%n", trainNumber, trainName));
        sb.append("=".repeat(85)).append("\n");
        sb.append(String.format("%-4s | %-6s | %-24s | %-7s | %-7s | %-8s | %-6s | %-4s%n",
                "#", "Code", "Station Name", "Arrival", "Depart", "Halt", "Dist", "PF"));
        sb.append("-".repeat(85)).append("\n");

        for (TrainStop s : stops) {
            sb.append(String.format("%-4d | %-6s | %-24s | %-7s | %-7s | %-8s | %-6d | %-4s%n",
                    s.getStopNumber(),
                    s.getStationCode(),
                    truncate(s.getStationName(), 24),
                    s.getArrivalTime(),
                    s.getDepartureTime(),
                    s.getHaltSummary(),
                    s.getDistanceKm(),
                    s.getPlatform()));
        }
        sb.append("=".repeat(85)).append("\n");
        return sb.toString();
    }

    public static String printBoardingReport(TrainBoardingReport report) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Boarding & Occupancy: %s - %s (%s)%n",
                report.getTrainNumber(), report.getTrainName(), report.getTravelDate()));
        sb.append("=".repeat(95)).append("\n");
        sb.append(String.format("%-4s | %-6s | %-22s | %-9s | %-11s | %-10s | %-11s | %-8s%n",
                "#", "Code", "Station Name", "Board (+)", "Deboard (-)", "Net Load", "Onboard Pax", "Occupancy"));
        sb.append("-".repeat(95)).append("\n");

        for (StationBoardingSummary s : report.getStationSummaries()) {
            sb.append(String.format("%-4d | %-6s | %-22s | %-9d | %-11d | %-+10d | %-11d | %-7.1f%%%n",
                    s.getHaltOrder(),
                    s.getStation().getCode(),
                    truncate(s.getStation().getName(), 22),
                    s.getBoardingCount(),
                    s.getDeboardingCount(),
                    s.getNetChange(),
                    s.getOnboardOccupancy(),
                    s.getOccupancyPercent()));
        }
        sb.append("=".repeat(95)).append("\n");
        return sb.toString();
    }

    private static String truncate(String text, int maxLen) {
        if (text == null) return "";
        if (text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 2) + "..";
    }
}
