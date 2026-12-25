package com.railways.superapp.ui.modules;

import com.railways.superapp.core.AppContext;
import com.railways.superapp.model.Station;
import com.railways.superapp.service.stations.StationMasterDatabaseService;
import com.railways.superapp.ui.components.StationEditDialog;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Module 6: National Stations & Platforms Master Infrastructure Directory (8,477 stations, SQLite persistence).
 */
public class StationsDirectoryModule extends VBox {

    private final StationMasterDatabaseService dbService;

    private final TableView<Station> tableView = new TableView<>();
    private final TextField searchField = new TextField();
    private final ComboBox<String> zoneCombo = new ComboBox<>();
    private final ComboBox<String> divisionCombo = new ComboBox<>();
    private final ComboBox<String> categoryCombo = new ComboBox<>();
    private final ComboBox<String> stateCombo = new ComboBox<>();
    private final ComboBox<String> platformFilterCombo = new ComboBox<>();
    private final Label statusLabel = new Label();

    // Inspector Card
    private final Label inspectorName = new Label("Select a Station");
    private final Label inspectorCode = new Label("-");
    private final Label inspectorCat = new Label("-");
    private final Label inspectorZone = new Label("-");
    private final Label inspectorDiv = new Label("-");
    private final Label inspectorDist = new Label("-");
    private final Label inspectorState = new Label("-");
    private final Label inspectorPlatVal = new Label("0");
    private Station selectedStation = null;

    private FilteredList<Station> filteredList;

    public StationsDirectoryModule() {
        this.dbService = AppContext.getInstance().getStationDatabaseService();

        setSpacing(14);
        setPadding(new Insets(18));
        getStyleClass().add("content-tab");

        initUI();

        // Listen for jump requests from other modules
        AppContext.getInstance().getNavigationCoordinator().setOnStationDirectoryRequested(this::selectStationByCode);
    }

    private void initUI() {
        TabPane dirTabs = new TabPane();
        dirTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(dirTabs, Priority.ALWAYS);

        Tab catalogTab = new Tab("🏛 Station Directory & Platform Editor", createCatalogView());
        Tab analyticsTab = new Tab("📊 Infrastructure Analytics & Platform Rankings", createAnalyticsView());

        dirTabs.getTabs().addAll(catalogTab, analyticsTab);
        getChildren().add(dirTabs);
    }

