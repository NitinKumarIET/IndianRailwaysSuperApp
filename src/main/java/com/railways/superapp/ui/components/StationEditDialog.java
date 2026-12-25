package com.railways.superapp.ui.components;

import com.railways.superapp.model.Station;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Window;

import java.util.List;

/**
 * Modal dialog for creating a new station or editing existing platform and zone metadata.
 */
public class StationEditDialog extends Dialog<Station> {

    private final TextField nameField = new TextField();
    private final TextField codeField = new TextField();
    private final ComboBox<String> categoryCombo = new ComboBox<>();
    private final ComboBox<String> zoneCombo = new ComboBox<>();
    private final TextField divisionField = new TextField();
    private final TextField districtField = new TextField();
    private final TextField stateField = new TextField();
    private final Spinner<Integer> platformSpinner = new Spinner<>(1, 50, 2);

    public StationEditDialog(Window owner, Station existingStation, List<String> zones, List<String> categories) {
        initOwner(owner);
        initModality(Modality.APPLICATION_MODAL);
        setTitle(existingStation == null ? "Add New Station" : "Edit Station: " + existingStation.getName());
        setHeaderText(existingStation == null ? "Enter station infrastructure details" : "Update station details and platform count");

        ButtonType saveButtonType = new ButtonType(existingStation == null ? "Create" : "Save Changes", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        categoryCombo.getItems().addAll("NSG1", "NSG2", "NSG3", "NSG4", "NSG5", "NSG6", "SG1", "SG2", "SG3", "HG1", "HG2", "HG3");
        zoneCombo.getItems().addAll(zones.isEmpty() ? List.of("CR", "ER", "ECR", "ECOR", "NR", "NCR", "NER", "NFR", "NWR", "SR", "SCR", "SER", "SECR", "SWR", "WR", "WCR") : zones);

        platformSpinner.setEditable(true);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 25, 20, 25));

        int row = 0;
        grid.add(new Label("Station Name:*"), 0, row);
        nameField.setPromptText("e.g. NEW DELHI");
        grid.add(nameField, 1, row++);

        grid.add(new Label("Station Code:*"), 0, row);
        codeField.setPromptText("e.g. NDLS");
        grid.add(codeField, 1, row++);

        grid.add(new Label("Category:*"), 0, row);
        categoryCombo.setPromptText("Select Category");
        grid.add(categoryCombo, 1, row++);

        grid.add(new Label("Zone:*"), 0, row);
        zoneCombo.setPromptText("Select Zone");
        grid.add(zoneCombo, 1, row++);

        grid.add(new Label("Division:"), 0, row);
        divisionField.setPromptText("e.g. DELHI");
        grid.add(divisionField, 1, row++);

        grid.add(new Label("District:"), 0, row);
        districtField.setPromptText("e.g. CENTRAL DELHI");
        grid.add(districtField, 1, row++);

        grid.add(new Label("State:"), 0, row);
        stateField.setPromptText("e.g. DELHI");
        grid.add(stateField, 1, row++);

        grid.add(new Label("Platform Count:*"), 0, row);
        HBox platformBox = new HBox(10, platformSpinner, new Label("platforms"));
        platformBox.setAlignment(Pos.CENTER_LEFT);
        grid.add(platformBox, 1, row++);

        if (existingStation != null) {
            nameField.setText(existingStation.getName());
            codeField.setText(existingStation.getCode());
            codeField.setDisable(true); // Don't change primary code
            categoryCombo.setValue(existingStation.getCategory());
            zoneCombo.setValue(existingStation.getZone());
            divisionField.setText(existingStation.getDivision());
            districtField.setText(existingStation.getDistrict());
            stateField.setText(existingStation.getState());
            platformSpinner.getValueFactory().setValue(existingStation.getPlatformCount());
        } else {
            categoryCombo.setValue("NSG5");
            zoneCombo.setValue("NR");
            platformSpinner.getValueFactory().setValue(2);
        }

        getDialogPane().setContent(grid);

        Button saveBtn = (Button) getDialogPane().lookupButton(saveButtonType);
        saveBtn.setDefaultButton(true);

        setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String name = nameField.getText().trim();
                String code = codeField.getText().trim().toUpperCase();
                if (name.isEmpty() || code.isEmpty()) {
                    return null;
                }
                int sno = (existingStation != null) ? existingStation.getSno() : 0;
                return new Station(
                        sno,
                        name,
                        code,
                        categoryCombo.getValue() != null ? categoryCombo.getValue() : "NSG5",
                        divisionField.getText().trim(),
                        zoneCombo.getValue() != null ? zoneCombo.getValue() : "NR",
                        districtField.getText().trim(),
                        stateField.getText().trim(),
                        platformSpinner.getValue()
                );
            }
            return null;
        });
    }
}
