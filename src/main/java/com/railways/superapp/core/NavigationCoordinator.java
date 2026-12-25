package com.railways.superapp.core;

import com.railways.superapp.model.Station;
import com.railways.superapp.model.Train;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

import java.util.function.Consumer;

/**
 * Cross-module navigation coordinator and event broker.
 * Enables seamless one-click workflows across Timetable, Boarding Monitor,
 * Vacant Berth Analyser, Station Master, and Footfall Telemetry.
 */
public class NavigationCoordinator {

    private TabPane mainTabPane;
    private Consumer<Train> onTrainScheduleRequested;
    private Consumer<String> onBoardingTrainRequested;
    private Consumer<String> onVacantBerthTrainRequested;
    private Consumer<String> onStationDirectoryRequested;
    private Consumer<String> onFootfallStationRequested;

    public void setMainTabPane(TabPane mainTabPane) {
        this.mainTabPane = mainTabPane;
    }

    public void setOnTrainScheduleRequested(Consumer<Train> listener) {
        this.onTrainScheduleRequested = listener;
    }

    public void setOnBoardingTrainRequested(Consumer<String> listener) {
        this.onBoardingTrainRequested = listener;
    }

    public void setOnVacantBerthTrainRequested(Consumer<String> listener) {
        this.onVacantBerthTrainRequested = listener;
    }

    public void setOnStationDirectoryRequested(Consumer<String> listener) {
        this.onStationDirectoryRequested = listener;
    }

    public void setOnFootfallStationRequested(Consumer<String> listener) {
        this.onFootfallStationRequested = listener;
    }

    public void selectTab(int tabIndex) {
        if (mainTabPane != null && tabIndex >= 0 && tabIndex < mainTabPane.getTabs().size()) {
            mainTabPane.getSelectionModel().select(tabIndex);
        }
    }

    public void jumpToTrainSchedule(Train train) {
        selectTab(1); // Tab 2: Train Schedule
        if (onTrainScheduleRequested != null && train != null) {
            onTrainScheduleRequested.accept(train);
        }
    }

    public void jumpToBoardingMonitor(String trainNumber) {
        selectTab(2); // Tab 3: Train Boarding Monitor
        if (onBoardingTrainRequested != null && trainNumber != null) {
            onBoardingTrainRequested.accept(trainNumber);
        }
    }

    public void jumpToVacantBerths(String trainNumber) {
        selectTab(3); // Tab 4: Vacant Berths & Seat Map
        if (onVacantBerthTrainRequested != null && trainNumber != null) {
            onVacantBerthTrainRequested.accept(trainNumber);
        }
    }

    public void jumpToStationDirectory(String stationCode) {
        selectTab(5); // Tab 6: National Stations Directory
        if (onStationDirectoryRequested != null && stationCode != null) {
            onStationDirectoryRequested.accept(stationCode);
        }
    }

    public void jumpToFootfallTelemetry(String stationCode) {
        selectTab(4); // Tab 5: Footfall Telemetry
        if (onFootfallStationRequested != null && stationCode != null) {
            onFootfallStationRequested.accept(stationCode);
        }
    }
}
