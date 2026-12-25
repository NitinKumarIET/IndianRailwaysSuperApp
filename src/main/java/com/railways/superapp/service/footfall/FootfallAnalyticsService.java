package com.railways.superapp.service.footfall;

import com.railways.superapp.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Analytics and alert generation engine for Indian Railways network passenger footfall monitoring.
 */
public class FootfallAnalyticsService {

    private final FootfallStationRepository stationRepository;
    private final FootfallIngestionService ingestionService;

    private final Map<String, FootfallSnapshot> currentSnapshots = new ConcurrentHashMap<>();
    private final List<CongestionAlert> activeAlerts = new CopyOnWriteArrayList<>();
    private final List<Runnable> updateListeners = new CopyOnWriteArrayList<>();

    private final AtomicLong alertIdSequence = new AtomicLong(1001);
    private LocalDate activeDate = LocalDate.now();
    private String activeScenario = "Standard Weekday";
    private double currentMultiplier = 1.0;

    public FootfallAnalyticsService(FootfallStationRepository stationRepository, FootfallIngestionService ingestionService) {
        this.stationRepository = Objects.requireNonNull(stationRepository);
        this.ingestionService = Objects.requireNonNull(ingestionService);
        initializeData();
    }

    public synchronized void initializeData() {
        applyScenario("Standard Weekday", 1.0);
    }

    public synchronized void applyScenario(String scenarioName, double multiplier) {
        this.activeScenario = scenarioName;
        this.currentMultiplier = multiplier;
        currentSnapshots.clear();
        activeAlerts.clear();

        for (Station station : stationRepository.getAllStations()) {
            double effectiveMultiplier = multiplier;

            // Regional festival surge modeling: Northern, East Central, North Eastern
            if ("Chhath Puja / Diwali Rush".equalsIgnoreCase(scenarioName)) {
                if (List.of("NR", "ECR", "NER", "NCR").contains(station.getZone())) {
                    effectiveMultiplier *= 1.35;
                }
            } else if ("Monsoon Delay Congestion".equalsIgnoreCase(scenarioName)) {
                if (List.of("CR", "WR", "ER", "SER").contains(station.getZone())) {
                    effectiveMultiplier *= 1.25;
                }
            }

            FootfallSnapshot snapshot = ingestionService.generateStationSnapshot(station, activeDate, effectiveMultiplier);
            currentSnapshots.put(station.getCode(), snapshot);

            if (activeAlerts.size() < 30) {
                evaluateAlertsForStation(station, snapshot);
            }
        }

        notifyListeners();
    }

    private void evaluateAlertsForStation(Station station, FootfallSnapshot snapshot) {
        double utilPercent = snapshot.getCapacityUtilizationPercent();
        CongestionLevel level = snapshot.getCongestionLevel();

        if (level == CongestionLevel.CRITICAL) {
            String alertId = "ALT-" + alertIdSequence.getAndIncrement();
            String title = "CRUSH LOAD WARNING: " + station.getName();
            String desc = String.format("Footfall reached %,d pax (%.1f%% of station holding capacity). Concourse density critical.",
                    snapshot.getTotalFootfall(), utilPercent);
            String action = "1. Immediate RPF crowd control at FOBs and concourse.\n" +
                            "2. Suspend sale of Platform Tickets with immediate effect.\n" +
                            "3. Announce queue protocol; coordinate with DRM for special clearing rakes.";
            activeAlerts.add(new CongestionAlert(alertId, station.getCode(), station.getName(), station.getZone(),
                    LocalDateTime.now(), level, title, desc, utilPercent, action));
        } else if (level == CongestionLevel.HIGH) {
            String alertId = "ALT-" + alertIdSequence.getAndIncrement();
            String title = "HIGH CONGESTION: " + station.getName();
            String desc = String.format("Holding capacity stress at %.1f%% (%,d pax). Platform bunching detected.",
                    utilPercent, snapshot.getTotalFootfall());
            String action = "1. Deploy RPF personnel at main departure platforms.\n" +
                            "2. Regulate entrance gates with unidirectional flow barricades.\n" +
                            "3. Keep standby passenger holding zones operational.";
            activeAlerts.add(new CongestionAlert(alertId, station.getCode(), station.getName(), station.getZone(),
                    LocalDateTime.now(), level, title, desc, utilPercent, action));
        }
    }

    public synchronized void injectCrowdSurge(String stationCode, double surgeFactor) {
        Station station = stationRepository.getStation(stationCode);
        if (station == null) return;

        FootfallSnapshot current = currentSnapshots.get(stationCode);
        if (current == null) return;

        int newTotal = (int) (current.getTotalFootfall() * (1.0 + surgeFactor));
        int utsDaily = (int) (newTotal * 0.45);
        int utsSeason = (int) (newTotal * 0.20);
        int prsBoarding = (int) (newTotal * 0.15);
        int prsDeboarding = (int) (newTotal * 0.12);
        int platformPasses = (int) (newTotal * 0.05);
        int interchange = (int) (newTotal * 0.03);

        FootfallSnapshot surged = new FootfallSnapshot(
                stationCode, activeDate, utsDaily, utsSeason,
                prsBoarding, prsDeboarding, platformPasses, interchange, station.getHoldingCapacity()
        );
        currentSnapshots.put(stationCode, surged);
        evaluateAlertsForStation(station, surged);
        notifyListeners();
    }

