package com.railways.superapp;

import com.railways.superapp.core.AppContext;
import com.railways.superapp.ui.SuperAppMainWindow;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Main JavaFX Application lifecycle entry point for Indian Railways SuperApp.
 */
public class SuperApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        SuperAppMainWindow mainWindow = new SuperAppMainWindow();

        Scene scene = new Scene(mainWindow, 1360, 860);

        URL cssUrl = getClass().getResource("/css/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        } else {
            System.err.println("Warning: /css/styles.css not found in classpath.");
        }

        // Register with ThemeManager for live theme switching
        AppContext.getInstance().getThemeManager().registerScene(scene);

        primaryStage.setTitle("Indian Railways SuperApp | RailPulse Enterprise Operations Suite");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(720);

        primaryStage.setOnCloseRequest(e -> {
            System.exit(0);
        });

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
