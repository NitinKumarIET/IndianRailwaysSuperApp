package com.railways.superapp.ui.modules;

import com.railways.superapp.core.AppContext;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

/**
 * Module 7: Engine Diagnostics, Datasets, Memory Gauge, and System Configuration.
 */
public class SystemSettingsModule extends VBox {

    private Label memoryLabel;
    private ProgressBar memoryBar;
    private Label trainCountLabel;
    private Label stationCountLabel;

    public SystemSettingsModule() {
        setSpacing(16);
        setPadding(new Insets(20));
        getStyleClass().add("content-tab");

        initUI();
    }

    private void initUI() {
        Label pageTitle = new Label("Indian Railways SuperApp Engine Diagnostics & Configuration");
        pageTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        // 1. Dataset Telemetry Card
        VBox datasetCard = new VBox(10);
        datasetCard.getStyleClass().add("card-container");

        Label dataTitle = new Label("Bundled Datasets & National Repository Stats");
        dataTitle.getStyleClass().add("card-title");

        GridPane dataGrid = new GridPane();
        dataGrid.setHgap(16);
        dataGrid.setVgap(10);

        dataGrid.add(new Label("Master Stations Catalog:"), 0, 0);
        stationCountLabel = new Label(AppContext.getInstance().getStationDatabaseService().getMasterStationList().size() + " Stations (SQLite `stations.db`)");
        stationCountLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #16a34a;");
        dataGrid.add(stationCountLabel, 1, 0);

        dataGrid.add(new Label("National Trains & Timetables:"), 0, 1);
        trainCountLabel = new Label(AppContext.getInstance().getTimetableService().getTotalTrainsCount() + " Trains (`trains.json`, `train_schedules.json`)");
        trainCountLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2563eb;");
        dataGrid.add(trainCountLabel, 1, 1);

        dataGrid.add(new Label("Railway Operating Zones:"), 0, 2);
        Label zoneLabel = new Label("18 Zonal Railways (NR, WR, CR, ER, SR, SCR, SWR, ECR, NCR, NER, SER, ECoR, NWR, WCR, SECR, NFR, METRO, KR)");
        zoneLabel.setStyle("-fx-text-fill: #475569;");
        dataGrid.add(zoneLabel, 1, 2);

        dataGrid.add(new Label("Station Infrastructure Enriched:"), 0, 3);
        Label enrichLabel = new Label("100% Verified Platform Counts, Commercial Classifications (NSG1-6, SG1-3, HG1-3)");
        enrichLabel.setStyle("-fx-text-fill: #475569;");
        dataGrid.add(enrichLabel, 1, 3);

        datasetCard.getChildren().addAll(dataTitle, dataGrid);

        // 2. JVM Diagnostics & Memory Gauge Card
        VBox jvmCard = new VBox(12);
        jvmCard.getStyleClass().add("card-container");

        Label jvmTitle = new Label("JVM Health & Memory Telemetry");
        jvmTitle.getStyleClass().add("card-title");

        HBox memRow = new HBox(12);
        memRow.setAlignment(Pos.CENTER_LEFT);

        memoryLabel = new Label("Calculating heap usage...");
        memoryLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e3a8a;");

        memoryBar = new ProgressBar(0.0);
        memoryBar.setPrefWidth(240);

        Button gcBtn = new Button("🧹 Run Garbage Collector");
        gcBtn.getStyleClass().add("button-secondary");
        gcBtn.setOnAction(e -> {
            System.gc();
            updateMemoryStats();
        });

        memRow.getChildren().addAll(memoryLabel, memoryBar, gcBtn);

        Label jvmVersion = new Label(String.format("Java Runtime: %s (%s) • Architecture: %s",
                System.getProperty("java.version"), System.getProperty("java.vendor"), System.getProperty("os.arch")));
        jvmVersion.setStyle("-fx-text-fill: #64748b; -fx-font-size: 11px;");

        jvmCard.getChildren().addAll(jvmTitle, memRow, jvmVersion);

        // 3. Theme & Preferences Card
        VBox prefCard = new VBox(10);
        prefCard.getStyleClass().add("card-container");

        Label prefTitle = new Label("Display Theme & Appearance");
        prefTitle.getStyleClass().add("card-title");

        HBox themeRow = new HBox(14);
        themeRow.setAlignment(Pos.CENTER_LEFT);

        Button themeToggleBtn = new Button("🌓 Toggle Dark / Light Mode");
        themeToggleBtn.getStyleClass().add("button-primary");
        themeToggleBtn.setOnAction(e -> AppContext.getInstance().getThemeManager().toggleTheme());

        Label themeDesc = new Label("Switch between Official Indian Railways Crimson Day Mode and Dark Operations Night Mode.");
        themeDesc.setStyle("-fx-text-fill: #475569;");

        themeRow.getChildren().addAll(themeToggleBtn, themeDesc);
        prefCard.getChildren().addAll(prefTitle, themeRow);

        getChildren().addAll(pageTitle, datasetCard, jvmCard, prefCard);

        // Periodic memory update
        Timeline memTimeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> updateMemoryStats()));
        memTimeline.setCycleCount(Animation.INDEFINITE);
        memTimeline.play();
        updateMemoryStats();
    }

    private void updateMemoryStats() {
        Runtime rt = Runtime.getRuntime();
        long total = rt.totalMemory();
        long free = rt.freeMemory();
        long used = total - free;
        double pct = (double) used / total;

        memoryLabel.setText(String.format("Heap Memory: %,d MB / %,d MB (%.1f%%)",
                used / (1024 * 1024), total / (1024 * 1024), pct * 100.0));
        memoryBar.setProgress(pct);
    }
}
