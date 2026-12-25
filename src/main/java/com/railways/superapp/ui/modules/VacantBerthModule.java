package com.railways.superapp.ui.modules;

import com.railways.superapp.core.AppContext;
import com.railways.superapp.model.*;
import com.railways.superapp.service.vacantberth.VacantBerthService;
import com.railways.superapp.ui.components.CoachSeatMap;
import com.railways.superapp.ui.components.TimelineVisualizer;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

/**
 * Module 4: Railway Vacant Berth Analysis, Smart Seat-Hopping, and Interactive Coach Seat Maps.
 */
public class VacantBerthModule extends VBox {

    private final VacantBerthService service;

    private Label trainInfoLabel;
    private Label statsBadgeLabel;

    // Tab 1: Journey Search
    private ComboBox<Station> fromStationCombo;
    private ComboBox<Station> toStationCombo;
    private ComboBox<String> coachFilterCombo;
    private ComboBox<String> seatTypeCombo;
    private TableView<BerthRecord> resultsTable;
    private final ObservableList<BerthRecord> searchResultsList = FXCollections.observableArrayList();
    private Label searchSummaryLabel;
    private ListView<ConnectingOption> connectingList;
    private final ObservableList<ConnectingOption> connectingOptionsList = FXCollections.observableArrayList();

    // Tab 2: Seat Empty Tracker
    private ComboBox<String> trackerCoachCombo;
    private Spinner<Integer> trackerSeatSpinner;
    private TimelineVisualizer timelineVisualizer;
    private ComboBox<Station> deboardingStationCombo;
    private TableView<BerthRecord> emptyingTable;
    private final ObservableList<BerthRecord> emptyingList = FXCollections.observableArrayList();

    // Tab 3: Coach Map
    private CoachSeatMap coachSeatMap;
    private ComboBox<String> coachMapSelectorCombo;

    // Tab 4: Route Flow
    private TableView<StationFlowItem> routeFlowTable;
    private final ObservableList<StationFlowItem> routeFlowList = FXCollections.observableArrayList();

    public VacantBerthModule() {
        this.service = AppContext.getInstance().getVacantBerthService();

        setSpacing(14);
        setPadding(new Insets(18));
        getStyleClass().add("content-tab");

        initUI();

        // Listen for jump requests from other modules
        AppContext.getInstance().getNavigationCoordinator().setOnVacantBerthTrainRequested(trainNo -> {
            // Already initialized with Gomti Express data by default
        });

        refreshAllViews();
    }

    private void initUI() {
        // 1. Module Header Bar
        HBox headerBar = new HBox(16);
        headerBar.setAlignment(Pos.CENTER_LEFT);
        headerBar.getStyleClass().add("card-container");

        Label icon = new Label("💺");
        icon.setStyle("-fx-font-size: 24px;");

        VBox titleBox = new VBox(2);
        trainInfoLabel = new Label("Train 12419 - Gomti Express (LKO ➔ NDLS)");
        trainInfoLabel.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        statsBadgeLabel = new Label("Vacant Berths Loaded: 0 • Coaches: 0");
        statsBadgeLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569;");
        titleBox.getChildren().addAll(trainInfoLabel, statsBadgeLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button openJsonBtn = new Button("📂 Open IRCTC JSON...");
        openJsonBtn.getStyleClass().add("button-primary");
        openJsonBtn.setOnAction(e -> openCustomJson());

        headerBar.getChildren().addAll(icon, titleBox, spacer, openJsonBtn);

        // 2. Sub Tabs
        TabPane subTabs = new TabPane();
        subTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(subTabs, Priority.ALWAYS);

        // Sub Tab 1: Journey Vacant Berth Finder
        Tab searchTab = new Tab("🔍 Journey Vacant Berth Finder", createJourneySearchTab());

        // Sub Tab 2: Seat Empty Tracker
        Tab trackerTab = new Tab("⏰ Seat Empty Tracker & Deboarding", createSeatTrackerTab());

        // Sub Tab 3: Interactive AC Chair Car Seat Map
        Tab mapTab = new Tab("💺 Interactive Coach Seat Map", createSeatMapTab());

        // Sub Tab 4: Route Stoppage Flow
        Tab flowTab = new Tab("📊 Route Deboarding & Flow", createRouteFlowTab());

        subTabs.getTabs().addAll(searchTab, trackerTab, mapTab, flowTab);

        getChildren().addAll(headerBar, subTabs);
    }

    private VBox createJourneySearchTab() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(12));

