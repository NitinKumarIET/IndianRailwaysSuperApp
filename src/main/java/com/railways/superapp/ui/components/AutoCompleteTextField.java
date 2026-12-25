package com.railways.superapp.ui.components;

import javafx.geometry.Side;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Enhanced TextField that provides live autocomplete suggestions dropdown.
 */
public class AutoCompleteTextField<T> extends TextField {

    private final ContextMenu entriesPopup;
    private Function<String, List<T>> searchProvider;
    private Function<T, String> textConverter;
    private Consumer<T> onItemSelected;
    private boolean isUpdating = false;

    public AutoCompleteTextField() {
        super();
        this.entriesPopup = new ContextMenu();
        this.entriesPopup.getStyleClass().add("autocomplete-popup");

        textProperty().addListener((observable, oldValue, newValue) -> {
            if (isUpdating) return;
            if (getText() == null || getText().trim().isEmpty()) {
                entriesPopup.hide();
            } else if (searchProvider != null) {
                populatePopup(getText().trim());
            }
        });

        focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue) {
                entriesPopup.hide();
            }
        });
    }

    public void setSearchProvider(Function<String, List<T>> searchProvider) {
        this.searchProvider = searchProvider;
    }

    public void setTextConverter(Function<T, String> textConverter) {
        this.textConverter = textConverter;
    }

    public void setOnItemSelected(Consumer<T> onItemSelected) {
        this.onItemSelected = onItemSelected;
    }

    private void populatePopup(String query) {
        List<T> results = searchProvider.apply(query);
        if (results == null || results.isEmpty()) {
            entriesPopup.hide();
            return;
        }

        entriesPopup.getItems().clear();
        int maxEntries = Math.min(results.size(), 12);
        for (int i = 0; i < maxEntries; i++) {
            T item = results.get(i);
            String itemText = textConverter != null ? textConverter.apply(item) : item.toString();

            Label label = new Label(itemText);
            label.setMaxWidth(Double.MAX_VALUE);
            label.getStyleClass().add("autocomplete-item-label");

            CustomMenuItem menuItem = new CustomMenuItem(label, true);
            menuItem.getStyleClass().add("autocomplete-item");
            menuItem.setOnAction(actionEvent -> selectItem(item));

            entriesPopup.getItems().add(menuItem);
        }

        if (!entriesPopup.isShowing() && getScene() != null && getScene().getWindow() != null) {
            entriesPopup.show(AutoCompleteTextField.this, Side.BOTTOM, 0, 0);
        }
    }

    public void selectItem(T item) {
        isUpdating = true;
        String text = textConverter != null ? textConverter.apply(item) : item.toString();
        setText(text);
        positionCaret(text.length());
        isUpdating = false;

        entriesPopup.hide();
        if (onItemSelected != null) {
            onItemSelected.accept(item);
        }
    }

    public void hidePopup() {
        entriesPopup.hide();
    }
}
