package com.railways.superapp.core;

import javafx.scene.Scene;

import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates light and dark Indian Railways themes across the application.
 */
public class ThemeManager {

    private boolean isDarkMode = false;
    private final List<Scene> registeredScenes = new ArrayList<>();
    private final List<ConsumerTheme> listeners = new ArrayList<>();

    @FunctionalInterface
    public interface ConsumerTheme {
        void onThemeChanged(boolean isDark);
    }

    public void registerScene(Scene scene) {
        if (scene != null && !registeredScenes.contains(scene)) {
            registeredScenes.add(scene);
            applyThemeToScene(scene);
        }
    }

    public boolean isDarkMode() {
        return isDarkMode;
    }

    public void setDarkMode(boolean darkMode) {
        this.isDarkMode = darkMode;
        for (Scene scene : registeredScenes) {
            applyThemeToScene(scene);
        }
        for (ConsumerTheme listener : listeners) {
            listener.onThemeChanged(isDarkMode);
        }
    }

    public void toggleTheme() {
        setDarkMode(!isDarkMode);
    }

    public void addThemeListener(ConsumerTheme listener) {
        listeners.add(listener);
    }

    private void applyThemeToScene(Scene scene) {
        if (scene.getRoot() != null) {
            if (isDarkMode) {
                if (!scene.getRoot().getStyleClass().contains("dark-theme")) {
                    scene.getRoot().getStyleClass().add("dark-theme");
                }
            } else {
                scene.getRoot().getStyleClass().remove("dark-theme");
            }
        }
    }
}
