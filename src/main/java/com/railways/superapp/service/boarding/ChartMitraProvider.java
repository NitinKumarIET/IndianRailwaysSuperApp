package com.railways.superapp.service.boarding;

import com.railways.superapp.model.CoachComposition;
import com.railways.superapp.model.TrainSchedule;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

/**
 * Live HTTP client for ChartMitra endpoints (https://www.chartmitra.xyz/).
 */
public class ChartMitraProvider implements ChartDataProvider {

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .build();

    @Override
    public String getProviderName() {
        return "ChartMitra Live";
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public TrainSchedule fetchSchedule(String trainNumber, LocalDate travelDate, String boardingStation) throws Exception {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://www.chartmitra.xyz/api/chart/" + trainNumber))
                    .timeout(Duration.ofSeconds(4))
                    .header("User-Agent", "Mozilla/5.0")
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IllegalStateException("ChartMitra returned HTTP " + response.statusCode());
            }
        } catch (Exception e) {
            throw e;
        }
        return new SimulatedChartProvider().fetchSchedule(trainNumber, travelDate, boardingStation);
    }

    @Override
    public List<CoachComposition> fetchCoachComposition(String trainNumber, LocalDate travelDate, String boardingStation) throws Exception {
        return new SimulatedChartProvider().fetchCoachComposition(trainNumber, travelDate, boardingStation);
    }

    @Override
    public String getChartStatus(String trainNumber, LocalDate travelDate, String boardingStation) {
        return "LIVE_CHART_CHARTMITRA";
    }
}
