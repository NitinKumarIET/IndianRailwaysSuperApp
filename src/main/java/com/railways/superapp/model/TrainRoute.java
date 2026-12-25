package com.railways.superapp.model;

import com.railways.superapp.service.stations.StationMasterDatabaseService;

import java.util.*;

/**
 * Ordered sequence of stations along a train route for vacant berth journey matching.
 * Provides topological route inference from IRCTC vbd records.
 */
public class TrainRoute {

    private static final List<String> DEFAULT_GOMTI_ROUTE = List.of(
            "LKO", "ON", "CNB", "PNKD", "RURA", "JJK", "PHD", "BNT",
            "ETW", "SKB", "FZD", "TDL", "HRS", "ALJN", "KRJ", "GZB", "NDLS"
    );

    private final List<Station> stations = new ArrayList<>();
    private final Map<String, Station> stationMap = new HashMap<>();
    private final Map<String, Integer> stationIndices = new HashMap<>();

    public TrainRoute() {
        this(DEFAULT_GOMTI_ROUTE);
    }

    public TrainRoute(List<String> stationCodes) {
        setStations(stationCodes);
    }

    public void setStations(List<String> codes) {
        stations.clear();
        stationMap.clear();
        stationIndices.clear();

        int seq = 0;
        for (String code : codes) {
            if (code == null || code.isBlank()) continue;
            String clean = code.trim().toUpperCase();
            if (!stationIndices.containsKey(clean)) {
                Station s = lookupStation(clean);
                stations.add(s);
                stationMap.put(clean, s);
                stationIndices.put(clean, seq);
                seq++;
            }
        }
    }

    private Station lookupStation(String code) {
        Station master = StationMasterDatabaseService.getInstance().getStationByCode(code);
        if (master != null) {
            return new Station(master.getCode(), master.getName());
        }
        return new Station(code, code);
    }

    public static TrainRoute inferRouteFromRecords(List<BerthRecord> records) {
        Map<String, Set<String>> outgoing = new LinkedHashMap<>();
        Map<String, Integer> inDegree = new LinkedHashMap<>();
        Set<String> allStations = new LinkedHashSet<>();

        for (String def : DEFAULT_GOMTI_ROUTE) {
            allStations.add(def);
            outgoing.put(def, new LinkedHashSet<>());
            inDegree.put(def, 0);
        }

        for (int i = 0; i < DEFAULT_GOMTI_ROUTE.size() - 1; i++) {
            String u = DEFAULT_GOMTI_ROUTE.get(i);
            String v = DEFAULT_GOMTI_ROUTE.get(i + 1);
            outgoing.get(u).add(v);
        }

        for (BerthRecord r : records) {
            String u = r.getFrom().trim().toUpperCase();
            String v = r.getTo().trim().toUpperCase();
            if (u.isEmpty() || v.isEmpty() || u.equals(v)) continue;

            allStations.add(u);
            allStations.add(v);
            outgoing.computeIfAbsent(u, k -> new LinkedHashSet<>()).add(v);
            outgoing.computeIfAbsent(v, k -> new LinkedHashSet<>());
            inDegree.putIfAbsent(u, 0);
            inDegree.putIfAbsent(v, 0);
        }

        for (Set<String> neighbors : outgoing.values()) {
            for (String target : neighbors) {
                inDegree.put(target, inDegree.getOrDefault(target, 0) + 1);
            }
        }

        PriorityQueue<String> queue = new PriorityQueue<>((a, b) -> {
            int idxA = DEFAULT_GOMTI_ROUTE.indexOf(a);
            int idxB = DEFAULT_GOMTI_ROUTE.indexOf(b);
            if (idxA != -1 && idxB != -1) return Integer.compare(idxA, idxB);
            if (idxA != -1) return -1;
            if (idxB != -1) return 1;
            return a.compareTo(b);
        });

        for (String stn : allStations) {
            if (inDegree.getOrDefault(stn, 0) == 0) {
                queue.add(stn);
            }
        }

        List<String> sorted = new ArrayList<>();
        while (!queue.isEmpty()) {
            String curr = queue.poll();
            sorted.add(curr);

            for (String neighbor : outgoing.getOrDefault(curr, Collections.emptySet())) {
                int deg = inDegree.get(neighbor) - 1;
                inDegree.put(neighbor, deg);
                if (deg == 0) {
                    queue.add(neighbor);
                }
            }
        }

        for (String stn : allStations) {
            if (!sorted.contains(stn)) {
                sorted.add(stn);
            }
        }

        return new TrainRoute(sorted);
    }

    public List<Station> getStations() {
        return Collections.unmodifiableList(stations);
    }

    public Station getStation(String code) {
        if (code == null) return null;
        return stationMap.get(code.trim().toUpperCase());
    }

    public int indexOf(String code) {
        if (code == null) return -1;
        return stationIndices.getOrDefault(code.trim().toUpperCase(), -1);
    }

    public boolean isValidDirection(String fromCode, String toCode) {
        int fromIdx = indexOf(fromCode);
        int toIdx = indexOf(toCode);
        return fromIdx != -1 && toIdx != -1 && fromIdx < toIdx;
    }

    public boolean coversJourney(String vacantFrom, String vacantTo, String queryFrom, String queryTo) {
        int vFrom = indexOf(vacantFrom);
        int vTo = indexOf(vacantTo);
        int qFrom = indexOf(queryFrom);
        int qTo = indexOf(queryTo);

        if (vFrom == -1 || vTo == -1 || qFrom == -1 || qTo == -1) return false;
        return vFrom <= qFrom && vTo >= qTo && qFrom < qTo;
    }

    public List<Station> getSubRoute(String fromCode, String toCode) {
        int start = indexOf(fromCode);
        int end = indexOf(toCode);
        if (start == -1 || end == -1 || start >= end) {
            return Collections.emptyList();
        }
        return stations.subList(start, end + 1);
    }
}
