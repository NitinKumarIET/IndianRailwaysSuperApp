package com.railways.superapp.service.stations;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.railways.superapp.model.Station;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.util.*;

/**
 * SQLite embedded database service managing the complete 8,477 Indian Railways passenger
 * stations catalog, infrastructure platform counts, commercial categories, and CRUD persistence.
 */
public class StationMasterDatabaseService {

    private static StationMasterDatabaseService instance;
    private final String dbUrl;
    private final File dbFile;
    private final ObservableList<Station> masterStationList = FXCollections.observableArrayList();
    private final Map<String, Station> stationByCodeMap = new HashMap<>();

    private StationMasterDatabaseService() {
        String userHome = System.getProperty("user.home");
        File appDir = new File(userHome, ".indian_railways");
        if (!appDir.exists()) {
            appDir.mkdirs();
        }
        dbFile = new File(appDir, "stations.db");
        dbUrl = "jdbc:sqlite:" + dbFile.getAbsolutePath();

        initializeDatabase();
        reloadFromDatabase();
    }

    public static synchronized StationMasterDatabaseService getInstance() {
        if (instance == null) {
            instance = new StationMasterDatabaseService();
        }
        return instance;
    }

    private void initializeDatabase() {
        try {
            if (!dbFile.exists() || dbFile.length() == 0) {
                copyDefaultDatabase();
            }

            try (Connection conn = getConnection();
                 Statement stmt = conn.createStatement()) {
                stmt.execute("""
                    CREATE TABLE IF NOT EXISTS stations (
                        sno INTEGER PRIMARY KEY,
                        station_name TEXT NOT NULL,
                        station_code TEXT NOT NULL,
                        category TEXT NOT NULL,
                        division TEXT NOT NULL,
                        zone TEXT NOT NULL,
                        district TEXT,
                        state TEXT,
                        platform_count INTEGER NOT NULL
                    )
                """);
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_code ON stations(station_code)");
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_name ON stations(station_name)");
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_zone ON stations(zone)");
                stmt.execute("CREATE INDEX IF NOT EXISTS idx_cat ON stations(category)");
            }
        } catch (Exception e) {
            System.err.println("Error initializing SQLite database: " + e.getMessage());
        }
    }

    private void copyDefaultDatabase() {
        try (InputStream is = getClass().getResourceAsStream("/data/stations.db")) {
            if (is != null) {
                Files.copy(is, dbFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                return;
            }
        } catch (IOException ignored) {}

        File localDb = new File("src/main/resources/data/stations.db");
        if (localDb.exists()) {
            try {
                Files.copy(localDb.toPath(), dbFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl);
    }

    public synchronized void reloadFromDatabase() {
        masterStationList.clear();
        stationByCodeMap.clear();

        String sql = "SELECT sno, station_name, station_code, category, division, zone, district, state, platform_count FROM stations ORDER BY sno ASC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Station s = new Station(
                        rs.getInt("sno"),
                        rs.getString("station_name"),
                        rs.getString("station_code"),
                        rs.getString("category"),
                        rs.getString("division"),
                        rs.getString("zone"),
                        rs.getString("district"),
                        rs.getString("state"),
                        rs.getInt("platform_count")
                );
                masterStationList.add(s);
                stationByCodeMap.put(s.getCode().toUpperCase(), s);
            }
        } catch (SQLException e) {
            System.err.println("Error loading stations from SQLite: " + e.getMessage());
        }
    }

    public ObservableList<Station> getMasterStationList() {
        return masterStationList;
    }

    public Station getStationByCode(String code) {
        if (code == null) return null;
        return stationByCodeMap.get(code.trim().toUpperCase());
    }

    public boolean updatePlatformCount(String stationCode, int newPlatformCount) {
        String sql = "UPDATE stations SET platform_count = ? WHERE station_code = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, Math.max(1, newPlatformCount));
            pstmt.setString(2, stationCode.trim().toUpperCase());
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                Station st = getStationByCode(stationCode);
                if (st != null) {
                    st.setPlatformCount(newPlatformCount);
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error updating platform count: " + e.getMessage());
        }
        return false;
    }

    public boolean saveOrUpdateStation(Station s) {
        if (s == null) return false;
        boolean exists = getStationByCode(s.getCode()) != null;
        String sql;
        if (exists) {
            sql = "UPDATE stations SET station_name = ?, category = ?, division = ?, zone = ?, district = ?, state = ?, platform_count = ? WHERE station_code = ?";
        } else {
            sql = "INSERT INTO stations (station_name, category, division, zone, district, state, platform_count, station_code) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        }

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, s.getName());
            pstmt.setString(2, s.getCategory());
            pstmt.setString(3, s.getDivision());
            pstmt.setString(4, s.getZone());
            pstmt.setString(5, s.getDistrict());
            pstmt.setString(6, s.getState());
            pstmt.setInt(7, s.getPlatformCount());
            pstmt.setString(8, s.getCode());

            pstmt.executeUpdate();
            reloadFromDatabase();
            return true;
        } catch (SQLException e) {
            System.err.println("Error saving station: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteStation(String stationCode) {
        String sql = "DELETE FROM stations WHERE station_code = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, stationCode.trim().toUpperCase());
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                reloadFromDatabase();
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error deleting station: " + e.getMessage());
        }
        return false;
    }

    public List<String> getUniqueZones() {
        Set<String> zones = new TreeSet<>();
        for (Station s : masterStationList) {
            if (s.getZone() != null && !s.getZone().isBlank()) {
                zones.add(s.getZone().toUpperCase());
            }
        }
        return new ArrayList<>(zones);
    }

    public List<String> getDivisionsForZone(String zone) {
        Set<String> divisions = new TreeSet<>();
        for (Station s : masterStationList) {
            if (zone == null || zone.equalsIgnoreCase("ALL") || zone.equalsIgnoreCase(s.getZone())) {
                if (s.getDivision() != null && !s.getDivision().isBlank()) {
                    divisions.add(s.getDivision().toUpperCase());
                }
            }
        }
        return new ArrayList<>(divisions);
    }

    public List<String> getUniqueCategories() {
        Set<String> categories = new LinkedHashSet<>(List.of(
                "NSG1", "NSG2", "NSG3", "NSG4", "NSG5", "NSG6",
                "SG1", "SG2", "SG3",
                "HG1", "HG2", "HG3"
        ));
        return new ArrayList<>(categories);
    }

    public List<String> getUniqueStates() {
        Set<String> states = new TreeSet<>();
        for (Station s : masterStationList) {
            if (s.getState() != null && !s.getState().isBlank()) {
                states.add(s.getState().toUpperCase());
            }
        }
        return new ArrayList<>(states);
    }

    public void exportToCsv(File file, List<Station> stationsToExport) throws IOException {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"))) {
            writer.println("S.No,Station Name,Station Code,Category,Division,Zone,District,State,Platform Count");
            for (Station s : stationsToExport) {
                writer.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%d%n",
                        s.getSno(),
                        escapeCsv(s.getName()),
                        escapeCsv(s.getCode()),
                        escapeCsv(s.getCategory()),
                        escapeCsv(s.getDivision()),
                        escapeCsv(s.getZone()),
                        escapeCsv(s.getDistrict()),
                        escapeCsv(s.getState()),
                        s.getPlatformCount());
            }
        }
    }

    public void exportToJson(File file, List<Station> stationsToExport) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), "UTF-8")) {
            gson.toJson(stationsToExport, writer);
        }
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        return val.replace("\"", "\"\"");
    }
}
