package com.railways.superapp.ui.modules;

import com.railways.superapp.core.AppContext;
import com.railways.superapp.model.*;
import com.railways.superapp.service.boarding.*;
import com.railways.superapp.service.export.CsvReportExporter;
import com.railways.superapp.service.export.JsonReportExporter;
import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Module 3: Commercial Stoppage Boarding, Deboarding, and Coach Load Telemetry.
 */
public class TrainBoardingModule extends VBox {

    private final TrainBoardingService boardingService;
    private final CompositeChartProvider defaultProvider = new CompositeChartProvider();
    private final LocalFileChartProvider localFileProvider = new LocalFileChartProvider();

    private ComboBox<String> trainCombo;
    private TextField boardingStationField;
    private DatePicker datePicker;
    private ComboBox<String> providerCombo;
    private Button analyzeBtn;
    private Button openJsonBtn;
    private ProgressBar progressBar;
    private Label statusLabel;

    // KPI Card Labels
    private Label kpiTrainVal;
    private Label kpiTrainSub;
    private Label kpiChartVal;
    private Label kpiChartSub;
    private Label kpiBoardingVal;
    private Label kpiBoardingSub;
    private Label kpiPeakVal;
    private Label kpiPeakSub;

    // Tables & Chart
    private TableView<StationBoardingSummary> stoppagesTable;
    private final ObservableList<StationBoardingSummary> stoppagesList = FXCollections.observableArrayList();

    private TableView<CoachComposition> coachesTable;
    private final ObservableList<CoachComposition> coachesList = FXCollections.observableArrayList();

    private LineChart<String, Number> occupancyChart;
    private XYChart.Series<String, Number> occupancySeries;
    private XYChart.Series<String, Number> boardingSeries;
    private XYChart.Series<String, Number> vacancySeries;

    private TrainBoardingReport currentReport;

    public TrainBoardingModule() {
        this.boardingService = AppContext.getInstance().getBoardingService();

        setSpacing(14);
        setPadding(new Insets(18));
        getStyleClass().add("content-tab");

        initUI();

        // Listen for jump requests from other modules
        AppContext.getInstance().getNavigationCoordinator().setOnBoardingTrainRequested(this::setTrainNumberAndAnalyze);

        // Run initial analysis on Gomti Express (12419)
        setTrainNumberAndAnalyze("12419");
    }