        // Filter Controls Card
        VBox filterCard = new VBox(10);
        filterCard.getStyleClass().add("card-container");

        HBox controlRow = new HBox(12);
        controlRow.setAlignment(Pos.CENTER_LEFT);

        // From
        VBox fromBox = new VBox(4);
        Label fromLbl = new Label("From Station");
        fromLbl.getStyleClass().add("input-label");
        fromStationCombo = new ComboBox<>();
        fromStationCombo.setPrefWidth(160);
        fromStationCombo.setOnAction(e -> performJourneySearch());
        fromBox.getChildren().addAll(fromLbl, fromStationCombo);

        // To
        VBox toBox = new VBox(4);
        Label toLbl = new Label("To Station");
        toLbl.getStyleClass().add("input-label");
        toStationCombo = new ComboBox<>();
        toStationCombo.setPrefWidth(160);
        toStationCombo.setOnAction(e -> performJourneySearch());
        toBox.getChildren().addAll(toLbl, toStationCombo);

        // Coach Filter
        VBox coachBox = new VBox(4);
        Label coachLbl = new Label("Coach");
        coachLbl.getStyleClass().add("input-label");
        coachFilterCombo = new ComboBox<>();
        coachFilterCombo.getItems().add("ALL");
        coachFilterCombo.setValue("ALL");
        coachFilterCombo.setPrefWidth(100);
        coachFilterCombo.setOnAction(e -> performJourneySearch());
        coachBox.getChildren().addAll(coachLbl, coachFilterCombo);

        // Seat Type Filter
        VBox typeBox = new VBox(4);
        Label typeLbl = new Label("Seat Type");
        typeLbl.getStyleClass().add("input-label");
        seatTypeCombo = new ComboBox<>();
        seatTypeCombo.getItems().addAll("ALL", "Window", "Middle", "Aisle");
        seatTypeCombo.setValue("ALL");
        seatTypeCombo.setPrefWidth(110);
        seatTypeCombo.setOnAction(e -> performJourneySearch());
        typeBox.getChildren().addAll(typeLbl, seatTypeCombo);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button exportBtn = new Button("📥 Export CSV");
        exportBtn.getStyleClass().add("button-secondary");
        exportBtn.setOnAction(e -> exportSearchResults());

        controlRow.getChildren().addAll(fromBox, toBox, coachBox, typeBox, spacer, exportBtn);

        searchSummaryLabel = new Label("Select stations to find vacant berths.");
        searchSummaryLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e3a8a;");

        filterCard.getChildren().addAll(controlRow, searchSummaryLabel);

        // Split Results: Direct Vacant Berths Table (Top) & Smart Seat-Hopping Options (Bottom)
        SplitPane split = new SplitPane();
        split.setOrientation(javafx.geometry.Orientation.VERTICAL);
        VBox.setVgrow(split, Priority.ALWAYS);

        // Results Table
        initResultsTable();
        VBox tableBox = new VBox(6, new Label("Direct Vacant Berths covering your full journey:"), resultsTable);
        VBox.setVgrow(resultsTable, Priority.ALWAYS);

