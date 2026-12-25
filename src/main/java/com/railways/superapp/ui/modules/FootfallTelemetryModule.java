package com.railways.superapp.ui.modules;

import com.railways.superapp.core.AppContext;
import com.railways.superapp.model.*;
import com.railways.superapp.service.footfall.FootfallAnalyticsService;
import com.railways.superapp.service.footfall.FootfallStationRepository;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Module 5: Passenger Footfall Telemetry, Concourse Capacity Stress, and RPF Congestion Alarms.
 */
public class FootfallTelemetryModule extends VBox {

    private final FootfallStationRepository repository;
    private final FootfallAnalyticsService analyticsService;

    // KPI Cards
    private Label kpiTotalFootfall;
    private Label kpiUtsCommuters;
    private Label kpiPrsReserved;
    private Label kpiPlatformPasses;
    private Label kpiBusiestHub;

    // Charts
    private BarChart<String, Number> zoneBarChart;
    private PieChart ticketPieChart;
    private TableView<Station> stressTable;
    private final ObservableList<Station> stressList = FXCollections.observableArrayList();

    // Explorer Tab
    private TextField explorerSearchField;
    private ComboBox<String> explorerZoneCombo;
    private ComboBox<String> explorerCongestionCombo;
    private TableView<Station> explorerTable;
    private final ObservableList<Station> explorerList = FXCollections.observableArrayList();

    // Inspector
    private Label inspectorStationName;
    private Label inspectorCapacityLabel;
    private Label inspectorFootfallLabel;
    private Label inspectorStressBadge;
    private AreaChart<String, Number> diurnalAreaChart;
    private XYChart.Series<String, Number> diurnalSeries;
    private ListView<String> manifestListView;
    private final ObservableList<String> manifestList = FXCollections.observableArrayList();

    // Simulation Tab
    private ComboBox<String> scenarioCombo;
    private ListView<String> liveTickerListView;
    private final ObservableList<String> liveTickerList = FXCollections.observableArrayList();
    private Timeline liveTickerAnimation;

    // Alerts Tab
    private TableView<CongestionAlert> alertsTable;
    private final ObservableList<CongestionAlert> alertsList = FXCollections.observableArrayList();

    public FootfallTelemetryModule() {
        this.repository = AppContext.getInstance().getFootfallRepository();
        this.analyticsService = AppContext.getInstance().getFootfallAnalyticsService();

        setSpacing(14);
        setPadding(new Insets(18));
        getStyleClass().add("content-tab");

        initUI();

        // Listen for jump requests from other modules
        AppContext.getInstance().getNavigationCoordinator().setOnFootfallStationRequested(this::selectStationInExplorer);

        // Update listener from service
        analyticsService.addUpdateListener(() -> Platform.runLater(this::refreshData));

        refreshData();
        startTelemetryTicker();
    }

    private void initUI() {
        // Module Top Header Bar
        HBox headerBar = new HBox(16);
        headerBar.setAlignment(Pos.CENTER_LEFT);
        headerBar.getStyleClass().add("card-container");

        Label icon = new Label("🏢");
        icon.setStyle("-fx-font-size: 24px;");

        VBox titleBox = new VBox(2);
        Label title = new Label("CRIS Enterprise Passenger Footfall & Congestion Telemetry");
        title.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label sub = new Label("UTS Unreserved • PRS Reserved Charting • 24-Hr Diurnal Curves • RPF Safety Alarms");
        sub.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569;");
        titleBox.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button briefBtn = new Button("📋 Copy CRIS Briefing");
        briefBtn.getStyleClass().add("button-secondary");
        briefBtn.setOnAction(e -> copyCrisBriefing());

        Button exportBtn = new Button("📥 Export Footfall CSV");
        exportBtn.getStyleClass().add("button-secondary");
        exportBtn.setOnAction(e -> exportFootfallCsv());

        headerBar.getChildren().addAll(icon, titleBox, spacer, briefBtn, exportBtn);

        // TabPane
        TabPane subTabs = new TabPane();
        subTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(subTabs, Priority.ALWAYS);

        // 1. Dashboard Tab
        Tab dashTab = new Tab("📊 Executive Dashboard", createDashboardTab());

        // 2. Station Explorer & Curves Tab
        Tab explorerTab = new Tab("🏛 Station Explorer & Diurnal Curves", createExplorerTab());

        // 3. Rush Simulation & Live Ticker Tab
        Tab simTab = new Tab("⚡ Rush Modeling & Live Stream", createSimulationTab());

        // 4. Congestion Alarms & SOPs Tab
        Tab alertsTab = new Tab("🚨 Congestion Alarms & SOPs", createAlertsTab());

        subTabs.getTabs().addAll(dashTab, explorerTab, simTab, alertsTab);

        getChildren().addAll(headerBar, subTabs);
    }

