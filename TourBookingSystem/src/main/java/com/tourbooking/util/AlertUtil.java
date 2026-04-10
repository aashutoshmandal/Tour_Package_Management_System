package com.tourbooking.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;

/**
 * AlertUtil — Static Helper for JavaFX Dialogs
 * -----------------------------------------------
 * Provides convenience methods to show standardised
 * alert dialogs throughout the application.
 *
 * Methods:
 *   - showInfo()    : green info dialog
 *   - showError()   : red error dialog
 *   - showWarning() : orange warning dialog
 *   - showConfirm() : yes/no confirmation dialog, returns boolean
 */
public class AlertUtil {

    /**
     * Shows an information dialog (e.g. "Booking confirmed!")
     * @param title   Window title
     * @param message Body message
     */
    public static void showInfo(String title, String message) {
        show(Alert.AlertType.INFORMATION, title, message);
    }

    /**
     * Shows an error dialog (e.g. "Login failed.")
     * @param title   Window title
     * @param message Body message
     */
    public static void showError(String title, String message) {
        show(Alert.AlertType.ERROR, title, message);
    }

    /**
     * Shows a warning dialog (e.g. "Please fill all fields.")
     * @param title   Window title
     * @param message Body message
     */
    public static void showWarning(String title, String message) {
        show(Alert.AlertType.WARNING, title, message);
    }

    /**
     * Shows a confirmation dialog with OK / Cancel buttons.
     * @param title   Window title
     * @param message Body message
     * @return true if user clicked OK, false if Cancel
     */
    public static boolean showConfirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /** Internal helper: creates and shows a blocking dialog */
    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
