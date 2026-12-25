package com.railways.superapp.ui.modules;

import com.railways.superapp.core.AppContext;
import com.railways.superapp.model.Station;
import com.railways.superapp.model.Train;
import com.railways.superapp.model.TrainStop;
import com.railways.superapp.service.export.AsciiTablePrinter;
import com.railways.superapp.service.export.CsvReportExporter;
import com.railways.superapp.service.timetable.TimetableService;
import com.railways.superapp.ui.components.AutoCompleteTextField;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

/**
 * Module 2: Train Route Schedule & Halts Timetable Inspection.
 */
public class TrainScheduleModule extends VBox {

    private final TimetableService timetableService;

    private AutoCompleteTextField<Train> trainSearchField;
    private Label trainHeaderTitle;
    private Label trainTypeBadge;
    private Label routeBannerLabel;
    private Label statsLabel;
    private Label pantryBadge;
    private FlowPane daysFlowPane;
    private FlowPane classesFlowPane;

    private TableView<TrainStop> scheduleTable;
    private final ObservableList<TrainStop> stopsList = FXCollections.observableArrayList();
    private Train currentTrain;

    public TrainScheduleModule() {
        this.timetableService = AppContext.getInstance().getTimetableService();

        setSpacing(16);
        setPadding(new Insets(20));
        getStyleClass().add("content-tab");

        initUI();

        // Listen for jump requests from other modules
        AppContext.getInstance().getNavigationCoordinator().setOnTrainScheduleRequested(this::loadTrain);

        // Load default train: 12419 Gomti Express or 22435 Vande Bharat
        Train def = timetableService.getTrainByNumber("12419");
        if (def == null) def = timetableService.getTrainByNumber("22435");
        if (def != null) loadTrain(def);
    }

    private void initUI() {
        // 1. Search Bar Card
        VBox searchCard = new VBox(10);
        searchCard.getStyleClass().add("card-container");

        Label searchTitle = new Label("Search Train Timetable by Number or Name");
        searchTitle.getStyleClass().add("card-title");

        HBox searchRow = new HBox(12);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        trainSearchField = new AutoCompleteTextField<>();
        trainSearchField.setPromptText("Enter 5-digit number or train name (e.g., 12419 or Gomti or Rajdhani)");
        trainSearchField.setSearchProvider(query -> timetableService.searchTrains(query));
        trainSearchField.setTextConverter(Train::getFullDisplayString);
        trainSearchField.setOnItemSelected(this::loadTrain);
        HBox.setHgrow(trainSearchField, Priority.ALWAYS);

        Button searchBtn = new Button("Load Schedule");
        searchBtn.getStyleClass().addAll("button-primary");
        searchBtn.setOnAction(e -> {
            String text = trainSearchField.getText().trim();
            if (!text.isEmpty()) {
                Train t = timetableService.getTrainByNumber(text);
                if (t != null) loadTrain(t);
                else {
                    List<Train> found = timetableService.searchTrains(text);
                    if (!found.isEmpty()) loadTrain(found.get(0));
                }
            }
        });

        searchRow.getChildren().addAll(trainSearchField, searchBtn);
        searchCard.getChildren().addAll(searchTitle, searchRow);

        // 2. Hero Overview Card
        VBox heroCard = new VBox(12);
        heroCard.getStyleClass().add("card-container");

        HBox heroTopRow = new HBox(16);
        heroTopRow.setAlignment(Pos.CENTER_LEFT);

        trainHeaderTitle = new Label("Train Schedule");
        trainHeaderTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        trainTypeBadge = new Label("Express");
        trainTypeBadge.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 4 10 4 10; -fx-background-radius: 12px;");

        Region heroSpacer = new Region();
        HBox.setHgrow(heroSpacer, Priority.ALWAYS);

        Button jumpBoardingBtn = new Button("📈 Monitor Boarding Load");
        jumpBoardingBtn.getStyleClass().addAll("button-secondary");
        jumpBoardingBtn.setOnAction(e -> {
            if (currentTrain != null) {
                AppContext.getInstance().getNavigationCoordinator().jumpToBoardingMonitor(currentTrain.getTrainNumber());
            }
        });

        Button jumpBerthsBtn = new Button("💺 View Vacant Berths");
        jumpBerthsBtn.getStyleClass().addAll("button-secondary");
        jumpBerthsBtn.setOnAction(e -> {
            if (currentTrain != null) {
                AppContext.getInstance().getNavigationCoordinator().jumpToVacantBerths(currentTrain.getTrainNumber());
            }
        });

        heroTopRow.getChildren().addAll(trainHeaderTitle, trainTypeBadge, heroSpacer, jumpBoardingBtn, jumpBerthsBtn);

        routeBannerLabel = new Label("Origin ────────▶ Destination");
        routeBannerLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1e3a8a;");

        statsLabel = new Label("Distance: 0 km • Duration: 0h • Halts: 0 • Speed: 0 km/h");
        statsLabel.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px;");

        HBox amenitiesRow = new HBox(16);
        amenitiesRow.setAlignment(Pos.CENTER_LEFT);

        pantryBadge = new Label("🍽 Pantry Car Available");
        pantryBadge.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #15803d; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 6px;");

        daysFlowPane = new FlowPane(6, 6);
        classesFlowPane = new FlowPane(6, 6);

        amenitiesRow.getChildren().addAll(pantryBadge, new Label("Days:"), daysFlowPane, new Label("Classes:"), classesFlowPane);

        heroCard.getChildren().addAll(heroTopRow, routeBannerLabel, statsLabel, amenitiesRow);

        // 3. Actions & Schedule Table Header
        HBox tableHeaderBar = new HBox(12);
        tableHeaderBar.setAlignment(Pos.CENTER_LEFT);

        Label tableTitle = new Label("Route Stoppages & Commercial Halts");
        tableTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        Region tableSpacer = new Region();
        HBox.setHgrow(tableSpacer, Priority.ALWAYS);

        Button exportCsvBtn = new Button("📥 Export Schedule CSV");
        exportCsvBtn.getStyleClass().add("button-secondary");
        exportCsvBtn.setOnAction(e -> exportScheduleCsv());

        Button copyAsciiBtn = new Button("📋 Copy Timetable");
        copyAsciiBtn.getStyleClass().add("button-secondary");
        copyAsciiBtn.setOnAction(e -> copyTimetableToClipboard());

        tableHeaderBar.getChildren().addAll(tableTitle, tableSpacer, exportCsvBtn, copyAsciiBtn);

        // 4. Stoppages Table
        initTable();
        VBox.setVgrow(scheduleTable, Priority.ALWAYS);

        getChildren().addAll(searchCard, heroCard, tableHeaderBar, scheduleTable);
    }

