package com.railways.superapp.service.footfall;

import com.railways.superapp.model.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Ingestion and synthetic telemetry engine generating realistic Indian Railways
 * UTS and PRS transaction streams, 24-hour diurnal curves, and train manifests.
 */
public class FootfallIngestionService {

    private final FootfallStationRepository repository;
    private final Random random = new Random(42);

    // Baseline Diurnal (24-Hour) Traffic Distribution Weights (Sum = 1.0)
    private static final double[] DIURNAL_PROFILE = {
            0.012, 0.008, 0.006, 0.010, 0.025, 0.055, // 00:00 - 05:00 Early morning arrivals
            0.085, 0.095, 0.090, 0.070, 0.055, 0.045, // 06:00 - 11:00 Morning rush
            0.040, 0.038, 0.040, 0.045, 0.060, 0.080, // 12:00 - 17:00 Afternoon / Pre-evening
            0.085, 0.075, 0.050, 0.035, 0.020, 0.014  // 18:00 - 23:00 Evening departures
    };

    public FootfallIngestionService(FootfallStationRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    public FootfallSnapshot generateStationSnapshot(Station station, LocalDate date, double rushMultiplier) {
        int baseCapacity = station.getHoldingCapacity();

        // Baseline utilization roughly 60% with multiplier
        double baseRate = (0.50 + random.nextDouble() * 0.25) * rushMultiplier;
        int targetTotal = (int) (baseCapacity * baseRate);

        int utsDaily = (int) (targetTotal * 0.45);
        int utsSeason = (int) (targetTotal * 0.20);
        int prsBoarding = (int) (targetTotal * 0.15);
        int prsDeboarding = (int) (targetTotal * 0.12);
        int platformVisitors = (int) (targetTotal * 0.05);
        int interchange = (int) (targetTotal * 0.03);

        return new FootfallSnapshot(
                station.getCode(),
                date,
                utsDaily,
                utsSeason,
                prsBoarding,
                prsDeboarding,
                platformVisitors,
                interchange,
                baseCapacity
        );
    }

    public double[] getDiurnalCurve(int totalFootfall) {
        double[] hourly = new double[24];
        for (int h = 0; h < 24; h++) {
            hourly[h] = totalFootfall * DIURNAL_PROFILE[h];
        }
        return hourly;
    }

    public TicketRecord generateRandomTicket(String stationCode) {
        TicketType[] types = TicketType.values();
        TicketType type = types[ThreadLocalRandom.current().nextInt(types.length)];
        PassengerClass[] classes = PassengerClass.values();
        PassengerClass pClass = classes[ThreadLocalRandom.current().nextInt(classes.length)];

        int count = ThreadLocalRandom.current().nextInt(1, 5);
        double fare = 15.0 + ThreadLocalRandom.current().nextDouble() * 850.0;
        String ticketId = "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String pnr = String.valueOf(ThreadLocalRandom.current().nextLong(2000000000L, 9999999999L));

        return new TicketRecord(ticketId, pnr, type, stationCode, LocalDateTime.now(), count, pClass, fare);
    }

    public List<PassengerManifest> generateSampleManifests(String stationCode) {
        List<PassengerManifest> manifests = new ArrayList<>();
        String[] trains = {"12419 Gomti Express", "12952 Tejas Rajdhani", "12301 Howrah Rajdhani",
                "12009 Shatabdi Express", "22435 Vande Bharat", "12626 Kerala Express", "12138 Punjab Mail"};

        for (int i = 0; i < 6; i++) {
            String train = trains[i % trains.length];
            String[] parts = train.split(" ", 2);
            int arrHour = 6 + (i * 3) % 18;
            int depHour = (arrHour + 1) % 24;

            manifests.add(new PassengerManifest(
                    "MNF-" + (1000 + i),
                    parts[0],
                    parts[1],
                    LocalTime.of(arrHour, 15),
                    LocalTime.of(depHour, 30),
                    ThreadLocalRandom.current().nextInt(120, 850),
                    ThreadLocalRandom.current().nextInt(150, 950),
                    ThreadLocalRandom.current().nextInt(16, 24)
            ));
        }
        return manifests;
    }
}
