package com.railways.superapp.service.timetable;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.railways.superapp.model.Station;
import com.railways.superapp.model.Train;
import com.railways.superapp.model.TrainSearchResult;
import com.railways.superapp.model.TrainStop;
import com.railways.superapp.service.stations.StationMasterDatabaseService;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * High-performance timetable service indexing 3,745+ Indian Railways trains, routes,
 * stoppage timetables, and station-to-station journey lookups.
 */
public class TimetableService {

    private static TimetableService instance;

    private final List<Station> searchableStations = new ArrayList<>();
    private final List<Train> allTrains = new ArrayList<>();
    private final Map<String, Station> stationByCode = new HashMap<>();
    private final Map<String, Train> trainByNumber = new HashMap<>();
    private final Gson gson = new Gson();

    private TimetableService() {
        loadData();
    }

    public static synchronized TimetableService getInstance() {
        if (instance == null) {
            instance = new TimetableService();
        }
        return instance;
    }

    private void loadData() {
        try {
            // First load master stations from SQLite
            StationMasterDatabaseService dbService = StationMasterDatabaseService.getInstance();
            for (Station s : dbService.getMasterStationList()) {
                stationByCode.put(s.getCode().toUpperCase(), s);
                searchableStations.add(s);
            }

            // Also load stations.json if available
            InputStream stationsStream = getClass().getResourceAsStream("/data/stations.json");
            if (stationsStream != null) {
                try (InputStreamReader reader = new InputStreamReader(stationsStream, StandardCharsets.UTF_8)) {
                    Type stationListType = new TypeToken<List<Station>>() {}.getType();
                    List<Station> loadedStations = gson.fromJson(reader, stationListType);
                    if (loadedStations != null) {
                        for (Station s : loadedStations) {
                            String code = s.getCode().toUpperCase();
                            if (!stationByCode.containsKey(code)) {
                                stationByCode.put(code, s);
                                searchableStations.add(s);
                            }
                        }
                    }
                }
            }

            // Load trains
            InputStream trainsStream = getClass().getResourceAsStream("/data/trains.json");
            if (trainsStream != null) {
                try (InputStreamReader reader = new InputStreamReader(trainsStream, StandardCharsets.UTF_8)) {
                    Type trainListType = new TypeToken<List<Train>>() {}.getType();
                    List<Train> loadedTrains = gson.fromJson(reader, trainListType);
                    if (loadedTrains != null) {
                        allTrains.addAll(loadedTrains);
                        for (Train t : loadedTrains) {
                            trainByNumber.put(t.getTrainNumber().trim(), t);

                            // Dynamically register missing station codes from train schedules
                            if (t.getSchedule() != null) {
                                for (TrainStop stop : t.getSchedule()) {
                                    String code = stop.getStationCode().toUpperCase();
                                    if (!stationByCode.containsKey(code)) {
                                        Station autoStation = new Station(code, stop.getStationName());
                                        stationByCode.put(code, autoStation);
                                        searchableStations.add(autoStation);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            searchableStations.sort(Comparator.comparing(Station::getName, String.CASE_INSENSITIVE_ORDER));
            allTrains.sort(Comparator.comparing(Train::getTrainNumber));

        } catch (Exception e) {
            System.err.println("Error loading timetable datasets: " + e.getMessage());
        }
    }

    public List<Station> searchStations(String query) {
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String q = query.trim().toUpperCase();

        // 1. Exact code match
        List<Station> exactCodeMatches = searchableStations.stream()
                .filter(s -> s.getCode().equalsIgnoreCase(q))
                .collect(Collectors.toList());

        // 2. Starts with code
        List<Station> startsWithCode = searchableStations.stream()
                .filter(s -> s.getCode().startsWith(q) && !s.getCode().equalsIgnoreCase(q))
                .collect(Collectors.toList());

        // 3. Name starts with query
        List<Station> nameStarts = searchableStations.stream()
                .filter(s -> s.getName().toUpperCase().startsWith(q))
                .collect(Collectors.toList());

        // 4. Name contains query
        List<Station> nameContains = searchableStations.stream()
                .filter(s -> s.getName().toUpperCase().contains(q) && !s.getName().toUpperCase().startsWith(q))
                .collect(Collectors.toList());

        LinkedHashSet<Station> resultSet = new LinkedHashSet<>();
        resultSet.addAll(exactCodeMatches);
        resultSet.addAll(startsWithCode);
        resultSet.addAll(nameStarts);
        resultSet.addAll(nameContains);

        return resultSet.stream().limit(25).collect(Collectors.toList());
    }

    public Station getStationByCode(String code) {
        if (code == null) return null;
        return stationByCode.get(code.trim().toUpperCase());
    }

    public Train getTrainByNumber(String trainNumber) {
        if (trainNumber == null) return null;
        return trainByNumber.get(trainNumber.trim());
    }

    public List<Train> searchTrains(String query) {
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String q = query.trim().toUpperCase();

        return allTrains.stream()
                .filter(t -> t.getTrainNumber().contains(q) || t.getTrainName().toUpperCase().contains(q))
                .sorted((a, b) -> {
                    boolean aStarts = a.getTrainNumber().startsWith(q) || a.getTrainName().toUpperCase().startsWith(q);
                    boolean bStarts = b.getTrainNumber().startsWith(q) || b.getTrainName().toUpperCase().startsWith(q);
                    if (aStarts && !bStarts) return -1;
                    if (!aStarts && bStarts) return 1;
                    return a.getTrainNumber().compareTo(b.getTrainNumber());
                })
                .limit(30)
                .collect(Collectors.toList());
    }

    public List<TrainSearchResult> findTrainsBetweenStations(String fromStationCode, String toStationCode) {
        if (fromStationCode == null || toStationCode == null) {
            return Collections.emptyList();
        }

        String fromCode = fromStationCode.trim().toUpperCase();
        String toCode = toStationCode.trim().toUpperCase();

        if (fromCode.equals(toCode)) {
            return Collections.emptyList();
        }

        List<TrainSearchResult> results = new ArrayList<>();

        for (Train train : allTrains) {
            List<TrainStop> schedule = train.getSchedule();
            if (schedule == null || schedule.isEmpty()) continue;

            TrainStop fromStop = null;
            TrainStop toStop = null;

            for (TrainStop stop : schedule) {
                String stopCode = stop.getStationCode().toUpperCase();
                if (stopCode.equals(fromCode) && fromStop == null) {
                    fromStop = stop;
                } else if (stopCode.equals(toCode) && fromStop != null && toStop == null) {
                    toStop = stop;
                    break;
                }
            }

            if (fromStop != null && toStop != null) {
                results.add(new TrainSearchResult(train, fromStop, toStop));
            }
        }

        results.sort(Comparator.comparing(r -> r.getFromStop().getDepartureTime()));
        return results;
    }

    public List<TrainStop> getPassingTrainsAtStation(String stationCode) {
        if (stationCode == null) return Collections.emptyList();
        String code = stationCode.trim().toUpperCase();
        List<TrainStop> list = new ArrayList<>();

        for (Train t : allTrains) {
            if (t.getSchedule() != null) {
                for (TrainStop stop : t.getSchedule()) {
                    if (stop.getStationCode().equalsIgnoreCase(code)) {
                        list.add(stop);
                    }
                }
            }
        }
        return list;
    }

    public List<Train> getAllTrains() {
        return Collections.unmodifiableList(allTrains);
    }

    public int getTotalTrainsCount() {
        return allTrains.size();
    }

    public int getTotalStationsCount() {
        return searchableStations.size();
    }
}
