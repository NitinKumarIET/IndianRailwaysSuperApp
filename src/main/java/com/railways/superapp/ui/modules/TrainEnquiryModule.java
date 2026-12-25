package com.railways.superapp.ui.modules;

import com.railways.superapp.core.AppContext;
import com.railways.superapp.model.Station;
import com.railways.superapp.model.Train;
import com.railways.superapp.model.TrainSearchResult;
import com.railways.superapp.service.timetable.TimetableService;
import com.railways.superapp.ui.components.AutoCompleteTextField;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Module 1: Station-to-Station Train Search & Routing Discovery.
 */
public class TrainEnquiryModule extends VBox {

    private final TimetableService timetableService;

    private AutoCompleteTextField<Station> fromField;
    private AutoCompleteTextField<Station> toField;
    private ComboBox<String> dayFilterBox;
    private ComboBox<String> typeFilterBox;
    private Label resultsCountLabel;

    private TableView<TrainSearchResult> resultsTable;
    private final ObservableList<TrainSearchResult> masterResults = FXCollections.observableArrayList();
    private final ObservableList<TrainSearchResult> filteredResults = FXCollections.observableArrayList();

    private Station selectedFromStation;
    private Station selectedToStation;

    public TrainEnquiryModule() {
        this.timetableService = AppContext.getInstance().getTimetableService();

        setSpacing(16);
        setPadding(new Insets(20));
        getStyleClass().add("content-tab");

        initUI();
    }

