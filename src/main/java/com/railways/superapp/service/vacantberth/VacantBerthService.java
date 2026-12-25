package com.railways.superapp.service.vacantberth;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.railways.superapp.model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service managing vacant berth analysis, smart 2-leg seat-hopping combinations,
 * seat emptying timelines, and deboarding station boards.
 */
public class VacantBerthService {

    private static VacantBerthService instance;

    private final ObjectMapper objectMapper;
    private VacantBerthData currentData;
    private TrainRoute route;
    private final Map<String, SeatVacancyTimeline> seatTimelines = new HashMap<>();
    private final List<String> availableCoaches = new ArrayList<>();

    private VacantBerthService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        this.route = new TrainRoute();
        loadDefaultSample();
    }

    public static synchronized VacantBerthService getInstance() {
        if (instance == null) {
            instance = new VacantBerthService();
        }
        return instance;
    }

    public void loadDefaultSample() {
        try (InputStream is = getClass().getResourceAsStream("/data/sample_gomti_vacant_berths.json")) {
            if (is != null) {
                loadFromInputStream(is);
            }
        } catch (Exception e) {
            System.err.println("Could not load default Gomti Express sample: " + e.getMessage());
        }
    }

    public void loadFromFile(File file) throws IOException {
        try (InputStream is = new FileInputStream(file)) {
            loadFromInputStream(is);
        }
    }

    public void loadFromInputStream(InputStream inputStream) throws IOException {
        String json = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        loadFromJsonString(json);
    }

    public void loadFromJsonString(String json) throws IOException {
        this.currentData = objectMapper.readValue(json, VacantBerthData.class);
        processLoadedData();
    }

    private void processLoadedData() {
        if (currentData == null || currentData.getVbd() == null) {
            return;
        }

        for (BerthRecord record : currentData.getVbd()) {
            record.setCoachName(record.getCoachName().trim().toUpperCase());
            record.setFrom(record.getFrom().trim().toUpperCase());
            record.setTo(record.getTo().trim().toUpperCase());
        }

        this.route = TrainRoute.inferRouteFromRecords(currentData.getVbd());

        Set<String> coachSet = new TreeSet<>();
        for (BerthRecord r : currentData.getVbd()) {
            if (!r.getCoachName().isEmpty()) {
                coachSet.add(r.getCoachName());
            }
        }
        availableCoaches.clear();
        availableCoaches.addAll(coachSet);

        seatTimelines.clear();
        for (BerthRecord r : currentData.getVbd()) {
            String key = r.getSeatIdentifier();
            seatTimelines.computeIfAbsent(key, k -> new SeatVacancyTimeline(r.getCoachName(), r.getBerthNumber(), route.getStations()))
                    .addRecord(r);
        }
    }

    public VacantBerthData getCurrentData() {
        return currentData;
    }

    public TrainRoute getRoute() {
        return route;
    }

    public List<String> getAvailableCoaches() {
        return Collections.unmodifiableList(availableCoaches);
    }

    public List<BerthRecord> findDirectVacantBerths(String fromStation, String toStation,
                                                    String coachFilter, String positionFilter) {
        if (currentData == null || currentData.getVbd() == null) {
            return Collections.emptyList();
        }

        return currentData.getVbd().stream()
                .filter(r -> route.coversJourney(r.getFrom(), r.getTo(), fromStation, toStation))
                .filter(r -> {
                    if (coachFilter == null || coachFilter.equalsIgnoreCase("ALL")) return true;
                    return r.getCoachName().equalsIgnoreCase(coachFilter.trim());
                })
                .filter(r -> {
                    if (positionFilter == null || positionFilter.equalsIgnoreCase("ALL")) return true;
                    return r.getSeatPositionShort().equalsIgnoreCase(positionFilter.trim())
                            || r.getSeatPosition().toLowerCase().contains(positionFilter.trim().toLowerCase());
                })
                .sorted(Comparator.comparing(BerthRecord::getCoachName)
                        .thenComparingInt(BerthRecord::getBerthNumber))
                .collect(Collectors.toList());
    }

    public List<ConnectingOption> findConnectingBerths(String queryFrom, String queryTo) {
        if (currentData == null || currentData.getVbd() == null) {
            return Collections.emptyList();
        }
        if (!route.isValidDirection(queryFrom, queryTo)) {
            return Collections.emptyList();
        }

        List<Station> subRoute = route.getSubRoute(queryFrom, queryTo);
        if (subRoute.size() < 3) {
            return Collections.emptyList();
        }

        List<ConnectingOption> options = new ArrayList<>();

        for (int i = 1; i < subRoute.size() - 1; i++) {
            String transferStation = subRoute.get(i).getCode();

            List<BerthRecord> leg1 = findDirectVacantBerths(queryFrom, transferStation, "ALL", "ALL");
            List<BerthRecord> leg2 = findDirectVacantBerths(transferStation, queryTo, "ALL", "ALL");

            if (!leg1.isEmpty() && !leg2.isEmpty()) {
                for (BerthRecord r1 : leg1) {
                    for (BerthRecord r2 : leg2) {
                        options.add(new ConnectingOption(r1, r2, transferStation));
                        if (options.size() >= 25) {
                            return options;
                        }
                    }
                }
            }
        }
        return options;
    }

    public List<BerthRecord> getSeatsEmptyingAt(String stationCode) {
        if (currentData == null || currentData.getVbd() == null || stationCode == null) {
            return Collections.emptyList();
        }

        String clean = stationCode.trim().toUpperCase();
        return currentData.getVbd().stream()
                .filter(r -> r.getFrom().equalsIgnoreCase(clean))
                .sorted(Comparator.comparing(BerthRecord::getCoachName)
                        .thenComparingInt(BerthRecord::getBerthNumber))
                .collect(Collectors.toList());
    }

    public List<BerthRecord> getSeatsGettingOccupiedAt(String stationCode) {
        if (currentData == null || currentData.getVbd() == null || stationCode == null) {
            return Collections.emptyList();
        }

        String clean = stationCode.trim().toUpperCase();
        return currentData.getVbd().stream()
                .filter(r -> r.getTo().equalsIgnoreCase(clean))
                .sorted(Comparator.comparing(BerthRecord::getCoachName)
                        .thenComparingInt(BerthRecord::getBerthNumber))
                .collect(Collectors.toList());
    }

    public SeatVacancyTimeline getSeatTimeline(String coachName, int berthNumber) {
        String key = coachName.trim().toUpperCase() + "-" + berthNumber;
        SeatVacancyTimeline timeline = seatTimelines.get(key);
        if (timeline == null) {
            timeline = new SeatVacancyTimeline(coachName, berthNumber, route.getStations());
        }
        return timeline;
    }

    public List<StationFlowItem> getStationFlowSummary() {
        List<StationFlowItem> items = new ArrayList<>();
        for (Station s : route.getStations()) {
            int emptying = getSeatsEmptyingAt(s.getCode()).size();
            int occupying = getSeatsGettingOccupiedAt(s.getCode()).size();
            items.add(new StationFlowItem(s.getCode(), s.getName(), emptying, occupying));
        }
        return items;
    }

    public void exportToCsv(List<BerthRecord> records, File targetFile) throws IOException {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8))) {
            writer.println("Coach,Seat Number,Seat Position,From Station,To Station,Split No");
            for (BerthRecord r : records) {
                writer.printf("%s,%d,\"%s\",%s,%s,%d%n",
                        r.getCoachName(),
                        r.getBerthNumber(),
                        r.getSeatPosition(),
                        r.getFrom(),
                        r.getTo(),
                        r.getSplitNo());
            }
        }
    }
}