    private void initUI() {
        // 1. Control Card
        VBox controlCard = new VBox(10);
        controlCard.getStyleClass().add("card-container");

        Label cardTitle = new Label("Reservation Chart Boarding & Stoppage Monitor");
        cardTitle.getStyleClass().add("card-title");

        HBox controlRow = new HBox(12);
        controlRow.setAlignment(Pos.CENTER_LEFT);

        // Train Selector
        VBox trainBox = new VBox(4);
        Label trainLbl = new Label("Train Number");
        trainLbl.getStyleClass().add("input-label");
        trainCombo = new ComboBox<>();
        trainCombo.setEditable(true);
        trainCombo.getItems().addAll("12419 Gomti Express", "12952 Tejas Rajdhani", "12301 Howrah Rajdhani", "12009 Shatabdi Express", "12626 Kerala Express");
        trainCombo.setValue("12419 Gomti Express");
        trainCombo.setPrefWidth(200);
        trainBox.getChildren().addAll(trainLbl, trainCombo);

        // Boarding Station
        VBox stnBox = new VBox(4);
        Label stnLbl = new Label("Boarding Halt");
        stnLbl.getStyleClass().add("input-label");
        boardingStationField = new TextField("");
        boardingStationField.setPromptText("Origin if empty");
        boardingStationField.setPrefWidth(120);
        stnBox.getChildren().addAll(stnLbl, boardingStationField);

        // Date Picker
        VBox dateBox = new VBox(4);
        Label dateLbl = new Label("Travel Date");
        dateLbl.getStyleClass().add("input-label");
        datePicker = new DatePicker(LocalDate.now());
        datePicker.setPrefWidth(140);
        dateBox.getChildren().addAll(dateLbl, datePicker);

        // Provider Selector
        VBox provBox = new VBox(4);
        Label provLbl = new Label("Data Source");
        provLbl.getStyleClass().add("input-label");
        providerCombo = new ComboBox<>();
        providerCombo.getItems().addAll("Auto Failover", "IRCTC Online Charts Live", "ChartMitra Live", "Offline Simulated Mode");
        providerCombo.setValue("Auto Failover");
        providerCombo.setPrefWidth(180);
        provBox.getChildren().addAll(provLbl, providerCombo);

        // Action Buttons
        analyzeBtn = new Button("⚡ Analyze Boarding");
        analyzeBtn.getStyleClass().addAll("button-primary");
        analyzeBtn.setOnAction(e -> executeAnalysis());
        VBox analyzeBox = new VBox(4, new Label(" "), analyzeBtn);

        openJsonBtn = new Button("📂 Open JSON...");
        openJsonBtn.getStyleClass().addAll("button-secondary");
        openJsonBtn.setOnAction(e -> openLocalJsonFile());
        VBox jsonBox = new VBox(4, new Label(" "), openJsonBtn);

        controlRow.getChildren().addAll(trainBox, stnBox, dateBox, provBox, analyzeBox, jsonBox);

        // Progress bar row
        HBox progressRow = new HBox(12);
        progressRow.setAlignment(Pos.CENTER_LEFT);
        progressBar = new ProgressBar(0);
        progressBar.setVisible(false);
        progressBar.setPrefWidth(160);
        statusLabel = new Label("Ready to analyze reservation charts.");
        statusLabel.setStyle("-fx-text-fill: #64748b; -fx-font-size: 11px;");
        progressRow.getChildren().addAll(progressBar, statusLabel);

        controlCard.getChildren().addAll(cardTitle, controlRow, progressRow);

        // 2. Real-Time KPI Cards Row
        HBox kpiRow = new HBox(12);
        kpiRow.setAlignment(Pos.CENTER);

        VBox kpi1 = createKpiCard("TRAIN & ROUTE", kpiTrainVal = new Label("12419 Gomti Express"), kpiTrainSub = new Label("LKO ➔ NDLS"), "#2563eb");
        VBox kpi2 = createKpiCard("CHART STATUS", kpiChartVal = new Label("CHART_PREPARED"), kpiChartSub = new Label("Auto Failover"), "#16a34a");
        VBox kpi3 = createKpiCard("TOTAL BOARDING / CAPACITY", kpiBoardingVal = new Label("0 / 0"), kpiBoardingSub = new Label("0% Rake Occupancy"), "#8b5cf6");
        VBox kpi4 = createKpiCard("PEAK LOAD STOPPAGE", kpiPeakVal = new Label("CNB"), kpiPeakSub = new Label("Peak: 0 pax"), "#f97316");

        kpiRow.getChildren().addAll(kpi1, kpi2, kpi3, kpi4);

        // 3. Main Analytical Tabs
        TabPane subTabs = new TabPane();
        subTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(subTabs, Priority.ALWAYS);

        // Tab A: Stoppages Table
        initStoppagesTable();
        Tab stoppagesTab = new Tab("📋 Commercial Stoppages Table", stoppagesTable);

        // Tab B: Occupancy Chart
        initOccupancyChart();
        VBox chartBox = new VBox(occupancyChart);
        chartBox.setPadding(new Insets(10));
        VBox.setVgrow(chartBox, Priority.ALWAYS);
        Tab chartTab = new Tab("📈 Route Occupancy Curve & Spikes", chartBox);

        // Tab C: Coach Breakdown
        initCoachesTable();
        Tab coachesTab = new Tab("💺 Coach Composition Breakdown", coachesTable);

        subTabs.getTabs().addAll(stoppagesTab, chartTab, coachesTab);

        // 4. Export Footer Bar
        HBox exportBar = new HBox(12);
        exportBar.setAlignment(Pos.CENTER_RIGHT);

        Button exportCsvBtn = new Button("📥 Export Stoppages CSV");
        exportCsvBtn.getStyleClass().add("button-secondary");
        exportCsvBtn.setOnAction(e -> exportCsv());

        Button exportJsonBtn = new Button("💾 Export Full JSON Report");
        exportJsonBtn.getStyleClass().add("button-secondary");
        exportJsonBtn.setOnAction(e -> exportJson());

        exportBar.getChildren().addAll(exportCsvBtn, exportJsonBtn);

        getChildren().addAll(controlCard, kpiRow, subTabs, exportBar);
    }