    private VBox createDashboardTab() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(12));

        // 5 KPI Cards Row
        HBox kpiRow = new HBox(10);
        kpiRow.setAlignment(Pos.CENTER);

        VBox kpi1 = createKpiCard("TOTAL NETWORK FOOTFALL", kpiTotalFootfall = new Label("0"), "UTS + PRS + Visitors", "#2563eb");
        VBox kpi2 = createKpiCard("UTS UNRESERVED COMMUTERS", kpiUtsCommuters = new Label("0"), "Daily + Season Passes", "#16a34a");
        VBox kpi3 = createKpiCard("PRS RESERVED PASSENGERS", kpiPrsReserved = new Label("0"), "AC & Sleeper Charted", "#8b5cf6");
        VBox kpi4 = createKpiCard("PLATFORM PASS VISITORS", kpiPlatformPasses = new Label("0"), "Concourse Non-Travellers", "#ea580c");
        VBox kpi5 = createKpiCard("BUSIEST NETWORK HUB", kpiBusiestHub = new Label("NDLS"), "Top Daily Volume", "#dc2626");

        kpiRow.getChildren().addAll(kpi1, kpi2, kpi3, kpi4, kpi5);

        // Charts & Leaderboard Row
        HBox midRow = new HBox(12);
        VBox.setVgrow(midRow, Priority.ALWAYS);

        // Bar Chart: Zone-wise Distribution
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Railway Zone");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Daily Passengers");
        zoneBarChart = new BarChart<>(xAxis, yAxis);
        zoneBarChart.setTitle("Zone-Wise Daily Passenger Footfall");
        zoneBarChart.setLegendVisible(false);
        zoneBarChart.setAnimated(false);
        HBox.setHgrow(zoneBarChart, Priority.ALWAYS);

        // Pie Chart: Ticketing Breakdown
        ticketPieChart = new PieChart();
        ticketPieChart.setTitle("Ticketing Stream Breakdown");
        ticketPieChart.setPrefWidth(300);

        midRow.getChildren().addAll(zoneBarChart, ticketPieChart);

        // Leaderboard Table: Top 10 Stressed Stations
        VBox leaderBox = new VBox(6);
        leaderBox.getStyleClass().add("card-container");
        leaderBox.setPrefHeight(200);

        Label leaderTitle = new Label("Top 10 Stations Under Station Holding Capacity Stress");
        leaderTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1e3a8a;");

        initStressTable();
        VBox.setVgrow(stressTable, Priority.ALWAYS);
        leaderBox.getChildren().addAll(leaderTitle, stressTable);

        root.getChildren().addAll(kpiRow, midRow, leaderBox);
        return root;
    }

    private void initStressTable() {
        stressTable = new TableView<>(stressList);
        stressTable.getStyleClass().add("results-table");

        TableColumn<Station, String> codeCol = new TableColumn<>("Station");
        codeCol.setPrefWidth(80);
        codeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCode()));

        TableColumn<Station, String> nameCol = new TableColumn<>("Name");
        nameCol.setPrefWidth(220);
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<Station, String> zoneCol = new TableColumn<>("Zone");
        zoneCol.setPrefWidth(70);
        zoneCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getZone()));

        TableColumn<Station, String> footCol = new TableColumn<>("Daily Footfall");
        footCol.setPrefWidth(120);
        footCol.setCellValueFactory(data -> {
            FootfallSnapshot snap = analyticsService.getSnapshot(data.getValue().getCode());
            return new SimpleStringProperty(snap != null ? String.format("%,d", snap.getTotalFootfall()) : "--");
        });

        TableColumn<Station, String> capCol = new TableColumn<>("Holding Capacity");
        capCol.setPrefWidth(120);
        capCol.setCellValueFactory(data -> new SimpleStringProperty(String.format("%,d", data.getValue().getHoldingCapacity())));

        TableColumn<Station, String> stressCol = new TableColumn<>("Stress (%)");
        stressCol.setPrefWidth(100);
        stressCol.setCellValueFactory(data -> {
            FootfallSnapshot snap = analyticsService.getSnapshot(data.getValue().getCode());
            return new SimpleStringProperty(snap != null ? String.format("%.1f%%", snap.getCapacityUtilizationPercent()) : "--");
        });

        TableColumn<Station, String> statusCol = new TableColumn<>("Status");
        statusCol.setPrefWidth(130);
        statusCol.setCellValueFactory(data -> {
            FootfallSnapshot snap = analyticsService.getSnapshot(data.getValue().getCode());
            return new SimpleStringProperty(snap != null ? snap.getCongestionLevel().getLabel() : "Normal");
        });
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(status);
                    badge.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 2 8 2 8; -fx-background-radius: 10px;");
                    if (status.contains("Crush")) badge.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-padding: 2 8 2 8; -fx-background-radius: 10px;");
                    else if (status.contains("High")) badge.setStyle("-fx-background-color: #ffedd5; -fx-text-fill: #c2410c; -fx-font-weight: bold; -fx-padding: 2 8 2 8; -fx-background-radius: 10px;");
                    else if (status.contains("Moderate")) badge.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #b45309; -fx-font-weight: bold; -fx-padding: 2 8 2 8; -fx-background-radius: 10px;");
                    else badge.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #15803d; -fx-font-weight: bold; -fx-padding: 2 8 2 8; -fx-background-radius: 10px;");
                    setGraphic(badge);
                }
            }
        });

        stressTable.getColumns().addAll(codeCol, nameCol, zoneCol, footCol, capCol, stressCol, statusCol);
    }

    private VBox createExplorerTab() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(12));

        // Filter Bar
        HBox filterBar = new HBox(12);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.getStyleClass().add("card-container");

        explorerSearchField = new TextField();
        explorerSearchField.setPromptText("Search Station Code, Name, Division, or State...");
        explorerSearchField.setPrefWidth(260);
        explorerSearchField.textProperty().addListener((obs, ov, nv) -> applyExplorerFilters());

        explorerZoneCombo = new ComboBox<>();
        explorerZoneCombo.getItems().addAll("ALL ZONES", "NR", "WR", "CR", "ER", "SR", "SCR", "SWR", "ECR", "NCR", "NER", "SER", "ECoR", "WCR", "NWR", "NFR", "SECR");
        explorerZoneCombo.setValue("ALL ZONES");
        explorerZoneCombo.setOnAction(e -> applyExplorerFilters());

        explorerCongestionCombo = new ComboBox<>();
        explorerCongestionCombo.getItems().addAll("ALL LEVELS", "CRITICAL", "HIGH", "MODERATE", "NORMAL");
        explorerCongestionCombo.setValue("ALL LEVELS");
        explorerCongestionCombo.setOnAction(e -> applyExplorerFilters());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        filterBar.getChildren().addAll(new Label("Filter:"), explorerSearchField, explorerZoneCombo, explorerCongestionCombo);

        // Split: Explorer Table (Left) & Station Inspector with Diurnal Area Chart (Right)
        SplitPane split = new SplitPane();
        VBox.setVgrow(split, Priority.ALWAYS);

        // Table
        initExplorerTable();
        VBox tableBox = new VBox(explorerTable);
        VBox.setVgrow(explorerTable, Priority.ALWAYS);

        // Inspector Drawer
        VBox inspectorBox = new VBox(10);
        inspectorBox.getStyleClass().add("card-container");
        inspectorBox.setPadding(new Insets(14));
        inspectorBox.setPrefWidth(420);

        HBox inspHeader = new HBox(10);
        inspHeader.setAlignment(Pos.CENTER_LEFT);
        inspectorStationName = new Label("Select Station");
        inspectorStationName.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        inspectorStressBadge = new Label("NORMAL");
        inspectorStressBadge.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #15803d; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 12px;");
        inspHeader.getChildren().addAll(inspectorStationName, inspectorStressBadge);

        HBox inspMetrics = new HBox(16);
        inspectorCapacityLabel = new Label("Capacity: 0");
        inspectorCapacityLabel.setStyle("-fx-text-fill: #475569;");
        inspectorFootfallLabel = new Label("Footfall: 0");
        inspectorFootfallLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e3a8a;");
        inspMetrics.getChildren().addAll(inspectorCapacityLabel, inspectorFootfallLabel);

        // 24-Hour Diurnal Area Chart
        CategoryAxis hourAxis = new CategoryAxis();
        hourAxis.setLabel("Hour of Day (00:00 - 23:00)");
        NumberAxis paxAxis = new NumberAxis();
        paxAxis.setLabel("Pax / Hour");

        diurnalAreaChart = new AreaChart<>(hourAxis, paxAxis);
        diurnalAreaChart.setTitle("24-Hour Passenger Traffic Diurnal Curve");
        diurnalAreaChart.setAnimated(false);
        diurnalAreaChart.setLegendVisible(false);
        diurnalSeries = new XYChart.Series<>();
        diurnalAreaChart.getData().add(diurnalSeries);
        VBox.setVgrow(diurnalAreaChart, Priority.ALWAYS);

        // Train Manifests at Station
        Label manTitle = new Label("Arriving Train Manifests & Platform Loading:");
        manTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: #334155;");

        manifestListView = new ListView<>(manifestList);
        manifestListView.setPrefHeight(120);

        inspectorBox.getChildren().addAll(inspHeader, inspMetrics, diurnalAreaChart, manTitle, manifestListView);

        split.getItems().addAll(tableBox, inspectorBox);
        split.setDividerPositions(0.55);

        root.getChildren().addAll(filterBar, split);
        return root;
    }

    private void initExplorerTable() {
        explorerTable = new TableView<>(explorerList);
        explorerTable.getStyleClass().add("results-table");

        TableColumn<Station, String> codeCol = new TableColumn<>("Code");
        codeCol.setPrefWidth(70);
        codeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCode()));

        TableColumn<Station, String> nameCol = new TableColumn<>("Station Name");
        nameCol.setPrefWidth(190);
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<Station, String> zoneCol = new TableColumn<>("Zone");
        zoneCol.setPrefWidth(65);
        zoneCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getZone()));

        TableColumn<Station, String> catCol = new TableColumn<>("Category");
        catCol.setPrefWidth(75);
        catCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory()));

        TableColumn<Station, String> footCol = new TableColumn<>("Daily Footfall");
        footCol.setPrefWidth(100);
        footCol.setCellValueFactory(data -> {
            FootfallSnapshot snap = analyticsService.getSnapshot(data.getValue().getCode());
            return new SimpleStringProperty(snap != null ? String.format("%,d", snap.getTotalFootfall()) : "--");
        });

        TableColumn<Station, String> utilCol = new TableColumn<>("Capacity Utilization");
        utilCol.setPrefWidth(120);
        utilCol.setCellValueFactory(data -> {
            FootfallSnapshot snap = analyticsService.getSnapshot(data.getValue().getCode());
            return new SimpleStringProperty(snap != null ? String.format("%.1f%%", snap.getCapacityUtilizationPercent()) : "--");
        });

        explorerTable.getColumns().addAll(codeCol, nameCol, zoneCol, catCol, footCol, utilCol);

        explorerTable.getSelectionModel().selectedItemProperty().addListener((obs, ov, selected) -> {
            if (selected != null) {
                inspectStation(selected);
            }
        });
    }

    private void inspectStation(Station st) {
        if (st == null) return;
        inspectorStationName.setText(st.getName() + " (" + st.getCode() + ")");
        inspectorCapacityLabel.setText(String.format("Holding Capacity: %,d pax", st.getHoldingCapacity()));

        FootfallSnapshot snap = analyticsService.getSnapshot(st.getCode());
        if (snap != null) {
            inspectorFootfallLabel.setText(String.format("Footfall: %,d pax", snap.getTotalFootfall()));
            inspectorStressBadge.setText(snap.getCongestionLevel().getLabel());
            inspectorStressBadge.setStyle("-fx-background-color: " + snap.getCongestionLevel().getColorHex() + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 12px;");

            // Diurnal Curve
            diurnalSeries.getData().clear();
            double[] hourly = AppContext.getInstance().getFootfallIngestionService().getDiurnalCurve(snap.getTotalFootfall());
            for (int h = 0; h < 24; h++) {
                String hourLabel = String.format("%02d:00", h);
                diurnalSeries.getData().add(new XYChart.Data<>(hourLabel, (int) hourly[h]));
            }

            // Manifests
            manifestList.clear();
            List<PassengerManifest> manifests = AppContext.getInstance().getFootfallIngestionService().generateSampleManifests(st.getCode());
            for (PassengerManifest m : manifests) {
                manifestList.add(String.format("%s %s (Arr %s): +%d boarders | -%d alighters",
                        m.getTrainNumber(), m.getTrainName(), m.getArrivalTime(), m.getBoardingPassengers(), m.getAlightingPassengers()));
            }
        }
    }

    public void selectStationInExplorer(String code) {
        if (code == null) return;
        Station st = repository.getStation(code);
        if (st != null) {
            explorerTable.getSelectionModel().select(st);
            inspectStation(st);
        }
    }

    private VBox createSimulationTab() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(12));

        // Rush Scenario Selector Card
        VBox scenarioCard = new VBox(10);
        scenarioCard.getStyleClass().add("card-container");

        Label cardTitle = new Label("Rush Scenario Modeling & Instant Surge Injector");
        cardTitle.getStyleClass().add("card-title");

        HBox scenarioRow = new HBox(12);
        scenarioRow.setAlignment(Pos.CENTER_LEFT);

        scenarioCombo = new ComboBox<>();
        scenarioCombo.getItems().addAll("Standard Weekday", "Weekend Travel Peak (+15%)", "Chhath Puja / Diwali Rush (+45%)", "Monsoon Delay Congestion (+25%)");
        scenarioCombo.setValue("Standard Weekday");
        scenarioCombo.setPrefWidth(260);

        Button applyScenarioBtn = new Button("⚡ Apply Scenario");
        applyScenarioBtn.getStyleClass().add("button-primary");
        applyScenarioBtn.setOnAction(e -> {
            String scen = scenarioCombo.getValue();
            double mult = switch (scen) {
                case "Weekend Travel Peak (+15%)" -> 1.15;
                case "Chhath Puja / Diwali Rush (+45%)" -> 1.45;
                case "Monsoon Delay Congestion (+25%)" -> 1.25;
                default -> 1.0;
            };
            analyticsService.applyScenario(scen, mult);
        });

        // Instant Crowd Surge Injector
        Label surgeTitle = new Label("Crowd Surge Injector:");
        surgeTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #dc2626;");

        Button surge30Btn = new Button("💥 +30% Surge at NDLS");
        surge30Btn.getStyleClass().add("button-secondary");
        surge30Btn.setOnAction(e -> analyticsService.injectCrowdSurge("NDLS", 0.30));

        Button surge50Btn = new Button("🚨 +50% Surge at CNB");
        surge50Btn.getStyleClass().add("button-secondary");
        surge50Btn.setOnAction(e -> analyticsService.injectCrowdSurge("CNB", 0.50));

        scenarioRow.getChildren().addAll(scenarioCombo, applyScenarioBtn, surgeTitle, surge30Btn, surge50Btn);
        scenarioCard.getChildren().addAll(cardTitle, scenarioRow);

        // Live Transaction Stream Ticker
        VBox tickerCard = new VBox(8);
        tickerCard.getStyleClass().add("card-container");
        VBox.setVgrow(tickerCard, Priority.ALWAYS);

        Label tickerTitle = new Label("Live Real-Time Ticketing Telemetry Stream (UTS & PRS transactions):");
        tickerTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1e3a8a;");

        liveTickerListView = new ListView<>(liveTickerList);
        VBox.setVgrow(liveTickerListView, Priority.ALWAYS);
        liveTickerListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 11px;");
                }
            }
        });

        tickerCard.getChildren().addAll(tickerTitle, liveTickerListView);

        root.getChildren().addAll(scenarioCard, tickerCard);
        return root;
    }

    private void startTelemetryTicker() {
        liveTickerAnimation = new Timeline(new KeyFrame(Duration.millis(800), e -> {
            List<Station> stations = repository.getAllStations();
            if (stations.isEmpty()) return;
            Station st = stations.get((int) (Math.random() * stations.size()));
            TicketRecord tx = AppContext.getInstance().getFootfallIngestionService().generateRandomTicket(st.getCode());

            String msg = String.format("⚡ [%s] %-18s | %-4s (%-18s) | PNR: %s | %d Pax [%-6s] | ₹%.2f",
                    tx.getTimestamp().toLocalTime().toString().substring(0, 8),
                    tx.getTicketType().getDisplayName(),
                    st.getCode(), st.getName(),
                    tx.getPnrNumber(),
                    tx.getPassengerCount(),
                    tx.getPassengerClass().getCode(),
                    tx.getFareAmount());

            liveTickerList.add(0, msg);
            if (liveTickerList.size() > 40) {
                liveTickerList.remove(liveTickerList.size() - 1);
            }
        }));
        liveTickerAnimation.setCycleCount(Animation.INDEFINITE);
        liveTickerAnimation.play();
    }

    private VBox createAlertsTab() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(12));

        Label title = new Label("Real-Time Capacity Stress Alarms & Standard Operating Procedures (SOPs)");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #b91c1c;");

        alertsTable = new TableView<>(alertsList);
        alertsTable.getStyleClass().add("results-table");
        VBox.setVgrow(alertsTable, Priority.ALWAYS);

        TableColumn<CongestionAlert, String> idCol = new TableColumn<>("Alert ID");
        idCol.setPrefWidth(90);
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAlertId()));

        TableColumn<CongestionAlert, String> stnCol = new TableColumn<>("Station");
        stnCol.setPrefWidth(140);
        stnCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStationName() + " (" + data.getValue().getStationCode() + ")"));

        TableColumn<CongestionAlert, String> sevCol = new TableColumn<>("Severity");
        sevCol.setPrefWidth(110);
        sevCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSeverity().getLabel()));
        sevCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(val);
                    badge.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 8 3 8; -fx-background-radius: 10px;");
                    if (val.contains("Crush")) badge.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 10px;");
                    else badge.setStyle("-fx-background-color: #ffedd5; -fx-text-fill: #c2410c; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 10px;");
                    setGraphic(badge);
                }
            }
        });

        TableColumn<CongestionAlert, String> descCol = new TableColumn<>("Alarm Condition & Density");
        descCol.setPrefWidth(280);
        descCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription()));

        TableColumn<CongestionAlert, String> sopCol = new TableColumn<>("Actionable SOP / DRM Instructions");
        sopCol.setPrefWidth(350);
        sopCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRecommendedAction()));

        alertsTable.getColumns().addAll(idCol, stnCol, sevCol, descCol, sopCol);

        root.getChildren().addAll(title, alertsTable);
        return root;
    }

    private void refreshData() {
        // KPIs
        kpiTotalFootfall.setText(String.format("%,d", analyticsService.getNetworkTotalFootfall()));
        kpiUtsCommuters.setText(String.format("%,d", analyticsService.getNetworkUtsDaily()));
        kpiPrsReserved.setText(String.format("%,d", analyticsService.getNetworkPrsTotal()));
        kpiPlatformPasses.setText(String.format("%,d", analyticsService.getNetworkPlatformVisitors()));

        Station busiest = analyticsService.getBusiestStation();
        if (busiest != null) {
            kpiBusiestHub.setText(busiest.getCode());
        }

        // Zone Bar Chart
        zoneBarChart.getData().clear();
        XYChart.Series<String, Number> zoneSeries = new XYChart.Series<>();
        Map<String, Integer> zoneTotals = analyticsService.getZoneWiseFootfall();
        for (Map.Entry<String, Integer> entry : zoneTotals.entrySet()) {
            zoneSeries.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        zoneBarChart.getData().add(zoneSeries);

        // Ticket Breakdown Pie Chart
        ticketPieChart.getData().clear();
        ticketPieChart.getData().addAll(
                new PieChart.Data("UTS Daily", analyticsService.getNetworkUtsDaily()),
                new PieChart.Data("UTS Season", analyticsService.getNetworkTotalFootfall() * 0.20),
                new PieChart.Data("PRS Reserved", analyticsService.getNetworkPrsTotal()),
                new PieChart.Data("Platform Passes", analyticsService.getNetworkPlatformVisitors())
        );

        // Top 10 stress list
        stressList.setAll(analyticsService.getTopStressStations(10));

        // Explorer
        applyExplorerFilters();

        // Alerts
        alertsList.setAll(analyticsService.getActiveAlerts());
    }

    private void applyExplorerFilters() {
        String query = explorerSearchField.getText() != null ? explorerSearchField.getText().trim().toUpperCase() : "";
        String zone = explorerZoneCombo.getValue() != null ? explorerZoneCombo.getValue() : "ALL ZONES";
        String level = explorerCongestionCombo.getValue() != null ? explorerCongestionCombo.getValue() : "ALL LEVELS";

        List<Station> filtered = repository.getAllStations().stream()
                .filter(s -> {
                    if (query.isEmpty()) return true;
                    return s.getCode().contains(query) || s.getName().toUpperCase().contains(query)
                            || s.getDivision().toUpperCase().contains(query) || s.getState().toUpperCase().contains(query);
                })
                .filter(s -> {
                    if (zone.equalsIgnoreCase("ALL ZONES")) return true;
                    return s.getZone().equalsIgnoreCase(zone);
                })
                .filter(s -> {
                    if (level.equalsIgnoreCase("ALL LEVELS")) return true;
                    FootfallSnapshot snap = analyticsService.getSnapshot(s.getCode());
                    return snap != null && snap.getCongestionLevel().name().equalsIgnoreCase(level);
                })
                .collect(Collectors.toList());

        explorerList.setAll(filtered);
        if (!explorerList.isEmpty() && explorerTable.getSelectionModel().getSelectedItem() == null) {
            explorerTable.getSelectionModel().select(0);
        }
    }

    private VBox createKpiCard(String title, Label valLabel, String subText, String accentColor) {
        VBox card = new VBox(4);
        card.getStyleClass().add("card-container");
        card.setStyle("-fx-border-color: " + accentColor + " transparent transparent transparent; -fx-border-width: 4 0 0 0;");
        HBox.setHgrow(card, Priority.ALWAYS);

        Label t = new Label(title);
        t.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #64748b;");

        valLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label sub = new Label(subText);
        sub.setStyle("-fx-font-size: 10px; -fx-text-fill: #475569;");

        card.getChildren().addAll(t, valLabel, sub);
        return card;
    }

    private void copyCrisBriefing() {
        String briefing = analyticsService.generateCrisDailyBriefing();
        ClipboardContent content = new ClipboardContent();
        content.putString(briefing);
        Clipboard.getSystemClipboard().setContent(content);

        Alert alert = new Alert(Alert.AlertType.INFORMATION, "CRIS Daily Operations Briefing copied to clipboard!", ButtonType.OK);
        alert.show();
    }

    private void exportFootfallCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Network Footfall Telemetry CSV");
        chooser.setInitialFileName("ir_network_footfall_telemetry.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV File (*.csv)", "*.csv"));

        File file = chooser.showSaveDialog(getScene().getWindow());
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(file, StandardCharsets.UTF_8)) {
                writer.println("Station Code,Station Name,Zone,Category,Platforms,Holding Capacity,UTS Daily,UTS Season,PRS Boarding,PRS Deboarding,Platform Passes,Interchange,Total Footfall,Stress (%),Congestion Status");
                for (Station s : repository.getAllStations()) {
                    FootfallSnapshot snap = analyticsService.getSnapshot(s.getCode());
                    if (snap != null) {
                        writer.printf("%s,\"%s\",%s,%s,%d,%d,%d,%d,%d,%d,%d,%d,%d,%.1f,%s%n",
                                s.getCode(), s.getName().replace("\"", "\"\""), s.getZone(), s.getCategory(),
                                s.getPlatformCount(), snap.getHoldingCapacity(),
                                snap.getUtsDailyBoarding(), snap.getUtsSeasonBoarding(),
                                snap.getPrsBoarding(), snap.getPrsDeboarding(),
                                snap.getPlatformVisitors(), snap.getInterchangeTransit(),
                                snap.getTotalFootfall(), snap.getCapacityUtilizationPercent(),
                                snap.getCongestionLevel().getLabel());
                    }
                }
            } catch (Exception e) {
                System.err.println("Error saving Footfall CSV: " + e.getMessage());
            }
        }
    }
}