    private void initUI() {
        // Search Controls Card
        VBox searchCard = new VBox(14);
        searchCard.getStyleClass().add("card-container");

        Label cardTitle = new Label("Search Trains Between Stations");
        cardTitle.getStyleClass().add("card-title");

        HBox inputRow = new HBox(12);
        inputRow.setAlignment(Pos.CENTER_LEFT);

        // From
        VBox fromBox = new VBox(4);
        HBox.setHgrow(fromBox, Priority.ALWAYS);
        Label fromLabel = new Label("From Station (Code or Name)");
        fromLabel.getStyleClass().add("input-label");

        fromField = new AutoCompleteTextField<>();
        fromField.setPromptText("e.g. NDLS or New Delhi");
        fromField.setSearchProvider(query -> timetableService.searchStations(query));
        fromField.setTextConverter(Station::getFullDisplayString);
        fromField.setOnItemSelected(station -> selectedFromStation = station);
        fromBox.getChildren().addAll(fromLabel, fromField);

        // Swap button
        Button swapBtn = new Button("⇄");
        swapBtn.getStyleClass().addAll("button-secondary", "swap-btn");
        swapBtn.setTooltip(new Tooltip("Swap Origin & Destination"));
        swapBtn.setOnAction(e -> swapStations());
        VBox swapBox = new VBox(4, new Label(" "), swapBtn);
        swapBox.setAlignment(Pos.CENTER);

        // To
        VBox toBox = new VBox(4);
        HBox.setHgrow(toBox, Priority.ALWAYS);
        Label toLabel = new Label("To Station (Code or Name)");
        toLabel.getStyleClass().add("input-label");

        toField = new AutoCompleteTextField<>();
        toField.setPromptText("e.g. BSB or Varanasi");
        toField.setSearchProvider(query -> timetableService.searchStations(query));
        toField.setTextConverter(Station::getFullDisplayString);
        toField.setOnItemSelected(station -> selectedToStation = station);
        toBox.getChildren().addAll(toLabel, toField);

        // Search Button
        Button searchBtn = new Button("🔍 Find Trains");
        searchBtn.getStyleClass().addAll("button-primary", "search-btn");
        searchBtn.setOnAction(e -> executeSearch());
        VBox searchBtnBox = new VBox(4, new Label(" "), searchBtn);
        searchBtnBox.setAlignment(Pos.CENTER);

        inputRow.getChildren().addAll(fromBox, swapBox, toBox, searchBtnBox);

        // Popular High-Density Route Quick Chips
        HBox quickChipsRow = new HBox(8);
        quickChipsRow.setAlignment(Pos.CENTER_LEFT);
        Label chipsTitle = new Label("Popular Routes:");
        chipsTitle.getStyleClass().add("quick-chips-title");

        Button chip1 = createQuickChip("NDLS", "BSB", "New Delhi ⇄ Varanasi");
        Button chip2 = createQuickChip("MMCT", "NDLS", "Mumbai ⇄ New Delhi");
        Button chip3 = createQuickChip("HWH", "NDLS", "Howrah ⇄ New Delhi");
        Button chip4 = createQuickChip("MAS", "SBC", "Chennai ⇄ Bengaluru");
        Button chip5 = createQuickChip("MMCT", "PUNE", "Mumbai ⇄ Pune");
        Button chip6 = createQuickChip("LKO", "NDLS", "Lucknow ⇄ New Delhi");

        quickChipsRow.getChildren().addAll(chipsTitle, chip1, chip2, chip3, chip4, chip5, chip6);

        searchCard.getChildren().addAll(cardTitle, inputRow, quickChipsRow);

        // Filter Bar & Results Header
        HBox filterBar = new HBox(12);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        resultsCountLabel = new Label("Showing 0 trains");
        resultsCountLabel.getStyleClass().add("results-count-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label dayLabel = new Label("Day:");
        dayFilterBox = new ComboBox<>();
        dayFilterBox.getItems().addAll("All Days", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday");
        dayFilterBox.setValue("All Days");
        dayFilterBox.setOnAction(e -> applyFilters());

        Label typeLabel = new Label("Type:");
        typeFilterBox = new ComboBox<>();
        typeFilterBox.getItems().addAll("All Types", "Vande Bharat", "Rajdhani", "Shatabdi", "Duronto", "Superfast", "Express");
        typeFilterBox.setValue("All Types");
        typeFilterBox.setOnAction(e -> applyFilters());

        Button exportCsvBtn = new Button("📥 Export CSV");
        exportCsvBtn.getStyleClass().add("button-secondary");
        exportCsvBtn.setOnAction(e -> exportResultsCsv());

        filterBar.getChildren().addAll(resultsCountLabel, spacer, dayLabel, dayFilterBox, typeLabel, typeFilterBox, exportCsvBtn);

        // Table
        initTable();
        VBox.setVgrow(resultsTable, Priority.ALWAYS);

        getChildren().addAll(searchCard, filterBar, resultsTable);

        // Default query: NDLS to BSB
        selectPopularRoute("NDLS", "BSB");
    }

    private Button createQuickChip(String fromCode, String toCode, String label) {
        Button chip = new Button(label);
        chip.getStyleClass().add("quick-chip-btn");
        chip.setOnAction(e -> selectPopularRoute(fromCode, toCode));
        return chip;
    }

    private void selectPopularRoute(String fromCode, String toCode) {
        Station sFrom = timetableService.getStationByCode(fromCode);
        Station sTo = timetableService.getStationByCode(toCode);
        if (sFrom != null && sTo != null) {
            fromField.selectItem(sFrom);
            toField.selectItem(sTo);
            selectedFromStation = sFrom;
            selectedToStation = sTo;
            executeSearch();
        }
    }

    private void swapStations() {
        Station temp = selectedFromStation;
        selectedFromStation = selectedToStation;
        selectedToStation = temp;

        if (selectedFromStation != null) {
            fromField.selectItem(selectedFromStation);
        } else {
            fromField.clear();
        }

        if (selectedToStation != null) {
            toField.selectItem(selectedToStation);
        } else {
            toField.clear();
        }

        if (selectedFromStation != null && selectedToStation != null) {
            executeSearch();
        }
    }

    private void executeSearch() {
        String fromCode = selectedFromStation != null ? selectedFromStation.getCode() : fromField.getText().trim();
        String toCode = selectedToStation != null ? selectedToStation.getCode() : toField.getText().trim();

        if (fromCode.isEmpty() || toCode.isEmpty()) {
            return;
        }

        List<TrainSearchResult> searchResults = timetableService.findTrainsBetweenStations(fromCode, toCode);
        masterResults.setAll(searchResults);
        applyFilters();
    }

    private void applyFilters() {
        String selectedDay = dayFilterBox.getValue();
        String selectedType = typeFilterBox.getValue();

        List<TrainSearchResult> filtered = masterResults.stream()
                .filter(res -> {
                    if (selectedDay == null || selectedDay.equals("All Days")) return true;
                    return res.getTrain().runsOnDay(selectedDay);
                })
                .filter(res -> {
                    if (selectedType == null || selectedType.equals("All Types")) return true;
                    return res.getTrain().getTrainType().toLowerCase().contains(selectedType.toLowerCase());
                })
                .collect(Collectors.toList());

        filteredResults.setAll(filtered);
        resultsCountLabel.setText("Showing " + filteredResults.size() + " trains");
    }

    private void initTable() {
        resultsTable = new TableView<>(filteredResults);
        resultsTable.getStyleClass().add("results-table");
        resultsTable.setPlaceholder(new Label("No trains found for selected criteria. Try another station pair."));

        // Train Info
        TableColumn<TrainSearchResult, String> trainCol = new TableColumn<>("Train Details");
        trainCol.setPrefWidth(240);
        trainCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTrain().getTrainNumber()));
        trainCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Train t = getTableRow().getItem().getTrain();
                    VBox box = new VBox(2);
                    Label numLabel = new Label(t.getTrainNumber());
                    numLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1e3a8a;");
                    Label nameLabel = new Label(t.getTrainName());
                    nameLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569;");
                    box.getChildren().addAll(numLabel, nameLabel);
                    setGraphic(box);
                }
            }
        });

        // Category Badge
        TableColumn<TrainSearchResult, String> typeCol = new TableColumn<>("Type");
        typeCol.setPrefWidth(120);
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTrain().getTrainType()));
        typeCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String type, boolean empty) {
                super.updateItem(type, empty);
                if (empty || type == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(type);
                    badge.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b; -fx-font-size: 11px; " +
                            "-fx-padding: 3 8 3 8; -fx-background-radius: 12px; -fx-font-weight: bold;");
                    if (type.contains("Vande")) badge.setStyle("-fx-background-color: #dbeafe; -fx-text-fill: #1d4ed8; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 12px;");
                    else if (type.contains("Rajdhani")) badge.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 12px;");
                    else if (type.contains("Shatabdi")) badge.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #b45309; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 12px;");
                    setGraphic(badge);
                }
            }
        });

        // Departure
        TableColumn<TrainSearchResult, String> depCol = new TableColumn<>("Departure");
        depCol.setPrefWidth(120);
        depCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getDepartureTime() + " (" + data.getValue().getFromStop().getStationCode() + ")"
        ));

        // Duration & Dist
        TableColumn<TrainSearchResult, String> durCol = new TableColumn<>("Duration & Dist");
        durCol.setPrefWidth(130);
        durCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getDuration() + " • " + data.getValue().getDistanceKm() + " km"
        ));

        // Arrival
        TableColumn<TrainSearchResult, String> arrCol = new TableColumn<>("Arrival");
        arrCol.setPrefWidth(120);
        arrCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getArrivalTime() + " " + data.getValue().getDayDifferenceBadge() +
                        " (" + data.getValue().getToStop().getStationCode() + ")"
        ));

        // Days
        TableColumn<TrainSearchResult, String> daysCol = new TableColumn<>("Running Days");
        daysCol.setPrefWidth(130);
        daysCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTrain().getRunningDaysSummary()));

        // Actions Column
        TableColumn<TrainSearchResult, Void> actionCol = new TableColumn<>("Quick Actions");
        actionCol.setPrefWidth(250);
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button scheduleBtn = new Button("⏱ Timetable");
            private final Button boardingBtn = new Button("📈 Load");
            private final Button berthsBtn = new Button("💺 Berths");
            private final HBox btnBox = new HBox(6, scheduleBtn, boardingBtn, berthsBtn);

            {
                scheduleBtn.getStyleClass().addAll("button-primary", "small-action-btn");
                boardingBtn.getStyleClass().addAll("button-secondary", "small-action-btn");
                berthsBtn.getStyleClass().addAll("button-secondary", "small-action-btn");

                scheduleBtn.setOnAction(e -> {
                    TrainSearchResult r = getTableRow().getItem();
                    if (r != null) AppContext.getInstance().getNavigationCoordinator().jumpToTrainSchedule(r.getTrain());
                });

                boardingBtn.setOnAction(e -> {
                    TrainSearchResult r = getTableRow().getItem();
                    if (r != null) AppContext.getInstance().getNavigationCoordinator().jumpToBoardingMonitor(r.getTrain().getTrainNumber());
                });

                berthsBtn.setOnAction(e -> {
                    TrainSearchResult r = getTableRow().getItem();
                    if (r != null) AppContext.getInstance().getNavigationCoordinator().jumpToVacantBerths(r.getTrain().getTrainNumber());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnBox);
            }
        });

        resultsTable.getColumns().addAll(trainCol, typeCol, depCol, durCol, arrCol, daysCol, actionCol);
    }

    private void exportResultsCsv() {
        if (filteredResults.isEmpty()) return;
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Search Results to CSV");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV File (*.csv)", "*.csv"));
        chooser.setInitialFileName("trains_between_stations.csv");

        File file = chooser.showSaveDialog(getScene().getWindow());
        if (file != null) {
            try (PrintWriter writer = new PrintWriter(file, StandardCharsets.UTF_8)) {
                writer.println("Train No,Train Name,Type,From,Departure,To,Arrival,Duration,Distance,Running Days");
                for (TrainSearchResult r : filteredResults) {
                    writer.printf("%s,\"%s\",%s,%s,%s,%s,%s,%s,%d,\"%s\"%n",
                            r.getTrain().getTrainNumber(),
                            r.getTrain().getTrainName().replace("\"", "\"\""),
                            r.getTrain().getTrainType(),
                            r.getFromStop().getStationCode(),
                            r.getDepartureTime(),
                            r.getToStop().getStationCode(),
                            r.getArrivalTime(),
                            r.getDuration(),
                            r.getDistanceKm(),
                            r.getTrain().getRunningDaysSummary());
                }
            } catch (Exception e) {
                System.err.println("Error saving CSV: " + e.getMessage());
            }
        }
    }
}
