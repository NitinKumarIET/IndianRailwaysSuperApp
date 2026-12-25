package com.railways.superapp.ui.components;

import com.railways.superapp.model.BerthRecord;
import com.railways.superapp.model.SeatVacancyTimeline;
import com.railways.superapp.model.Station;
import com.railways.superapp.model.TrainRoute;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Visual timeline component displaying station-by-station vacancy segments along the route track.
 */
public class TimelineVisualizer extends VBox {

    private TrainRoute route;

    public TimelineVisualizer(TrainRoute route) {
        this.route = route;
        this.setSpacing(10);
        this.setPadding(new Insets(10));
    }

    public void updateRoute(TrainRoute route) {
        this.route = route;
    }

    public void setSeatTimeline(SeatVacancyTimeline timeline) {
        this.getChildren().clear();

        if (timeline == null || route == null || route.getStations().isEmpty()) {
            Label placeholder = new Label("Select a seat to view its journey vacancy timeline.");
            placeholder.setStyle("-fx-text-fill: #94a3b8; -fx-font-style: italic;");
            this.getChildren().add(placeholder);
            return;
        }

        // Header info
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        Label seatBadge = new Label(timeline.getSeatKey());
        seatBadge.setStyle("-fx-background-color: #1e293b; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-padding: 4 10 4 10; -fx-background-radius: 6px; -fx-font-size: 14px;");

        Label typeLabel = new Label(timeline.getSeatPosition());
        typeLabel.setStyle("-fx-text-fill: #475569; -fx-font-size: 13px; -fx-font-weight: bold;");

        header.getChildren().addAll(seatBadge, typeLabel);

        // Emptying summary card
        VBox summaryBox = new VBox(4);
        summaryBox.setPadding(new Insets(8, 12, 8, 12));
        summaryBox.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 8px; -fx-border-color: #e2e8f0; -fx-border-radius: 8px;");

        Label summaryTitle = new Label("STATUS & EMPTYING DETAILS:");
        summaryTitle.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #64748b;");

        Label summaryDesc = new Label(timeline.getEmptyingSummary());
        summaryDesc.setStyle("-fx-font-size: 13px; -fx-text-fill: #0f172a; -fx-font-weight: bold;");
        summaryDesc.setWrapText(true);

        summaryBox.getChildren().addAll(summaryTitle, summaryDesc);

        // Visual Station Track
        HBox trackContainer = new HBox(0);
        trackContainer.setAlignment(Pos.CENTER_LEFT);
        trackContainer.setPadding(new Insets(20, 10, 20, 10));

        List<Station> stations = route.getStations();
        for (int i = 0; i < stations.size(); i++) {
            Station st = stations.get(i);
            boolean isDepartingVacant = timeline.isVacantDepartingFrom(st.getCode());

            VBox stationNode = new VBox(4);
            stationNode.setAlignment(Pos.CENTER);
            stationNode.setPrefWidth(65);

            boolean isOriginEmptying = false;
            boolean isTerminatingOccupied = false;

            for (BerthRecord r : timeline.getRecords()) {
                if (r.getFrom().equalsIgnoreCase(st.getCode())) isOriginEmptying = true;
                if (r.getTo().equalsIgnoreCase(st.getCode())) isTerminatingOccupied = true;
            }

            Region circle = new Region();
            circle.setPrefSize(16, 16);
            if (isOriginEmptying) {
                circle.setStyle("-fx-background-color: #22c55e; -fx-background-radius: 50%; -fx-border-color: #15803d; -fx-border-width: 2.5px; -fx-border-radius: 50%;");
            } else if (isTerminatingOccupied) {
                circle.setStyle("-fx-background-color: #ef4444; -fx-background-radius: 50%; -fx-border-color: #b91c1c; -fx-border-width: 2.5px; -fx-border-radius: 50%;");
            } else if (isDepartingVacant) {
                circle.setStyle("-fx-background-color: #86efac; -fx-background-radius: 50%; -fx-border-color: #22c55e; -fx-border-width: 2px; -fx-border-radius: 50%;");
            } else {
                circle.setStyle("-fx-background-color: #e2e8f0; -fx-background-radius: 50%; -fx-border-color: #94a3b8; -fx-border-width: 1.5px; -fx-border-radius: 50%;");
            }

            Label codeLabel = new Label(st.getCode());
            codeLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

            stationNode.getChildren().addAll(circle, codeLabel);
            trackContainer.getChildren().add(stationNode);

            // Track connector line
            if (i < stations.size() - 1) {
                Region trackLine = new Region();
                trackLine.setPrefHeight(6);
                trackLine.setPrefWidth(45);
                if (isDepartingVacant) {
                    trackLine.setStyle("-fx-background-color: #22c55e; -fx-background-radius: 3px;");
                } else {
                    trackLine.setStyle("-fx-background-color: #cbd5e1; -fx-background-radius: 3px;");
                }
                trackContainer.getChildren().add(trackLine);
            }
        }

        ScrollPane scrollPane = new ScrollPane(trackContainer);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

        this.getChildren().addAll(header, summaryBox, scrollPane);
    }
}