        // Smart Seat-Hopping List
        connectingList = new ListView<>(connectingOptionsList);
        connectingList.setPlaceholder(new Label("No 2-leg seat hopping options needed or found."));
        connectingList.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(ConnectingOption opt, boolean empty) {
                super.updateItem(opt, empty);
                if (empty || opt == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText("💡 " + opt.getDisplayDescription());
                    setStyle("-fx-font-size: 12px; -fx-padding: 6;");
                }
            }
        });

        VBox connectingBox = new VBox(6,
                new Label("💡 Smart Seat-Hopping / Split Options (if direct seat is unavailable):"),
                connectingList
        );
        connectingBox.setPrefHeight(150);

        split.getItems().addAll(tableBox, connectingBox);
        split.setDividerPositions(0.68);

        root.getChildren().addAll(filterCard, split);
        return root;
    }

    private void initResultsTable() {
        resultsTable = new TableView<>(searchResultsList);
        resultsTable.getStyleClass().add("results-table");

        TableColumn<BerthRecord, String> coachCol = new TableColumn<>("Coach");
        coachCol.setPrefWidth(80);
        coachCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCoachName()));

        TableColumn<BerthRecord, Integer> berthCol = new TableColumn<>("Seat / Berth #");
        berthCol.setPrefWidth(100);
        berthCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getBerthNumber()).asObject());

        TableColumn<BerthRecord, String> posCol = new TableColumn<>("Seat Position");
        posCol.setPrefWidth(140);
        posCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSeatPosition()));

        TableColumn<BerthRecord, String> fromCol = new TableColumn<>("Vacant From");
        fromCol.setPrefWidth(100);
        fromCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFrom()));

        TableColumn<BerthRecord, String> toCol = new TableColumn<>("Vacant Until");
        toCol.setPrefWidth(100);
        toCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTo()));

        TableColumn<BerthRecord, String> matchCol = new TableColumn<>("Journey Match");
        matchCol.setPrefWidth(180);
        matchCol.setCellValueFactory(data -> {
            Station f = fromStationCombo.getValue();
            Station t = toStationCombo.getValue();
            if (f != null && t != null) {
                boolean exact = data.getValue().getFrom().equalsIgnoreCase(f.getCode())
                        && data.getValue().getTo().equalsIgnoreCase(t.getCode());
                return new SimpleStringProperty(exact ? "🟢 Exact Leg Match" : "🟢 Extended Route Vacancy");
            }
            return new SimpleStringProperty("🟢 Vacant");
        });

        resultsTable.getColumns().addAll(coachCol, berthCol, posCol, fromCol, toCol, matchCol);
    }

    private VBox createSeatTrackerTab() {
        VBox root = new VBox(14);
        root.setPadding(new Insets(12));

        // Mode A: Specific Seat Lookup Card
        VBox seatCard = new VBox(10);
        seatCard.getStyleClass().add("card-container");

        Label cardTitle = new Label("Mode A: Track When a Specific Seat Empties");
        cardTitle.getStyleClass().add("card-title");

        HBox seatInputRow = new HBox(12);
        seatInputRow.setAlignment(Pos.CENTER_LEFT);

        trackerCoachCombo = new ComboBox<>();
        trackerCoachCombo.getItems().addAll("C1", "C2", "C3");
        trackerCoachCombo.setValue("C1");
        trackerCoachCombo.setOnAction(e -> updateSeatTimeline());

        trackerSeatSpinner = new Spinner<>(1, 78, 71);
        trackerSeatSpinner.setEditable(true);
        trackerSeatSpinner.valueProperty().addListener((obs, ov, nv) -> updateSeatTimeline());

        Button trackBtn = new Button("🔍 Track Seat");
        trackBtn.getStyleClass().add("button-primary");
        trackBtn.setOnAction(e -> updateSeatTimeline());

        seatInputRow.getChildren().addAll(new Label("Coach:"), trackerCoachCombo, new Label("Seat #:"), trackerSeatSpinner, trackBtn);

        timelineVisualizer = new TimelineVisualizer(service.getRoute());
        seatCard.getChildren().addAll(cardTitle, seatInputRow, timelineVisualizer);

        // Mode B: Deboarding Station Board
        VBox deboardCard = new VBox(10);
        deboardCard.getStyleClass().add("card-container");
        VBox.setVgrow(deboardCard, Priority.ALWAYS);

        Label deboardTitle = new Label("Mode B: Deboarding Board (Seats emptying at an intermediate station)");
        deboardTitle.getStyleClass().add("card-title");

        HBox deboardRow = new HBox(12);
        deboardRow.setAlignment(Pos.CENTER_LEFT);

        deboardingStationCombo = new ComboBox<>();
        deboardingStationCombo.setPrefWidth(200);
        deboardingStationCombo.setOnAction(e -> updateDeboardingBoard());

        deboardRow.getChildren().addAll(new Label("Select Station:"), deboardingStationCombo);

        initEmptyingTable();
        VBox.setVgrow(emptyingTable, Priority.ALWAYS);

        deboardCard.getChildren().addAll(deboardTitle, deboardRow, emptyingTable);

        root.getChildren().addAll(seatCard, deboardCard);
        return root;
    }

    private void initEmptyingTable() {
        emptyingTable = new TableView<>(emptyingList);
        emptyingTable.getStyleClass().add("results-table");

        TableColumn<BerthRecord, String> coachCol = new TableColumn<>("Coach");
        coachCol.setPrefWidth(90);
        coachCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCoachName()));

        TableColumn<BerthRecord, Integer> berthCol = new TableColumn<>("Seat #");
        berthCol.setPrefWidth(80);
        berthCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getBerthNumber()).asObject());

        TableColumn<BerthRecord, String> posCol = new TableColumn<>("Position");
        posCol.setPrefWidth(140);
        posCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSeatPosition()));

        TableColumn<BerthRecord, String> toCol = new TableColumn<>("Remains Vacant Until");
        toCol.setPrefWidth(160);
        toCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTo()));

        emptyingTable.getColumns().addAll(coachCol, berthCol, posCol, toCol);
    }

    private VBox createSeatMapTab() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(12));

        HBox topBar = new HBox(12);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label lbl = new Label("Select Coach for Visual Layout:");
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b;");

        coachMapSelectorCombo = new ComboBox<>();
        coachMapSelectorCombo.getItems().addAll("C1", "C2", "C3");
        coachMapSelectorCombo.setValue("C1");
        coachMapSelectorCombo.setOnAction(e -> {
            if (coachSeatMap != null) {
                String coach = coachMapSelectorCombo.getValue();
                String from = fromStationCombo.getValue() != null ? fromStationCombo.getValue().getCode() : "LKO";
                String to = toStationCombo.getValue() != null ? toStationCombo.getValue().getCode() : "CNB";
                coachSeatMap.updateView(coach, from, to);
            }
        });

        topBar.getChildren().addAll(lbl, coachMapSelectorCombo);

        coachSeatMap = new CoachSeatMap(service);
        coachSeatMap.setOnSeatSelected(timeline -> {
            trackerCoachCombo.setValue(timeline.getCoach());
            trackerSeatSpinner.getValueFactory().setValue(timeline.getSeatNumber());
            timelineVisualizer.setSeatTimeline(timeline);
        });
        VBox.setVgrow(coachSeatMap, Priority.ALWAYS);

        root.getChildren().addAll(topBar, coachSeatMap);
        return root;
    }

    private VBox createRouteFlowTab() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(12));

        Label title = new Label("Train Route Stations & Passenger Deboarding / Boarding Flow");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        routeFlowTable = new TableView<>(routeFlowList);
        routeFlowTable.getStyleClass().add("results-table");
        VBox.setVgrow(routeFlowTable, Priority.ALWAYS);

        TableColumn<StationFlowItem, String> codeCol = new TableColumn<>("Station Code");
        codeCol.setPrefWidth(120);
        codeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStationCode()));

        TableColumn<StationFlowItem, String> nameCol = new TableColumn<>("Station Name");
        nameCol.setPrefWidth(220);
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStationName()));

        TableColumn<StationFlowItem, Integer> emptyCol = new TableColumn<>("Seats Emptying (Alighting)");
        emptyCol.setPrefWidth(180);
        emptyCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getEmptyingCount()).asObject());
        emptyCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer count, boolean empty) {
                super.updateItem(count, empty);
                if (empty || count == null) {
                    setText(null);
                } else {
                    setText(count > 0 ? "🟢 " + count + " seats empty" : "--");
                    setStyle(count > 0 ? "-fx-font-weight: bold; -fx-text-fill: #16a34a;" : "");
                }
            }
        });

        TableColumn<StationFlowItem, Integer> occCol = new TableColumn<>("Seats Re-Occupied (Boarding)");
        occCol.setPrefWidth(180);
        occCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getOccupyingCount()).asObject());
        occCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer count, boolean empty) {
                super.updateItem(count, empty);
                if (empty || count == null) {
                    setText(null);
                } else {
                    setText(count > 0 ? "🔴 " + count + " seats occupied" : "--");
                    setStyle(count > 0 ? "-fx-font-weight: bold; -fx-text-fill: #dc2626;" : "");
                }
            }
        });

        routeFlowTable.getColumns().addAll(codeCol, nameCol, emptyCol, occCol);

        root.getChildren().addAll(title, routeFlowTable);
        return root;
    }

    private void openCustomJson() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open IRCTC Vacant Berth JSON");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files (*.json)", "*.json"));

        File file = chooser.showOpenDialog(getScene().getWindow());
        if (file != null) {
            try {
                service.loadFromFile(file);
                refreshAllViews();
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to load JSON file: " + e.getMessage(), ButtonType.OK);
                alert.show();
            }
        }
    }

    private void refreshAllViews() {
        VacantBerthData data = service.getCurrentData();
        if (data != null) {
            trainInfoLabel.setText(String.format("Train %s - %s (%s ➔ %s)",
                    data.getTrainNumber() != null ? data.getTrainNumber() : "12419",
                    data.getTrainName() != null ? data.getTrainName() : "Gomti Express",
                    data.getSource() != null ? data.getSource() : "LKO",
                    data.getDestination() != null ? data.getDestination() : "NDLS"));

            int vbdCount = data.getVbd() != null ? data.getVbd().size() : 0;
            statsBadgeLabel.setText(String.format("Vacant Berth Entries: %,d • Active Coaches: %s",
                    vbdCount, String.join(", ", service.getAvailableCoaches())));
        }

        // Dropdowns
        List<Station> stations = service.getRoute().getStations();
        fromStationCombo.getItems().setAll(stations);
        toStationCombo.getItems().setAll(stations);
        deboardingStationCombo.getItems().setAll(stations);

        if (stations.size() >= 2) {
            fromStationCombo.setValue(stations.get(0));
            toStationCombo.setValue(stations.get(Math.min(2, stations.size() - 1)));
            deboardingStationCombo.setValue(stations.get(Math.min(10, stations.size() - 1)));
        }

        // Coach Filters
        List<String> coaches = service.getAvailableCoaches();
        coachFilterCombo.getItems().clear();
        coachFilterCombo.getItems().add("ALL");
        coachFilterCombo.getItems().addAll(coaches);
        coachFilterCombo.setValue("ALL");

        trackerCoachCombo.getItems().setAll(coaches);
        if (!coaches.isEmpty()) trackerCoachCombo.setValue(coaches.get(0));

        coachMapSelectorCombo.getItems().setAll(coaches);
        if (!coaches.isEmpty()) coachMapSelectorCombo.setValue(coaches.get(0));

        timelineVisualizer.updateRoute(service.getRoute());

        performJourneySearch();
        updateSeatTimeline();
        updateDeboardingBoard();
        routeFlowList.setAll(service.getStationFlowSummary());
    }

    private void performJourneySearch() {
        Station f = fromStationCombo.getValue();
        Station t = toStationCombo.getValue();
        if (f == null || t == null) return;

        String coach = coachFilterCombo.getValue();
        String type = seatTypeCombo.getValue();

        List<BerthRecord> direct = service.findDirectVacantBerths(f.getCode(), t.getCode(), coach, type);
        searchResultsList.setAll(direct);

        List<ConnectingOption> connects = service.findConnectingBerths(f.getCode(), t.getCode());
        connectingOptionsList.setAll(connects);

        searchSummaryLabel.setText(String.format("Found %d direct vacant berths from %s to %s (%d smart seat-hopping combinations available).",
                direct.size(), f.getCode(), t.getCode(), connects.size()));

        if (coachSeatMap != null) {
            coachSeatMap.updateView(coachMapSelectorCombo.getValue(), f.getCode(), t.getCode());
        }
    }

    private void updateSeatTimeline() {
        String coach = trackerCoachCombo.getValue();
        Integer seatNo = trackerSeatSpinner.getValue();
        if (coach != null && seatNo != null) {
            SeatVacancyTimeline timeline = service.getSeatTimeline(coach, seatNo);
            timelineVisualizer.setSeatTimeline(timeline);
        }
    }

    private void updateDeboardingBoard() {
        Station st = deboardingStationCombo.getValue();
        if (st != null) {
            List<BerthRecord> records = service.getSeatsEmptyingAt(st.getCode());
            emptyingList.setAll(records);
        }
    }

    private void exportSearchResults() {
        if (searchResultsList.isEmpty()) return;
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Vacant Berths CSV");
        chooser.setInitialFileName("vacant_berths.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV File (*.csv)", "*.csv"));

        File file = chooser.showSaveDialog(getScene().getWindow());
        if (file != null) {
            try {
                service.exportToCsv(searchResultsList, file);
            } catch (Exception e) {
                System.err.println("Error exporting vacant berths CSV: " + e.getMessage());
            }
        }
    }
}