    private void initTable() {
        scheduleTable = new TableView<>(stopsList);
        scheduleTable.getStyleClass().add("results-table");

        TableColumn<TrainStop, Integer> stopCol = new TableColumn<>("#");
        stopCol.setPrefWidth(50);
        stopCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getStopNumber()).asObject());

        TableColumn<TrainStop, String> codeCol = new TableColumn<>("Station Code");
        codeCol.setPrefWidth(110);
        codeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStationCode()));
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
                    link.setOnAction(e -> {
                        AppContext.getInstance().getNavigationCoordinator().jumpToStationDirectory(code);
                    });
                    setGraphic(link);
                }
            }
        });

        TableColumn<TrainStop, String> nameCol = new TableColumn<>("Station Name");
        nameCol.setPrefWidth(220);
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStationName()));

        TableColumn<TrainStop, String> arrCol = new TableColumn<>("Arrival");
        arrCol.setPrefWidth(90);
        arrCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getArrivalTime()));

        TableColumn<TrainStop, String> depCol = new TableColumn<>("Departure");
        depCol.setPrefWidth(90);
        depCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDepartureTime()));

        TableColumn<TrainStop, String> haltCol = new TableColumn<>("Halt");
        haltCol.setPrefWidth(80);
        haltCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getHaltSummary()));

        TableColumn<TrainStop, Integer> distCol = new TableColumn<>("Distance");
        distCol.setPrefWidth(90);
        distCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getDistanceKm()).asObject());

        TableColumn<TrainStop, String> dayCol = new TableColumn<>("Day");
        dayCol.setPrefWidth(70);
        dayCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDayDisplay()));

        TableColumn<TrainStop, String> pfCol = new TableColumn<>("Platform");
        pfCol.setPrefWidth(80);
        pfCol.setCellValueFactory(data -> new SimpleStringProperty("PF " + data.getValue().getPlatform()));

        scheduleTable.getColumns().addAll(stopCol, codeCol, nameCol, arrCol, depCol, haltCol, distCol, dayCol, pfCol);
    }

    public void loadTrain(Train train) {
        if (train == null) return;
        this.currentTrain = train;

        trainHeaderTitle.setText(train.getTrainNumber() + " - " + train.getTrainName());
        trainTypeBadge.setText(train.getTrainType());

        routeBannerLabel.setText(train.getSourceStation() + "  ════════════════▶  " + train.getDestinationStation());

        statsLabel.setText(String.format("Total Distance: %,d km • Duration: %s • Commercial Halts: %d • Avg Speed: %.1f km/h",
                train.getTotalDistanceKm(), train.getTotalDuration(), train.getTotalHalts(), train.getAverageSpeedKmph()));

        if (train.isHasPantry()) {
            pantryBadge.setText("🍽 Pantry Car Available");
            pantryBadge.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #15803d; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 6px;");
        } else {
            pantryBadge.setText("🚫 No Pantry Car");
            pantryBadge.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #64748b; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 6px;");
        }

        daysFlowPane.getChildren().clear();
        for (String day : train.getRunningDays()) {
            Label d = new Label(day);
            d.setStyle("-fx-background-color: #e0e7ff; -fx-text-fill: #3730a3; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2 6 2 6; -fx-background-radius: 4px;");
            daysFlowPane.getChildren().add(d);
        }

        classesFlowPane.getChildren().clear();
        for (String c : train.getAvailableClasses()) {
            Label cl = new Label(c);
            cl.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #92400e; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2 6 2 6; -fx-background-radius: 4px;");
            classesFlowPane.getChildren().add(cl);
        }

        if (train.getSchedule() != null) {
            stopsList.setAll(train.getSchedule());
        } else {
            stopsList.clear();
        }
    }

    private void exportScheduleCsv() {
        if (currentTrain == null || stopsList.isEmpty()) return;
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Timetable CSV");
        chooser.setInitialFileName(currentTrain.getTrainNumber() + "_schedule.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV File (*.csv)", "*.csv"));

        File file = chooser.showSaveDialog(getScene().getWindow());
        if (file != null) {
            try {
                CsvReportExporter.exportTimetable(file, currentTrain.getTrainNumber(), currentTrain.getTrainName(), stopsList);
            } catch (Exception e) {
                System.err.println("Error exporting timetable CSV: " + e.getMessage());
            }
        }
    }

    private void copyTimetableToClipboard() {
        if (currentTrain == null || stopsList.isEmpty()) return;
        String text = AsciiTablePrinter.printTimetable(currentTrain.getTrainNumber(), currentTrain.getTrainName(), stopsList);
        ClipboardContent content = new ClipboardContent();
        content.putString(text);
        Clipboard.getSystemClipboard().setContent(content);

        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Formatted timetable copied to clipboard!", ButtonType.OK);
        alert.show();
    }
}
