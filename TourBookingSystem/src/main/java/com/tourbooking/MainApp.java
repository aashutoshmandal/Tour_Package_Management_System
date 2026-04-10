package com.tourbooking;

import com.tourbooking.database.DatabaseConnection;
import com.tourbooking.view.LoginView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * MainApp — Application Entry Point
 * -----------------------------------------------
 * The JavaFX Application class that launches the UI.
 *
 * On startup:
 *   1. Opens the MySQL connection (Singleton)
 *   2. Loads the Login screen
 *   3. Applies CSS stylesheet
 *
 * On shutdown:
 *   - Closes the database connection gracefully
 *
 * Navigation:
 *   - All screens call MainApp.navigateTo() to switch views
 *     without creating a new window each time.
 */
public class MainApp extends Application {

    /** The single primary window — shared across all views */
    public static Stage primaryStage;

    // ----------------------------------------------------------------
    // start() — Called by JavaFX when the app launches
    // ----------------------------------------------------------------
    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        try {
            // Initialise the database connection (Singleton pattern)
            // This also verifies MySQL credentials from db.properties
            System.out.println("[APP] Initializing database connection...");
            DatabaseConnection.getInstance();
            System.out.println("[APP] ✓ Database connection established");

            // Build and show the Login screen
            System.out.println("[APP] Loading Login View...");
            LoginView loginView = new LoginView();
            Scene scene = new Scene(loginView.getView(), 960, 650);
            applyCSS(scene);

            stage.setTitle("Tour Package Booking System");
            stage.setScene(scene);
            stage.setMinWidth(860);
            stage.setMinHeight(600);
            stage.setOnCloseRequest(event -> stop());
            
            System.out.println("[APP] ✓ Showing window...");
            stage.show();
            System.out.println("[APP] ✓ Application started successfully!");

        } catch (Exception e) {
            System.err.println("[APP] ✗ Error during startup: " + e.getMessage());
            e.printStackTrace();
            Platform.exit();
        }
    }

    // ----------------------------------------------------------------
    // stop() — Called by JavaFX when the window is closed
    // Releases the database connection
    // ----------------------------------------------------------------
    @Override
    public void stop() {
        DatabaseConnection.getInstance().closeConnection();
        Platform.exit();
    }

    // ----------------------------------------------------------------
    // main() — Standard Java entry point
    // ----------------------------------------------------------------
    public static void main(String[] args) {
        launch(args);
    }

    // ----------------------------------------------------------------
    // navigateTo() — Switch the visible screen without a new window
    // Called by Login → Dashboard, and Logout → Login
    // ----------------------------------------------------------------
    public static void navigateTo(Parent view, String title) {
        Scene scene = new Scene(view, primaryStage.getWidth(), primaryStage.getHeight());
        applyCSS(scene);
        primaryStage.setScene(scene);
        primaryStage.setTitle(title + " | Tour Package Booking System");
    }

    // ----------------------------------------------------------------
    // applyCSS() — Loads styles.css onto a scene
    // Gracefully skips if the file is missing
    // ----------------------------------------------------------------
    private static void applyCSS(Scene scene) {
        try {
            var res = MainApp.class.getResource("/styles.css");
            if (res != null) {
                scene.getStylesheets().add(res.toExternalForm());
            }
        } catch (Exception e) {
            System.err.println("[CSS] Could not load styles.css: " + e.getMessage());
        }
    }
}
