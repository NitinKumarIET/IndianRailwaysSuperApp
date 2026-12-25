package com.railways.superapp.service.boarding;

import com.railways.superapp.model.CoachComposition;
import com.railways.superapp.model.TrainSchedule;

import java.time.LocalDate;
import java.util.List;

/**
 * Common contract for reservation chart data providers.
 */
public interface ChartDataProvider {

    String getProviderName();

    boolean isAvailable();

    TrainSchedule fetchSchedule(String trainNumber, LocalDate travelDate, String boardingStation) throws Exception;

    List<CoachComposition> fetchCoachComposition(String trainNumber, LocalDate travelDate, String boardingStation) throws Exception;

    String getChartStatus(String trainNumber, LocalDate travelDate, String boardingStation);
}