    private VBox createKpiCard(String title, Label valLabel, Label subLabel, String accentColor) {
        VBox card = new VBox(4);
        card.getStyleClass().add("card-container");
        card.setStyle("-fx-border-color: " + accentColor + " transparent transparent transparent; -fx-border-width: 4 0 0 0;");
        HBox.setHgrow(card, Priority.ALWAYS);

        Label t = new Label(title);
        t.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");

        valLabel.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        subLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569;");

        card.getChildren().addAll(t, valLabel, subLabel);
        return card;
    }

    private void initStoppagesTable() {
        stoppagesTable = new TableView<>(stoppagesList);
        stoppagesTable.getStyleClass().add("results-table");

        TableColumn<StationBoardingSummary, Integer> haltCol = new TableColumn<>("#");
        haltCol.setPrefWidth(45);
        haltCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getHaltOrder()).asObject());

        TableColumn<StationBoardingSummary, String> codeCol = new TableColumn<>("Station");
        codeCol.setPrefWidth(90);
        codeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStation().getCode()));
        codeCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String code, boolean empty) {
                super.updateItem(code, empty);
                if (empty || code == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Hyperlink link = new Hyperlink(code);
                    link.setStyle("-fx-font-weight: bold; -fx-text-fill: #2563eb;");
                    link.setOnAction(e -> AppContext.getInstance().getNavigationCoordinator().jumpToStationDirectory(code));
                    setGraphic(link);
                }
            }
        });

        TableColumn<StationBoardingSummary, String> nameCol = new TableColumn<>("Station Name");
        nameCol.setPrefWidth(180);
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStation().getName()));

        TableColumn<StationBoardingSummary, Integer> boardCol = new TableColumn<>("Boarding (+)");
        boardCol.setPrefWidth(100);
        boardCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getBoardingCount()).asObject());
        boardCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(val > 0 ? "+" + val : String.valueOf(val));
                    setStyle(val > 0 ? "-fx-text-fill: #16a34a; -fx-font-weight: bold;" : "-fx-text-fill: #64748b;");
                }
            }
        });

        TableColumn<StationBoardingSummary, Integer> deboardCol = new TableColumn<>("Deboarding (-)");
        deboardCol.setPrefWidth(100);
        deboardCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getDeboardingCount()).asObject());
        deboardCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(val > 0 ? "-" + val : String.valueOf(val));
                    setStyle(val > 0 ? "-fx-text-fill: #dc2626; -fx-font-weight: bold;" : "-fx-text-fill: #64748b;");
                }
            }
        });

        TableColumn<StationBoardingSummary, Integer> netCol = new TableColumn<>("Net Change");
        netCol.setPrefWidth(90);
        netCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getNetChange()).asObject());
        netCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(val > 0 ? "+" + val : String.valueOf(val));
                    setStyle(val > 0 ? "-fx-text-fill: #16a34a; -fx-font-weight: bold;" :
                             val < 0 ? "-fx-text-fill: #ea580c; -fx-font-weight: bold;" : "-fx-text-fill: #64748b;");
                }
            }
        });

        TableColumn<StationBoardingSummary, String> occCol = new TableColumn<>("Onboard Occupancy");
        occCol.setPrefWidth(140);
        occCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getOnboardOccupancy() + " pax (" + String.format("%.1f%%", data.getValue().getOccupancyPercent()) + ")"
        ));

        TableColumn<StationBoardingSummary, Integer> vacCol = new TableColumn<>("Vacant Berths");
        vacCol.setPrefWidth(100);
        vacCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getVacantBerths()).asObject());

        stoppagesTable.getColumns().addAll(haltCol, codeCol, nameCol, boardCol, deboardCol, netCol, occCol, vacCol);
    }

    private void initOccupancyChart() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Commercial Stoppages");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Passengers / Berths");

        occupancyChart = new LineChart<>(xAxis, yAxis);
        occupancyChart.setTitle("Route Passenger Occupancy Curve & Stoppage Boarding Spikes");
        occupancyChart.setAnimated(false);

        occupancySeries = new XYChart.Series<>();
        occupancySeries.setName("Onboard Occupancy");

        boardingSeries = new XYChart.Series<>();
        boardingSeries.setName("Boarding Spikes (+)");

        vacancySeries = new XYChart.Series<>();
        vacancySeries.setName("Vacant Berths");

        occupancyChart.getData().addAll(occupancySeries, boardingSeries, vacancySeries);
    }

    private void initCoachesTable() {
        coachesTable = new TableView<>(coachesList);
        coachesTable.getStyleClass().add("results-table");

        TableColumn<CoachComposition, Integer> posCol = new TableColumn<>("Pos");
        posCol.setPrefWidth(50);
        posCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getPosition()).asObject());

        TableColumn<CoachComposition, String> idCol = new TableColumn<>("Coach ID");
        idCol.setPrefWidth(80);
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCoachId()));

        TableColumn<CoachComposition, String> typeCol = new TableColumn<>("Coach Type");
        typeCol.setPrefWidth(140);
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCoachType().getDescription()));

        TableColumn<CoachComposition, Integer> capCol = new TableColumn<>("Total Capacity");
        capCol.setPrefWidth(100);
        capCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getTotalBerths()).asObject());

        TableColumn<CoachComposition, Integer> bookCol = new TableColumn<>("Booked Berths");
        bookCol.setPrefWidth(100);
        bookCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getBookedCount()).asObject());

        TableColumn<CoachComposition, Integer> vacCol = new TableColumn<>("Vacant Berths");
        vacCol.setPrefWidth(100);
        vacCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getVacantCount()).asObject());

        TableColumn<CoachComposition, Double> occCol = new TableColumn<>("Occupancy (%)");
        occCol.setPrefWidth(110);
        occCol.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getOccupancyPercent()).asObject());
        occCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) {
                    setText(null);
                } else {
                    setText(String.format("%.1f%%", val));
                }
            }
        });

        coachesTable.getColumns().addAll(posCol, idCol, typeCol, capCol, bookCol, vacCol, occCol);
    }

    public void setTrainNumberAndAnalyze(String trainNumber) {
        if (trainNumber == null) return;
        String clean = trainNumber.split(" ")[0].trim();
        trainCombo.setValue(clean);
        executeAnalysis();
    }

    private void executeAnalysis() {
        String input = trainCombo.getValue();
        if (input == null || input.isBlank()) return;
        String trainNo = input.split(" ")[0].trim();
        String boardingStn = boardingStationField.getText().trim();
        LocalDate date = datePicker.getValue() != null ? datePicker.getValue() : LocalDate.now();

        progressBar.setVisible(true);
        statusLabel.setText("Fetching reservation chart data for Train " + trainNo + "...");

        Task<TrainBoardingReport> task = new Task<>() {
            @Override
            protected TrainBoardingReport call() throws Exception {
                ChartDataProvider provider = defaultProvider;
                TrainSchedule schedule = provider.fetchSchedule(trainNo, date, boardingStn);
                List<CoachComposition> coaches = provider.fetchCoachComposition(trainNo, date, boardingStn);
                String chartStatus = provider.getChartStatus(trainNo, date, boardingStn);
                return boardingService.analyze(schedule, date, coaches, chartStatus, provider.getProviderName());
            }
        };

        task.setOnSucceeded(e -> {
            progressBar.setVisible(false);
            statusLabel.setText("Analysis completed successfully.");
            currentReport = task.getValue();
            populateReport(currentReport);
        });

        task.setOnFailed(e -> {
            progressBar.setVisible(false);
            statusLabel.setText("Analysis failed: " + task.getException().getMessage());
        });

        Thread th = new Thread(task);
        th.setDaemon(true);
        th.start();
    }

    private void openLocalJsonFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open Saved IRCTC or ChartMitra JSON File");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files (*.json)", "*.json"));

        File file = chooser.showOpenDialog(getScene().getWindow());
        if (file != null) {
            localFileProvider.setActiveFile(file);
            progressBar.setVisible(true);
            statusLabel.setText("Parsing saved JSON: " + file.getName() + "...");

            Task<TrainBoardingReport> task = new Task<>() {
                @Override
                protected TrainBoardingReport call() throws Exception {
                    String trainNo = trainCombo.getValue() != null ? trainCombo.getValue().split(" ")[0] : "12952";
                    TrainSchedule schedule = localFileProvider.fetchSchedule(trainNo, datePicker.getValue(), "");
                    List<CoachComposition> coaches = localFileProvider.fetchCoachComposition(trainNo, datePicker.getValue(), "");
                    String chartStatus = localFileProvider.getChartStatus(trainNo, datePicker.getValue(), "");
                    return boardingService.analyze(schedule, datePicker.getValue(), coaches, chartStatus, "Local File: " + file.getName());
                }
            };

            task.setOnSucceeded(e -> {
                progressBar.setVisible(false);
                statusLabel.setText("Loaded saved JSON chart: " + file.getName());
                currentReport = task.getValue();
                populateReport(currentReport);
            });

            task.setOnFailed(e -> {
                progressBar.setVisible(false);
                statusLabel.setText("Error reading JSON file: " + task.getException().getMessage());
            });

            Thread th = new Thread(task);
            th.setDaemon(true);
            th.start();
        }
    }

    private void populateReport(TrainBoardingReport report) {
        if (report == null) return;

        // Update KPIs
        kpiTrainVal.setText(report.getTrainNumber() + " " + report.getTrainName());
        kpiTrainSub.setText(report.getSourceStation() + " ➔ " + report.getDestinationStation());

        kpiChartVal.setText(report.getChartStatus());
        kpiChartSub.setText(report.getDataSource());

        double occPct = report.getTotalCapacity() > 0 ? ((double) report.getTotalBoarded() / report.getTotalCapacity()) * 100.0 : 0.0;
        kpiBoardingVal.setText(String.format("%,d / %,d", report.getTotalBoarded(), report.getTotalCapacity()));
        kpiBoardingSub.setText(String.format("%.1f%% Overall Rake Occupancy", occPct));

        StationBoardingSummary peak = report.getPeakOccupancyStation();
        if (peak != null) {
            kpiPeakVal.setText(peak.getStation().getCode() + " (" + peak.getOnboardOccupancy() + " pax)");
            kpiPeakSub.setText(String.format("Peak Load: %.1f%% Capacity", peak.getOccupancyPercent()));
        }

        // Stoppages Table
        stoppagesList.setAll(report.getStationSummaries());

        // Coaches Table
        coachesList.setAll(report.getCoaches());

        // Chart
        occupancySeries.getData().clear();
        boardingSeries.getData().clear();
        vacancySeries.getData().clear();

        for (StationBoardingSummary s : report.getStationSummaries()) {
            String label = s.getStation().getCode();
            occupancySeries.getData().add(new XYChart.Data<>(label, s.getOnboardOccupancy()));
            boardingSeries.getData().add(new XYChart.Data<>(label, s.getBoardingCount()));
            vacancySeries.getData().add(new XYChart.Data<>(label, s.getVacantBerths()));
        }
    }

    private void exportCsv() {
        if (currentReport == null) return;
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Stoppages Boarding Report CSV");
        chooser.setInitialFileName(currentReport.getTrainNumber() + "_boarding_report.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV File (*.csv)", "*.csv"));

        File file = chooser.showSaveDialog(getScene().getWindow());
        if (file != null) {
            try {
                CsvReportExporter.exportBoardingReport(file, currentReport);
            } catch (Exception e) {
                System.err.println("Error saving CSV: " + e.getMessage());
            }
        }
    }

    private void exportJson() {
        if (currentReport == null) return;
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Complete Analysis JSON");
        chooser.setInitialFileName(currentReport.getTrainNumber() + "_boarding_analysis.json");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON File (*.json)", "*.json"));

        File file = chooser.showSaveDialog(getScene().getWindow());
        if (file != null) {
            try {
                JsonReportExporter.exportBoardingReport(file, currentReport);
            } catch (Exception e) {
                System.err.println("Error saving JSON: " + e.getMessage());
            }
        }
    }
}
