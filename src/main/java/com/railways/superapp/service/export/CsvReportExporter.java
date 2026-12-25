package com.railways.superapp.service.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.railways.superapp.model.StationBoardingSummary;
import com.railways.superapp.model.TrainBoardingReport;
import com.railways.superapp.model.TrainStop;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Exporter utilities for saving reports, timetables, and summaries to CSV and JSON formats.
 */
public class CsvReportExporter {

    public static void exportTimetable(File file, String trainNumber, String trainName, List<TrainStop> stops) throws IOException {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.println("Stop #,Station Code,Station Name,Arrival,Departure,Halt (min),Distance (km),Day,Platform");
            for (TrainStop s : stops) {
                writer.printf("%d,%s,\"%s\",%s,%s,%d,%d,%d,%s%n",
                        s.getStopNumber(),
                        s.getStationCode(),
                        s.getStationName().replace("\"", "\"\""),
                        s.getArrivalTime(),
                        s.getDepartureTime(),
                        s.getHaltMinutes(),
                        s.getDistanceKm(),
                        s.getDayNumber(),
                        s.getPlatform());
            }
        }
    }

    public static void exportBoardingReport(File file, TrainBoardingReport report) throws IOException {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.println("Stop #,Station Code,Station Name,Arrival,Departure,Boarding (+),Deboarding (-),Net Load,Onboard Occupancy,Total Capacity,Occupancy (%),Vacant Berths");
            for (StationBoardingSummary s : report.getStationSummaries()) {
                writer.printf("%d,%s,\"%s\",%s,%s,%d,%d,%d,%d,%d,%.1f,%d%n",
                        s.getHaltOrder(),
                        s.getStation().getCode(),
                        s.getStation().getName().replace("\"", "\"\""),
                        s.getArrivalTime(),
                        s.getDepartureTime(),
                        s.getBoardingCount(),
                        s.getDeboardingCount(),
                        s.getNetChange(),
                        s.getOnboardOccupancy(),
                        s.getTotalCapacity(),
                        s.getOccupancyPercent(),
                        s.getVacantBerths());
            }
        }
    }
}
