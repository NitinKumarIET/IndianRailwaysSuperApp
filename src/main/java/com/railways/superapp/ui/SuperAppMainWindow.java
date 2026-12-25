package com.railways.superapp.ui;

import com.railways.superapp.core.AppContext;
import com.railways.superapp.core.ThemeManager;
import com.railways.superapp.ui.modules.*;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Root Application Window featuring the Grand Executive Indian Railways Header,
 * 7 unified analytical modules, responsive Status Bar, and Cross-Module Context Bus.
 */
public class SuperAppMainWindow extends BorderPane {

    private final AppContext context;
    private final TabPane mainTabPane;
    private Label statusClockLabel;
    private Label statusDbLabel;

    public SuperAppMainWindow() {
        this.context = AppContext.getInstance();

        getStyleClass().add("root-pane");

        // 1. Grand Header Bar
        HBox headerBar = createHeaderBar();
        setTop(headerBar);

        // 2. Main Navigation Modules TabPane
        mainTabPane = new TabPane();
        mainTabPane.getStyleClass().add("main-tab-pane");
        mainTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        context.getNavigationCoordinator().setMainTabPane(mainTabPane);

        // Instantiate all 7 modules
        TrainEnquiryModule enquiryModule = new TrainEnquiryModule();
        TrainScheduleModule scheduleModule = new TrainScheduleModule();
        TrainBoardingModule boardingModule = new TrainBoardingModule();
        VacantBerthModule vacantBerthModule = new VacantBerthModule();
        FootfallTelemetryModule footfallModule = new FootfallTelemetryModule();
        StationsDirectoryModule stationsModule = new StationsDirectoryModule();
        SystemSettingsModule settingsModule = new SystemSettingsModule();

        Tab tab1 = new Tab("🚆 Trains Between Stations", enquiryModule);
        Tab tab2 = new Tab("⏱ Train Schedule & Halts", scheduleModule);
        Tab tab3 = new Tab("📈 Boarding & Stoppage Load", boardingModule);
        Tab tab4 = new Tab("💺 Vacant Berth & Seat Map", vacantBerthModule);
        Tab tab5 = new Tab("🏢 Footfall & Congestion", footfallModule);
        Tab tab6 = new Tab("🏛 National Stations & Platforms", stationsModule);
        Tab tab7 = new Tab("⚙ System Settings & Info", settingsModule);

        mainTabPane.getTabs().addAll(tab1, tab2, tab3, tab4, tab5, tab6, tab7);
        setCenter(mainTabPane);

        // 3. Status Bar
        HBox statusBar = createStatusBar();
        setBottom(statusBar);
    }

    private HBox createHeaderBar() {
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 22, 12, 22));
        header.getStyleClass().add("app-header");

        // Logo train badge
        Label logoBadge = new Label("IR-SUPER");
        logoBadge.getStyleClass().add("logo-badge");

        VBox titleBox = new VBox(2);
        Label appTitle = new Label("Indian Railways SuperApp | RailPulse Enterprise Operations Suite");
        appTitle.getStyleClass().add("app-title");
        Label appSubtitle = new Label("National Timetables • Stoppage Boarding Monitors • Vacant Berth Analytics • Footfall Telemetry • Platform Infrastructure");
        appSubtitle.getStyleClass().add("app-subtitle");
        titleBox.getChildren().addAll(appTitle, appSubtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Database status pill
        int stnCount = context.getStationDatabaseService().getMasterStationList().size();
        int trnCount = context.getTimetableService().getTotalTrainsCount();
        statusDbLabel = new Label("● Database: " + String.format("%,d", trnCount) + " Trains • " + String.format("%,d", stnCount) + " Stations • 18 Zones");
        statusDbLabel.getStyleClass().add("status-pill");

        // Dark / Light Mode Toggle Button
        Button themeBtn = new Button("🌙 Dark Operations");
        themeBtn.getStyleClass().addAll("button-secondary", "theme-toggle-btn");
        themeBtn.setOnAction(e -> {
            context.getThemeManager().toggleTheme();
            themeBtn.setText(context.getThemeManager().isDarkMode() ? "☀️ Daylight Mode" : "🌙 Dark Operations");
        });

        context.getThemeManager().addThemeListener(isDark -> {
            themeBtn.setText(isDark ? "☀️ Daylight Mode" : "🌙 Dark Operations");
        });

        header.getChildren().addAll(logoBadge, titleBox, spacer, statusDbLabel, themeBtn);
        return header;
    }

    private HBox createStatusBar() {
        HBox footer = new HBox(16);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(8, 20, 8, 20));
        footer.getStyleClass().add("app-footer");

        Label copyrightLabel = new Label("Indian Railways Unified Enterprise System • Ministry of Railways (CRIS / Railway Board)");
        copyrightLabel.getStyleClass().add("footer-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        statusClockLabel = new Label();
        statusClockLabel.getStyleClass().add("footer-label");

        DateTimeFormatter clockFormatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy • HH:mm:ss");
        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            statusClockLabel.setText(LocalDateTime.now().format(clockFormatter));
        }));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
        statusClockLabel.setText(LocalDateTime.now().format(clockFormatter));

        footer.getChildren().addAll(copyrightLabel, spacer, statusClockLabel);
        return footer;
    }
}