    public FootfallSnapshot getSnapshot(String stationCode) {
        return currentSnapshots.get(stationCode);
    }

    public Map<String, FootfallSnapshot> getAllSnapshots() {
        return Collections.unmodifiableMap(currentSnapshots);
    }

    public List<CongestionAlert> getActiveAlerts() {
        return Collections.unmodifiableList(activeAlerts);
    }

    public String getActiveScenario() {
        return activeScenario;
    }

    public double getCurrentMultiplier() {
        return currentMultiplier;
    }

    public int getNetworkTotalFootfall() {
        return currentSnapshots.values().stream().mapToInt(FootfallSnapshot::getTotalFootfall).sum();
    }

    public int getNetworkUtsDaily() {
        return currentSnapshots.values().stream().mapToInt(FootfallSnapshot::getUtsDailyBoarding).sum();
    }

    public int getNetworkPrsTotal() {
        return currentSnapshots.values().stream().mapToInt(s -> s.getPrsBoarding() + s.getPrsDeboarding()).sum();
    }

    public int getNetworkPlatformVisitors() {
        return currentSnapshots.values().stream().mapToInt(FootfallSnapshot::getPlatformVisitors).sum();
    }

    public Station getBusiestStation() {
        return currentSnapshots.entrySet().stream()
                .max(Comparator.comparingInt(e -> e.getValue().getTotalFootfall()))
                .map(e -> stationRepository.getStation(e.getKey()))
                .orElse(null);
    }

    public List<Station> getTopStressStations(int limit) {
        return currentSnapshots.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue().getCapacityStressRatio(), a.getValue().getCapacityStressRatio()))
                .limit(limit)
                .map(e -> stationRepository.getStation(e.getKey()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public Map<String, Integer> getZoneWiseFootfall() {
        Map<String, Integer> zoneTotals = new TreeMap<>();
        for (Map.Entry<String, FootfallSnapshot> entry : currentSnapshots.entrySet()) {
            Station st = stationRepository.getStation(entry.getKey());
            if (st != null) {
                zoneTotals.merge(st.getZone(), entry.getValue().getTotalFootfall(), Integer::sum);
            }
        }
        return zoneTotals;
    }

    public String generateCrisDailyBriefing() {
        StringBuilder sb = new StringBuilder();
        sb.append("================================================================================\n");
        sb.append("      INDIAN RAILWAYS - CENTRE FOR RAILWAY INFORMATION SYSTEMS (CRIS)          \n");
        sb.append("             EXECUTIVE PASSENGER FOOTFALL & CONGESTION TELEMETRY               \n");
        sb.append("================================================================================\n");
        sb.append(String.format("Generated At: %s | Active Scenario: %s (Multiplier: %.2fx)\n\n",
                LocalDateTime.now(), activeScenario, currentMultiplier));

        sb.append(String.format("TOTAL NETWORK FOOTFALL   : %,d passengers\n", getNetworkTotalFootfall()));
        sb.append(String.format("UTS UNRESERVED COMMUTERS : %,d passengers\n", getNetworkUtsDaily()));
        sb.append(String.format("PRS RESERVED PASSENGERS  : %,d passengers\n", getNetworkPrsTotal()));
        sb.append(String.format("PLATFORM TICKET HOLDERS  : %,d visitors\n", getNetworkPlatformVisitors()));

        Station busiest = getBusiestStation();
        if (busiest != null) {
            FootfallSnapshot bSnap = getSnapshot(busiest.getCode());
            sb.append(String.format("BUSIEST NETWORK HUB      : %s (%s) - %,d pax (%.1f%% stress)\n\n",
                    busiest.getName(), busiest.getCode(), bSnap.getTotalFootfall(), bSnap.getCapacityUtilizationPercent()));
        }

        sb.append("TOP 5 STATIONS UNDER CAPACITY STRESS:\n");
        sb.append("--------------------------------------------------------------------------------\n");
        List<Station> top = getTopStressStations(5);
        for (int i = 0; i < top.size(); i++) {
            Station st = top.get(i);
            FootfallSnapshot snap = getSnapshot(st.getCode());
            sb.append(String.format("%d. %-30s [%-4s] Footfall: %,8d | Capacity: %,8d | Stress: %5.1f%% [%s]\n",
                    i + 1, st.getName(), st.getCode(), snap.getTotalFootfall(), snap.getHoldingCapacity(),
                    snap.getCapacityUtilizationPercent(), snap.getCongestionLevel().getLabel()));
        }
        sb.append("================================================================================\n");
        return sb.toString();
    }

    public void addUpdateListener(Runnable listener) {
        updateListeners.add(listener);
    }

    private void notifyListeners() {
        for (Runnable r : updateListeners) {
            try {
                r.run();
            } catch (Exception ignored) {}
        }
    }
}
