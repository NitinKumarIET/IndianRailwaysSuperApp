package com.railways.superapp.ui.components;

import com.railways.superapp.model.SeatVacancyTimeline;
import com.railways.superapp.service.vacantberth.VacantBerthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.*;

import java.util.function.Consumer;

/**
 * Visual interactive seat map for Indian Railways AC Chair Car coaches (78 seats, 3x2 seating).
 */
public class CoachSeatMap extends VBox {

    private final VacantBerthService service;
    private String currentCoach = "C1";
    private String queryFrom = "LKO";
    private String queryTo = "CNB";
    private Consumer<SeatVacancyTimeline> onSeatSelected;

    private final GridPane gridPane;

    public CoachSeatMap(VacantBerthService service) {
        this.service = service;
        this.setSpacing(12);
        this.setPadding(new Insets(15));
        this.getStyleClass().add("coach-seat-map-container");

        // Legend bar
        HBox legend = createLegend();

        // Seat Grid
        gridPane = new GridPane();
        gridPane.setHgap(8);
        gridPane.setVgap(8);
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setPadding(new Insets(10));

        ScrollPane scrollPane = new ScrollPane(gridPane);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        this.getChildren().addAll(legend, scrollPane);

        render();
    }

    public void setOnSeatSelected(Consumer<SeatVacancyTimeline> onSeatSelected) {
        this.onSeatSelected = onSeatSelected;
    }

    public void updateView(String coach, String from, String to) {
        this.currentCoach = coach != null ? coach : "C1";
        this.queryFrom = from;
        this.queryTo = to;
        render();
    }

    private HBox createLegend() {
        HBox legend = new HBox(20);
        legend.setAlignment(Pos.CENTER);
        legend.setPadding(new Insets(8, 12, 8, 12));
        legend.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 8px; -fx-border-color: #cbd5e1; -fx-border-radius: 8px;");

        legend.getChildren().addAll(
                createLegendItem("#22c55e", "Vacant on Selected Journey (From ➔ To)"),
                createLegendItem("#f59e0b", "Vacant on Other Segments"),
                createLegendItem("#94a3b8", "Occupied Throughout")
        );
        return legend;
    }

    private HBox createLegendItem(String colorHex, String labelText) {
        HBox item = new HBox(8);
        item.setAlignment(Pos.CENTER_LEFT);

        Region colorBox = new Region();
        colorBox.setPrefSize(16, 16);
        colorBox.setStyle(String.format("-fx-background-color: %s; -fx-background-radius: 4px;", colorHex));

        Label label = new Label(labelText);
        label.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #334155;");

        item.getChildren().addAll(colorBox, label);
        return item;
    }

    public void render() {
        gridPane.getChildren().clear();

        // Chair Car Header (Window | Middle | Aisle | GANGWAY | Aisle | Window)
        Label rowLbl = new Label("Row");
        rowLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
        gridPane.add(rowLbl, 0, 0);

        Label w1Lbl = new Label("Window");
        w1Lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
        gridPane.add(w1Lbl, 1, 0);

        Label m1Lbl = new Label("Middle");
        m1Lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
        gridPane.add(m1Lbl, 2, 0);

        Label a1Lbl = new Label("Aisle");
        a1Lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
        gridPane.add(a1Lbl, 3, 0);

        Region gangwayHeader = new Region();
        gangwayHeader.setPrefWidth(24);
        gridPane.add(gangwayHeader, 4, 0);

        Label a2Lbl = new Label("Aisle");
        a2Lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
        gridPane.add(a2Lbl, 5, 0);

        Label w2Lbl = new Label("Window");
        w2Lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");
        gridPane.add(w2Lbl, 6, 0);

        // 78 seats: 15 full rows of 5 seats = 75 seats, Row 16 has 3 seats (76, 77, 78)
        int currentBerth = 1;
        for (int row = 1; row <= 16; row++) {
            Label rowNum = new Label("R" + row);
            rowNum.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #94a3b8;");
            gridPane.add(rowNum, 0, row);

            int seatsInThisRow = (row == 16) ? 3 : 5;
            for (int col = 0; col < seatsInThisRow; col++) {
                if (currentBerth > 78) break;

                final int berthNo = currentBerth;
                SeatVacancyTimeline timeline = service.getSeatTimeline(currentCoach, berthNo);

                boolean journeyVacant = timeline != null && queryFrom != null && queryTo != null
                        && timeline.isVacantForSegment(queryFrom, queryTo);
                boolean partialVacant = timeline != null && !timeline.getRecords().isEmpty() && !journeyVacant;

                VBox seatCard = createSeatCard(berthNo, journeyVacant, partialVacant);
                seatCard.setOnMouseClicked(e -> {
                    if (onSeatSelected != null && timeline != null) {
                        onSeatSelected.accept(timeline);
                    }
                });

                // Columns: 1=Window, 2=Middle, 3=Aisle, 4=Gangway, 5=Aisle, 6=Window
                int gridCol = switch (col) {
                    case 0 -> 1;
                    case 1 -> 2;
                    case 2 -> 3;
                    case 3 -> 5;
                    case 4 -> 6;
                    default -> 1;
                };

                gridPane.add(seatCard, gridCol, row);
                currentBerth++;
            }

            // Gangway separator
            Region gangway = new Region();
            gangway.setPrefWidth(24);
            gridPane.add(gangway, 4, row);
        }
    }

    private VBox createSeatCard(int berthNo, boolean journeyVacant, boolean partialVacant) {
        VBox card = new VBox(2);
        card.setAlignment(Pos.CENTER);
        card.setPrefSize(56, 42);

        String bgColor;
        String borderColor;
        String textColor;

        if (journeyVacant) {
            bgColor = "#22c55e"; // Bright green
            borderColor = "#16a34a";
            textColor = "#ffffff";
        } else if (partialVacant) {
            bgColor = "#f59e0b"; // Amber
            borderColor = "#d97706";
            textColor = "#ffffff";
        } else {
            bgColor = "#f8fafc"; // Slate / unoccupied
            borderColor = "#cbd5e1";
            textColor = "#475569";
        }

        card.setStyle(String.format(
                "-fx-background-color: %s; -fx-border-color: %s; -fx-border-width: 1.5px; " +
                "-fx-background-radius: 6px; -fx-border-radius: 6px; -fx-cursor: hand;",
                bgColor, borderColor));

        Label numLbl = new Label(String.valueOf(berthNo));
        numLbl.setStyle(String.format("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: %s;", textColor));

        int mod = berthNo % 5;
        String typeStr = switch (mod) {
            case 1, 0 -> "WIN";
            case 2 -> "MID";
            case 3, 4 -> "AIS";
            default -> "ST";
        };
        Label typeLbl = new Label(typeStr);
        typeLbl.setStyle(String.format("-fx-font-size: 9px; -fx-text-fill: %s;", textColor));

        card.getChildren().addAll(numLbl, typeLbl);

        Tooltip tooltip = new Tooltip(String.format("Seat %s-%d (%s)\n%s",
                currentCoach, berthNo, typeStr,
                journeyVacant ? "🟢 Vacant for selected journey!" :
                partialVacant ? "🟡 Vacant on other station segments" : "⚪ Occupied throughout"));
        Tooltip.install(card, tooltip);

        return card;
    }
}