    private VBox createCatalogView() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(12));

        // Top Filter Bar Card
        VBox filterCard = new VBox(10);
        filterCard.getStyleClass().add("card-container");

        Label title = new Label("Indian Railways Master Stations Directory (8,477 Stations)");
        title.getStyleClass().add("card-title");

        HBox filterRow = new HBox(10);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        searchField.setPromptText("Search Name, Code, District...");
        searchField.setPrefWidth(220);
        searchField.textProperty().addListener((obs, ov, nv) -> updateFilters());

        zoneCombo.setPromptText("Zone");
        zoneCombo.getItems().add("ALL");
        zoneCombo.getItems().addAll(dbService.getUniqueZones());
        zoneCombo.setValue("ALL");
        zoneCombo.setOnAction(e -> {
            updateDivisionDropdown();
            updateFilters();
        });

        divisionCombo.setPromptText("Division");
        divisionCombo.getItems().add("ALL");
        divisionCombo.setValue("ALL");
        divisionCombo.setOnAction(e -> updateFilters());

        categoryCombo.setPromptText("Category");
        categoryCombo.getItems().add("ALL");
        categoryCombo.getItems().addAll(dbService.getUniqueCategories());
        categoryCombo.setValue("ALL");
        categoryCombo.setOnAction(e -> updateFilters());

        stateCombo.setPromptText("State");
        stateCombo.getItems().add("ALL");
        stateCombo.getItems().addAll(dbService.getUniqueStates());
        stateCombo.setValue("ALL");
        stateCombo.setOnAction(e -> updateFilters());

        platformFilterCombo.setPromptText("Platforms");
        platformFilterCombo.getItems().addAll("ALL", "1 Platform", "2 Platforms", "3-5 Platforms", "6-9 Platforms", "10+ Platforms");
        platformFilterCombo.setValue("ALL");
        platformFilterCombo.setOnAction(e -> updateFilters());

        Button resetBtn = new Button("🔄 Reset");
        resetBtn.getStyleClass().add("button-secondary");
        resetBtn.setOnAction(e -> resetFilters());

        filterRow.getChildren().addAll(searchField, zoneCombo, divisionCombo, categoryCombo, stateCombo, platformFilterCombo, resetBtn);
        filterCard.getChildren().addAll(title, filterRow);

        // Split: Table (Left) & Station Inspector Card (Right)
        SplitPane split = new SplitPane();
        VBox.setVgrow(split, Priority.ALWAYS);

        initTable();
        VBox tableBox = new VBox(tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        VBox inspectorBox = createInspectorCard();
        inspectorBox.setPrefWidth(320);

        split.getItems().addAll(tableBox, inspectorBox);
        split.setDividerPositions(0.72);

        // Action Toolbar
        HBox toolBar = new HBox(12);
        toolBar.setAlignment(Pos.CENTER_LEFT);

        statusLabel.setText("Showing " + dbService.getMasterStationList().size() + " stations");
        statusLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e3a8a;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addBtn = new Button("➕ Add Station");
        addBtn.getStyleClass().add("button-primary");
        addBtn.setOnAction(e -> handleAddStation());

        Button editBtn = new Button("✏️ Edit Selected");
        editBtn.getStyleClass().add("button-secondary");
        editBtn.setOnAction(e -> handleEditStation());

        Button delBtn = new Button("🗑️ Delete Selected");
        delBtn.getStyleClass().add("button-secondary");
        delBtn.setOnAction(e -> handleDeleteStation());

        Button exportCsvBtn = new Button("📥 Export CSV");
        exportCsvBtn.getStyleClass().add("button-secondary");
        exportCsvBtn.setOnAction(e -> exportCsv());

        Button exportJsonBtn = new Button("💾 Export JSON");
        exportJsonBtn.getStyleClass().add("button-secondary");
        exportJsonBtn.setOnAction(e -> exportJson());

        toolBar.getChildren().addAll(statusLabel, spacer, addBtn, editBtn, delBtn, exportCsvBtn, exportJsonBtn);

        root.getChildren().addAll(filterCard, split, toolBar);
        return root;
    }

    private void initTable() {
        filteredList = new FilteredList<>(dbService.getMasterStationList(), p -> true);
        SortedList<Station> sortedList = new SortedList<>(filteredList);
        sortedList.comparatorProperty().bind(tableView.comparatorProperty());
        tableView.setItems(sortedList);
        tableView.getStyleClass().add("results-table");

        TableColumn<Station, Integer> snoCol = new TableColumn<>("#");
        snoCol.setPrefWidth(55);
        snoCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getSno()).asObject());

        TableColumn<Station, String> codeCol = new TableColumn<>("Station Code");
        codeCol.setPrefWidth(95);
        codeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCode()));
        codeCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String code, boolean empty) {
                super.updateItem(code, empty);
                if (empty || code == null) {
                    setText(null);
                } else {
                    setText(code);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #1e3a8a;");
                }
            }
        });

        TableColumn<Station, String> nameCol = new TableColumn<>("Station Name");
        nameCol.setPrefWidth(210);
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<Station, String> catCol = new TableColumn<>("Category");
        catCol.setPrefWidth(80);
        catCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory()));

        TableColumn<Station, String> zoneCol = new TableColumn<>("Zone");
        zoneCol.setPrefWidth(65);
        zoneCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getZone()));

        TableColumn<Station, String> divCol = new TableColumn<>("Division");
        divCol.setPrefWidth(110);
        divCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDivision()));

        TableColumn<Station, String> distCol = new TableColumn<>("District");
        distCol.setPrefWidth(120);
        distCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDistrict()));

        TableColumn<Station, String> stateCol = new TableColumn<>("State");
        stateCol.setPrefWidth(120);
        stateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getState()));

        TableColumn<Station, Integer> platCol = new TableColumn<>("Platforms");
        platCol.setPrefWidth(85);
        platCol.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getPlatformCount()).asObject());
        platCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(val + " PF");
                    badge.setStyle("-fx-font-weight: bold; -fx-padding: 2 6 2 6; -fx-background-radius: 4px;");
                    if (val >= 10) badge.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-padding: 2 6 2 6; -fx-background-radius: 4px;");
                    else if (val >= 5) badge.setStyle("-fx-background-color: #dbeafe; -fx-text-fill: #1d4ed8; -fx-font-weight: bold; -fx-padding: 2 6 2 6; -fx-background-radius: 4px;");
                    else badge.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #475569; -fx-font-weight: bold; -fx-padding: 2 6 2 6; -fx-background-radius: 4px;");
                    setGraphic(badge);
                }
            }
        });

        tableView.getColumns().addAll(snoCol, codeCol, nameCol, catCol, zoneCol, divCol, distCol, stateCol, platCol);

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, ov, selected) -> {
            if (selected != null) {
                populateInspector(selected);
            }
        });

        if (!dbService.getMasterStationList().isEmpty()) {
            tableView.getSelectionModel().select(0);
        }
    }

    private VBox createInspectorCard() {
        VBox card = new VBox(10);
        card.getStyleClass().add("card-container");
        card.setPadding(new Insets(16));

        Label inspHeader = new Label("STATION INSPECTOR");
        inspHeader.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");

        inspectorName.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        inspectorName.setWrapText(true);

        HBox codeBadgeBox = new HBox(8);
        codeBadgeBox.setAlignment(Pos.CENTER_LEFT);
        inspectorCode.setStyle("-fx-background-color: #1e293b; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 3 8 3 8; -fx-background-radius: 6px;");

        Button copyCodeBtn = new Button("📋 Copy");
        copyCodeBtn.getStyleClass().add("button-secondary");
        copyCodeBtn.setOnAction(e -> {
            if (selectedStation != null) {
                ClipboardContent content = new ClipboardContent();
                content.putString(selectedStation.getCode());
                Clipboard.getSystemClipboard().setContent(content);
            }
        });
        codeBadgeBox.getChildren().addAll(inspectorCode, copyCodeBtn);

        // Platform Count Stepper
        VBox platBox = new VBox(6);
        platBox.setPadding(new Insets(10));
        platBox.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 8px; -fx-border-color: #e2e8f0; -fx-border-radius: 8px;");

        Label platTitle = new Label("PLATFORMS INFRASTRUCTURE:");
        platTitle.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #64748b;");

        HBox stepperRow = new HBox(12);
        stepperRow.setAlignment(Pos.CENTER_LEFT);

        inspectorPlatVal.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2563eb;");

        Button minusBtn = new Button("–");
        minusBtn.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-pref-width: 36px; -fx-pref-height: 36px;");
        minusBtn.setOnAction(e -> adjustPlatformCount(-1));

        Button plusBtn = new Button("+");
        plusBtn.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-pref-width: 36px; -fx-pref-height: 36px;");
        plusBtn.setOnAction(e -> adjustPlatformCount(1));

        stepperRow.getChildren().addAll(inspectorPlatVal, minusBtn, plusBtn);
        platBox.getChildren().addAll(platTitle, stepperRow);

        // Metadata grid
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(6);

        grid.add(new Label("Category:"), 0, 0);
        grid.add(inspectorCat, 1, 0);
        grid.add(new Label("Zone:"), 0, 1);
        grid.add(inspectorZone, 1, 1);
        grid.add(new Label("Division:"), 0, 2);
        grid.add(inspectorDiv, 1, 2);
        grid.add(new Label("District:"), 0, 3);
        grid.add(inspectorDist, 1, 3);
        grid.add(new Label("State:"), 0, 4);
        grid.add(inspectorState, 1, 4);

        // Cross-Module Deep-Link Buttons
        Button checkFootfallBtn = new Button("🏢 View Station Footfall");
        checkFootfallBtn.getStyleClass().add("button-primary");
        checkFootfallBtn.setMaxWidth(Double.MAX_VALUE);
        checkFootfallBtn.setOnAction(e -> {
            if (selectedStation != null) {
                AppContext.getInstance().getNavigationCoordinator().jumpToFootfallTelemetry(selectedStation.getCode());
            }
        });

        card.getChildren().addAll(inspHeader, inspectorName, codeBadgeBox, platBox, grid, checkFootfallBtn);
        return card;
    }

    private void populateInspector(Station s) {
        this.selectedStation = s;
        inspectorName.setText(s.getName());
        inspectorCode.setText(s.getCode());
        inspectorPlatVal.setText(String.valueOf(s.getPlatformCount()));
        inspectorCat.setText(s.getCategory());
        inspectorZone.setText(s.getZone());
        inspectorDiv.setText(s.getDivision());
        inspectorDist.setText(s.getDistrict());
        inspectorState.setText(s.getState());
    }

    private void adjustPlatformCount(int delta) {
        if (selectedStation == null) return;
        int newCount = Math.max(1, selectedStation.getPlatformCount() + delta);
        if (dbService.updatePlatformCount(selectedStation.getCode(), newCount)) {
            inspectorPlatVal.setText(String.valueOf(newCount));
            tableView.refresh();
        }
    }

    public void selectStationByCode(String code) {
        if (code == null) return;
        Station st = dbService.getStationByCode(code);
        if (st != null) {
            tableView.getSelectionModel().select(st);
            tableView.scrollTo(st);
            populateInspector(st);
        }
    }

    private void updateDivisionDropdown() {
        String zone = zoneCombo.getValue();
        divisionCombo.getItems().clear();
        divisionCombo.getItems().add("ALL");
        divisionCombo.getItems().addAll(dbService.getDivisionsForZone(zone));
        divisionCombo.setValue("ALL");
    }

    private void updateFilters() {
        String query = searchField.getText() != null ? searchField.getText().trim().toUpperCase() : "";
        String zone = zoneCombo.getValue() != null ? zoneCombo.getValue() : "ALL";
        String div = divisionCombo.getValue() != null ? divisionCombo.getValue() : "ALL";
        String cat = categoryCombo.getValue() != null ? categoryCombo.getValue() : "ALL";
        String state = stateCombo.getValue() != null ? stateCombo.getValue() : "ALL";
        String platFilter = platformFilterCombo.getValue() != null ? platformFilterCombo.getValue() : "ALL";

        filteredList.setPredicate(s -> {
            if (!query.isEmpty()) {
                boolean matches = s.getCode().contains(query) || s.getName().toUpperCase().contains(query)
                        || (s.getDistrict() != null && s.getDistrict().toUpperCase().contains(query));
                if (!matches) return false;
            }
            if (!zone.equalsIgnoreCase("ALL") && !s.getZone().equalsIgnoreCase(zone)) return false;
            if (!div.equalsIgnoreCase("ALL") && !s.getDivision().equalsIgnoreCase(div)) return false;
            if (!cat.equalsIgnoreCase("ALL") && !s.getCategory().equalsIgnoreCase(cat)) return false;
            if (!state.equalsIgnoreCase("ALL") && !s.getState().equalsIgnoreCase(state)) return false;

            if (!platFilter.equalsIgnoreCase("ALL")) {
                int p = s.getPlatformCount();
                if (platFilter.equals("1 Platform") && p != 1) return false;
                if (platFilter.equals("2 Platforms") && p != 2) return false;
                if (platFilter.equals("3-5 Platforms") && (p < 3 || p > 5)) return false;
                if (platFilter.equals("6-9 Platforms") && (p < 6 || p > 9)) return false;
                if (platFilter.equals("10+ Platforms") && p < 10) return false;
            }
            return true;
        });

        statusLabel.setText("Showing " + filteredList.size() + " stations");
    }

    private void resetFilters() {
        searchField.clear();
        zoneCombo.setValue("ALL");
        divisionCombo.setValue("ALL");
        categoryCombo.setValue("ALL");
        stateCombo.setValue("ALL");
        platformFilterCombo.setValue("ALL");
        updateFilters();
    }

    private void handleAddStation() {
        StationEditDialog dialog = new StationEditDialog(getScene().getWindow(), null, dbService.getUniqueZones(), dbService.getUniqueCategories());
        Optional<Station> result = dialog.showAndWait();
        result.ifPresent(s -> {
            if (dbService.saveOrUpdateStation(s)) {
                updateFilters();
                selectStationByCode(s.getCode());
            }
        });
    }

    private void handleEditStation() {
        if (selectedStation == null) return;
        StationEditDialog dialog = new StationEditDialog(getScene().getWindow(), selectedStation, dbService.getUniqueZones(), dbService.getUniqueCategories());
        Optional<Station> result = dialog.showAndWait();
        result.ifPresent(s -> {
            if (dbService.saveOrUpdateStation(s)) {
                updateFilters();
                populateInspector(s);
            }
        });
    }

    private void handleDeleteStation() {
        if (selectedStation == null) return;
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to delete station " + selectedStation.getName() + " (" + selectedStation.getCode() + ")?", ButtonType.YES, ButtonType.NO);
        alert.setTitle("Confirm Deletion");
        Optional<ButtonType> res = alert.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            dbService.deleteStation(selectedStation.getCode());
            updateFilters();
        }
    }

    private VBox createAnalyticsView() {
        VBox root = new VBox(14);
        root.setPadding(new Insets(12));

        // Analytics KPIs Row
        HBox kpiRow = new HBox(12);
        kpiRow.setAlignment(Pos.CENTER);

        int total = dbService.getMasterStationList().size();
        long mega = dbService.getMasterStationList().stream().filter(s -> s.getPlatformCount() >= 10).count();
        long multi = dbService.getMasterStationList().stream().filter(s -> s.getPlatformCount() >= 3).count();
        long halts = dbService.getMasterStationList().stream().filter(s -> s.getCategory().startsWith("HG")).count();
        long suburban = dbService.getMasterStationList().stream().filter(s -> s.getCategory().startsWith("SG")).count();

        VBox kpi1 = createKpiCard("TOTAL INDEXED STATIONS", new Label(String.format("%,d", total)), "Across 18 Railway Zones", "#2563eb");
        VBox kpi2 = createKpiCard("MEGA TERMINALS (10+ PF)", new Label(String.valueOf(mega)), "HWH, SDAH, CSMT, NDLS...", "#dc2626");
        VBox kpi3 = createKpiCard("MULTI-PLATFORM (3+ PF)", new Label(String.format("%,d", multi)), "Major Junctions & Hubs", "#8b5cf6");
        VBox kpi4 = createKpiCard("HALT STATIONS (HG)", new Label(String.format("%,d", halts)), "Rural / Passenger Halts", "#64748b");
        VBox kpi5 = createKpiCard("SUBURBAN HUBS (SG)", new Label(String.format("%,d", suburban)), "High-Frequency Suburban", "#16a34a");

        kpiRow.getChildren().addAll(kpi1, kpi2, kpi3, kpi4, kpi5);

        // Charts Row
        HBox chartRow = new HBox(14);
        VBox.setVgrow(chartRow, Priority.ALWAYS);

        // Bar Chart: Zone-wise station counts
        CategoryAxis zAxis = new CategoryAxis();
        zAxis.setLabel("Zone");
        NumberAxis cAxis = new NumberAxis();
        cAxis.setLabel("Station Count");
        BarChart<String, Number> zoneChart = new BarChart<>(zAxis, cAxis);
        zoneChart.setTitle("Station Distribution by Railway Zone");
        zoneChart.setLegendVisible(false);
        zoneChart.setAnimated(false);
        HBox.setHgrow(zoneChart, Priority.ALWAYS);

        XYChart.Series<String, Number> zSeries = new XYChart.Series<>();
        Map<String, Long> zoneCounts = dbService.getMasterStationList().stream()
                .collect(Collectors.groupingBy(Station::getZone, Collectors.counting()));
        for (Map.Entry<String, Long> e : new TreeMap<>(zoneCounts).entrySet()) {
            zSeries.getData().add(new XYChart.Data<>(e.getKey(), e.getValue()));
        }
        zoneChart.getData().add(zSeries);

        // Top 20 Stations by Highest Platform Capacity
        TableView<Station> topTable = new TableView<>();
        topTable.getStyleClass().add("results-table");
        topTable.setPrefWidth(380);

        TableColumn<Station, String> topCode = new TableColumn<>("Station");
        topCode.setPrefWidth(80);
        topCode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCode()));

        TableColumn<Station, String> topName = new TableColumn<>("Name");
        topName.setPrefWidth(180);
        topName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<Station, Integer> topPlat = new TableColumn<>("Platforms");
        topPlat.setPrefWidth(90);
        topPlat.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getPlatformCount()).asObject());
        topPlat.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(val + " PF");
                    badge.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 4px;");
                    setGraphic(badge);
                }
            }
        });

        topTable.getColumns().addAll(topCode, topName, topPlat);

        List<Station> top20 = dbService.getMasterStationList().stream()
                .sorted(Comparator.comparingInt(Station::getPlatformCount).reversed())
                .limit(20)
                .collect(Collectors.toList());
        topTable.setItems(FXCollections.observableArrayList(top20));

        VBox topBox = new VBox(6, new Label("Top 20 Mega Terminals (Highest Platform Counts):"), topTable);
        VBox.setVgrow(topTable, Priority.ALWAYS);

        chartRow.getChildren().addAll(zoneChart, topBox);

        root.getChildren().addAll(kpiRow, chartRow);
        return root;
    }

    private VBox createKpiCard(String title, Label valLabel, String subText, String accentColor) {
        VBox card = new VBox(4);
        card.getStyleClass().add("card-container");
        card.setStyle("-fx-border-color: " + accentColor + " transparent transparent transparent; -fx-border-width: 4 0 0 0;");
        HBox.setHgrow(card, Priority.ALWAYS);

        Label t = new Label(title);
        t.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #64748b;");

        valLabel.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label sub = new Label(subText);
        sub.setStyle("-fx-font-size: 10px; -fx-text-fill: #475569;");

        card.getChildren().addAll(t, valLabel, sub);
        return card;
    }

    private void exportCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Stations Catalog CSV");
        chooser.setInitialFileName("indian_railways_all_stations.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV File (*.csv)", "*.csv"));

        File file = chooser.showSaveDialog(getScene().getWindow());
        if (file != null) {
            try {
                dbService.exportToCsv(file, filteredList);
            } catch (Exception e) {
                System.err.println("Error exporting stations CSV: " + e.getMessage());
            }
        }
    }

    private void exportJson() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Stations Catalog JSON");
        chooser.setInitialFileName("indian_railways_all_stations.json");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON File (*.json)", "*.json"));

        File file = chooser.showSaveDialog(getScene().getWindow());
        if (file != null) {
            try {
                dbService.exportToJson(file, filteredList);
            } catch (Exception e) {
                System.err.println("Error exporting stations JSON: " + e.getMessage());
            }
        }
    }
}
