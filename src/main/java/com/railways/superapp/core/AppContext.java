package com.railways.superapp.core;

import com.railways.superapp.service.boarding.TrainBoardingService;
import com.railways.superapp.service.footfall.FootfallAnalyticsService;
import com.railways.superapp.service.footfall.FootfallIngestionService;
import com.railways.superapp.service.footfall.FootfallStationRepository;
import com.railways.superapp.service.stations.StationMasterDatabaseService;
import com.railways.superapp.service.timetable.TimetableService;
import com.railways.superapp.service.vacantberth.VacantBerthService;

/**
 * Dependency container providing single-point access to domain services and navigation.
 */
public class AppContext {

    private static AppContext instance;

    private final NavigationCoordinator navigationCoordinator;
    private final ThemeManager themeManager;
    private final StationMasterDatabaseService stationDatabaseService;
    private final TimetableService timetableService;
    private final TrainBoardingService boardingService;
    private final VacantBerthService vacantBerthService;
    private final FootfallStationRepository footfallRepository;
    private final FootfallIngestionService footfallIngestionService;
    private final FootfallAnalyticsService footfallAnalyticsService;

    private AppContext() {
        this.navigationCoordinator = new NavigationCoordinator();
        this.themeManager = new ThemeManager();

        this.stationDatabaseService = StationMasterDatabaseService.getInstance();
        this.timetableService = TimetableService.getInstance();
        this.boardingService = TrainBoardingService.getInstance();
        this.vacantBerthService = VacantBerthService.getInstance();

        this.footfallRepository = new FootfallStationRepository();
        this.footfallIngestionService = new FootfallIngestionService(footfallRepository);
        this.footfallAnalyticsService = new FootfallAnalyticsService(footfallRepository, footfallIngestionService);
    }

    public static synchronized AppContext getInstance() {
        if (instance == null) {
            instance = new AppContext();
        }
        return instance;
    }

    public NavigationCoordinator getNavigationCoordinator() { return navigationCoordinator; }
    public ThemeManager getThemeManager() { return themeManager; }
    public StationMasterDatabaseService getStationDatabaseService() { return stationDatabaseService; }
    public TimetableService getTimetableService() { return timetableService; }
    public TrainBoardingService getBoardingService() { return boardingService; }
    public VacantBerthService getVacantBerthService() { return vacantBerthService; }
    public FootfallStationRepository getFootfallRepository() { return footfallRepository; }
    public FootfallIngestionService getFootfallIngestionService() { return footfallIngestionService; }
    public FootfallAnalyticsService getFootfallAnalyticsService() { return footfallAnalyticsService; }
}
