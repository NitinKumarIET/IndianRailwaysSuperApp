package com.railways.superapp;

import com.railways.superapp.model.*;
import com.railways.superapp.service.boarding.SimulatedChartProvider;
import com.railways.superapp.service.boarding.TrainBoardingService;
import com.railways.superapp.service.footfall.FootfallAnalyticsService;
import com.railways.superapp.service.footfall.FootfallIngestionService;
import com.railways.superapp.service.footfall.FootfallStationRepository;
import com.railways.superapp.service.stations.StationMasterDatabaseService;
import com.railways.superapp.service.timetable.TimetableService;
import com.railways.superapp.service.vacantberth.VacantBerthService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive integration tests verifying all 5 core railway subsystems:
 * 1. Timetables & Station-to-Station Routing
 * 2. Master Station Infrastructure & SQLite Platforms
 * 3. Commercial Stoppage Boarding & Occupancy Calculations
 * 4. IRCTC Vacant Berths & 2-Leg Seat-Hopping Combinations
 * 5. CRIS Concourse Footfall Telemetry & Congestion Alarms
 */
public class SuperAppIntegrationTest {

    @BeforeAll
    static void initJavaFxToolkit() {
        // Initialize JavaFX toolkit if not headless
        try {
            javafx.application.Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
            // Toolkit already initialized
        }
    }

    @Test
    @DisplayName("Test Timetable Service: Train search & station-to-station lookup")
    void testTimetableService() {
        TimetableService timetable = TimetableService.getInstance();
        assertTrue(timetable.getTotalTrainsCount() > 0, "Trains should be loaded into timetable service");
        assertTrue(timetable.getTotalStationsCount() > 0, "Stations should be loaded into timetable service");

        // Station Search
        List<Station> stations = timetable.searchStations("NDLS");
        assertFalse(stations.isEmpty(), "Should find New Delhi station for 'NDLS'");
        assertEquals("NDLS", stations.get(0).getCode());

        // Train Lookup
        Train gomti = timetable.getTrainByNumber("12419");
        if (gomti != null) {
            assertEquals("12419", gomti.getTrainNumber());
            assertNotNull(gomti.getSchedule(), "Gomti Express schedule should exist");
        }

        // Trains between stations
        List<TrainSearchResult> results = timetable.findTrainsBetweenStations("NDLS", "BSB");
        assertNotNull(results);
    }

    @Test
    @DisplayName("Test Station Master: SQLite persistence & platform counts")
    void testStationMaster() {
        StationMasterDatabaseService dbService = StationMasterDatabaseService.getInstance();
        assertNotNull(dbService.getMasterStationList());
        assertTrue(dbService.getMasterStationList().size() > 100, "Should have stations in master database");

        // Verify platform count for major hub
        Station ndls = dbService.getStationByCode("NDLS");
        if (ndls != null) {
            assertTrue(ndls.getPlatformCount() >= 10, "NDLS should have 10+ platforms");
        }

        // Verify unique zones and categories
        List<String> zones = dbService.getUniqueZones();
        assertFalse(zones.isEmpty(), "Zones should not be empty");
        assertTrue(zones.contains("NR") || zones.contains("CR") || zones.contains("WR"));
    }

    @Test
    @DisplayName("Test Train Boarding Service: Occupancy curves & flow balance")
    void testTrainBoardingService() {
        SimulatedChartProvider provider = new SimulatedChartProvider();
        TrainBoardingService service = TrainBoardingService.getInstance();

        LocalDate date = LocalDate.now();
        TrainSchedule schedule = provider.fetchSchedule("12952", date, "MMCT");
        List<CoachComposition> coaches = provider.fetchCoachComposition("12952", date, "MMCT");

        assertNotNull(schedule);
        assertFalse(coaches.isEmpty());

        TrainBoardingReport report = service.analyze(schedule, date, coaches, "PREPARED", "Test Provider");
        assertNotNull(report);
        assertTrue(report.getTotalCapacity() > 0);
        assertTrue(report.getTotalBoarded() > 0);
        assertTrue(report.getTotalDeboarded() > 0);

        // Verify passenger flow balance
        assertEquals(report.getTotalBoarded(), report.getTotalDeboarded(), "Total boarded must equal total deboarded");
        assertFalse(report.getStationSummaries().isEmpty());
    }

    @Test
    @DisplayName("Test Vacant Berth Service: Gomti Express journey search & seat hopping")
    void testVacantBerthService() {
        VacantBerthService service = VacantBerthService.getInstance();
        assertNotNull(service.getCurrentData(), "Sample Gomti Express data should be loaded");

        // Direct Vacant Berths from LKO to CNB
        List<BerthRecord> direct = service.findDirectVacantBerths("LKO", "CNB", "ALL", "ALL");
        assertNotNull(direct);

        // Seat Emptying at FZD
        List<BerthRecord> emptyingAtFzd = service.getSeatsEmptyingAt("FZD");
        assertNotNull(emptyingAtFzd);

        // Seat Timeline for C1-71
        SeatVacancyTimeline timeline = service.getSeatTimeline("C1", 71);
        assertNotNull(timeline);
        assertEquals("C1-71", timeline.getSeatKey());

        // Connecting Options
        List<ConnectingOption> connects = service.findConnectingBerths("LKO", "NDLS");
        assertNotNull(connects);
    }

    @Test
    @DisplayName("Test Footfall Analytics: Diurnal curves, rush modeling & alerts")
    void testFootfallAnalyticsService() {
        FootfallStationRepository repo = new FootfallStationRepository();
        FootfallIngestionService ingestion = new FootfallIngestionService(repo);
        FootfallAnalyticsService analytics = new FootfallAnalyticsService(repo, ingestion);

        assertTrue(analytics.getNetworkTotalFootfall() > 0, "Network footfall should be calculated");
        assertTrue(analytics.getNetworkUtsDaily() > 0, "UTS daily commuter footfall should be non-zero");

        // Diurnal curve
        double[] diurnal = ingestion.getDiurnalCurve(100_000);
        assertEquals(24, diurnal.length, "Diurnal curve must have 24 hourly buckets");

        // Scenario Rush Modeling
        analytics.applyScenario("Chhath Puja / Diwali Rush", 1.45);
        assertEquals("Chhath Puja / Diwali Rush", analytics.getActiveScenario());
        assertTrue(analytics.getNetworkTotalFootfall() > 0);

        // Instant crowd surge
        analytics.injectCrowdSurge("NDLS", 0.30);
        FootfallSnapshot ndlsSnap = analytics.getSnapshot("NDLS");
        assertNotNull(ndlsSnap);
        assertTrue(ndlsSnap.getCapacityUtilizationPercent() > 0);

        // Daily CRIS briefing
        String briefing = analytics.generateCrisDailyBriefing();
        assertNotNull(briefing);
        assertTrue(briefing.contains("CRIS"), "Briefing should include CRIS header");
    }
}
