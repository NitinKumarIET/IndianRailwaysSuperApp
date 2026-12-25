package com.railways.superapp.service.boarding;

import com.railways.superapp.model.CoachComposition;
import com.railways.superapp.model.TrainSchedule;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Smart automatic failover provider:
 * 1. IRCTC Online Charts Live
 * 2. ChartMitra Live
 * 3. Offline Realistic Simulation (Guaranteed to always succeed)
 */
public class CompositeChartProvider implements ChartDataProvider {

    private final List<ChartDataProvider> providers = new ArrayList<>();
    private ChartDataProvider lastSuccessfulProvider;

    public CompositeChartProvider() {
        providers.add(new IrctcOnlineChartsProvider());
        providers.add(new ChartMitraProvider());
        providers.add(new SimulatedChartProvider());
        lastSuccessfulProvider = providers.get(providers.size() - 1);
    }

    @Override
    public String getProviderName() {
        return "Auto Failover (" + (lastSuccessfulProvider != null ? lastSuccessfulProvider.getProviderName() : "Simulated") + ")";
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public TrainSchedule fetchSchedule(String trainNumber, LocalDate travelDate, String boardingStation) {
        for (ChartDataProvider p : providers) {
            try {
                TrainSchedule schedule = p.fetchSchedule(trainNumber, travelDate, boardingStation);
                if (schedule != null) {
                    lastSuccessfulProvider = p;
                    return schedule;
                }
            } catch (Exception ignored) {
                // Try next failover
            }
        }
        return new SimulatedChartProvider().fetchSchedule(trainNumber, travelDate, boardingStation);
    }

    @Override
    public List<CoachComposition> fetchCoachComposition(String trainNumber, LocalDate travelDate, String boardingStation) {
        for (ChartDataProvider p : providers) {
            try {
                List<CoachComposition> coaches = p.fetchCoachComposition(trainNumber, travelDate, boardingStation);
                if (coaches != null && !coaches.isEmpty()) {
                    lastSuccessfulProvider = p;
                    return coaches;
                }
            } catch (Exception ignored) {
                // Try next failover
            }
        }
        return new SimulatedChartProvider().fetchCoachComposition(trainNumber, travelDate, boardingStation);
    }

    @Override
    public String getChartStatus(String trainNumber, LocalDate travelDate, String boardingStation) {
        return lastSuccessfulProvider != null ? lastSuccessfulProvider.getChartStatus(trainNumber, travelDate, boardingStation) : "SIMULATED_CHART";
    }
}
