package com.tourbooking.view;

import com.tourbooking.MainApp;
import com.tourbooking.dao.BookingDAO;
import com.tourbooking.dao.TourPackageDAO;
import com.tourbooking.model.Booking;
import com.tourbooking.model.Customer;
import com.tourbooking.model.TourPackage;
import com.tourbooking.util.AlertUtil;
import com.tourbooking.util.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * CustomerDashboardView — MVC View Layer
 * -----------------------------------------------
 * Main interface for logged-in customers.
 *
 * Tabs:
 *   1. Browse Packages — search, view details, book
 *   2. My Bookings     — view and cancel own bookings
 *   3. My Profile      — account info and stats
 *
 * Uses JavaFX TableView with PropertyValueFactory
 * (requires public getters in model classes).
 */
public class CustomerDashboardView {

    /** DAO instances for database access */
    private final TourPackageDAO packageDAO = new TourPackageDAO();
    private final BookingDAO     bookingDAO = new BookingDAO();

    /** Root layout — header top, sidebar left, tabs centre */
    private final BorderPane root = new BorderPane();

    /** Tab pane — navigation is also wired through the sidebar buttons */
    private TabPane tabPane;

    // ----------------------------------------------------------------
    // Constructor — builds all sections
    // ----------------------------------------------------------------
    public CustomerDashboardView() {
        root.setTop(buildHeader());
        root.setLeft(buildSidebar());
        tabPane = buildTabPane();
        root.setCenter(tabPane);
    }

    // ================================================================
    // HEADER
    // ================================================================
    private HBox buildHeader() {
        HBox header = new HBox(12);
        header.setPadding(new Insets(13, 20, 13, 20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #1a237e;");

        Label logo = new Label("🌍  Tour Package Booking System");
        logo.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Show the logged-in customer's name
        Customer cu = (Customer) Session.getCurrentUser();
        Label userLbl = new Label("👤  " + cu.getName());
        userLbl.setStyle("-fx-text-fill: #c5cae9; -fx-font-size: 13px;");

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
            "-fx-background-color: #c62828; -fx-text-fill: white;" +
            "-fx-background-radius: 5; -fx-padding: 5 14; -fx-cursor: hand;"
        );
        // Clear session and go back to login screen
        logoutBtn.setOnAction(e -> {
            Session.logout();
            MainApp.navigateTo(new LoginView().getView(), "Login");
        });

        header.getChildren().addAll(logo, spacer, userLbl, logoutBtn);
        return header;
    }

    // ================================================================
    // SIDEBAR — mirrors the tab navigation
    // ================================================================
    private VBox buildSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.setPadding(new Insets(20, 10, 20, 10));
        sidebar.setStyle("-fx-background-color: #283593; -fx-pref-width: 190;");

        Label menuTitle = new Label("MENU");
        menuTitle.setStyle(
            "-fx-text-fill: #90caf9; -fx-font-size: 11px;" +
            "-fx-font-weight: bold; -fx-padding: 0 0 8 8;"
        );
        sidebar.getChildren().add(menuTitle);

        // Each button selects the corresponding tab
        String[] labels = {"🏖️  Browse Packages", "📋  My Bookings", "👤  My Profile"};
        for (int i = 0; i < labels.length; i++) {
            int idx = i;
            Button btn = sidebarButton(labels[i]);
            btn.setOnAction(e -> tabPane.getSelectionModel().select(idx));
            sidebar.getChildren().add(btn);
        }
        return sidebar;
    }

    /** Creates a styled sidebar navigation button */
    private Button sidebarButton(String text) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        String normal = "-fx-background-color: transparent; -fx-text-fill: #e8eaf6;" +
                        "-fx-font-size: 13px; -fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 10 12; -fx-background-radius: 6; -fx-cursor: hand;";
        String hovered = "-fx-background-color: #3949ab; -fx-text-fill: white;" +
                         "-fx-font-size: 13px; -fx-alignment: CENTER_LEFT;" +
                         "-fx-padding: 10 12; -fx-background-radius: 6; -fx-cursor: hand;";
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(hovered));
        b.setOnMouseExited(e -> b.setStyle(normal));
        return b;
    }

    // ================================================================
    // TAB PANE — three main sections
    // ================================================================
    private TabPane buildTabPane() {
        TabPane tp = new TabPane();
        tp.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tp.getTabs().addAll(
            buildBrowseTab(),
            buildMyBookingsTab(),
            buildProfileTab()
        );
        return tp;
    }

    // ================================================================
    // TAB 1: BROWSE PACKAGES
    // ================================================================
    private Tab buildBrowseTab() {
        Tab tab = new Tab("🏖️  Browse Packages");
        VBox content = new VBox(14);
        content.setPadding(new Insets(18));

        // ── Search bar ──
        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        TextField searchField = new TextField();
        searchField.setPromptText("Search by package name or destination…");
        searchField.setPrefWidth(300);
        Button searchBtn = makeBtn("🔍 Search", "btn-primary");
        Button clearBtn  = makeBtn("Clear", "btn-secondary");
        searchBar.getChildren().addAll(new Label("Search:"), searchField, searchBtn, clearBtn);

        // ── Packages table ──
        TableView<TourPackage> table = buildPackageTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setItems(FXCollections.observableArrayList(packageDAO.getAvailablePackages()));

        // ── Detail + booking panel (right side of split) ──
        VBox detailPanel = new VBox(10);
        detailPanel.setPadding(new Insets(14));
        detailPanel.setStyle("-fx-background-color: #e8eaf6; -fx-background-radius: 8;");
        Label hint = new Label("← Select a package to view details and book.");
        hint.setStyle("-fx-text-fill: #666;");
        detailPanel.getChildren().add(hint);

        // When user clicks a row, show details and booking controls
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, pkg) -> {
            if (pkg == null) return;
            detailPanel.getChildren().clear();

            // Package title
            Label titleLbl = new Label(pkg.getTitle());
            titleLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
            titleLbl.setStyle("-fx-text-fill: #1a237e;");

            // Package info rows
            VBox info = new VBox(6,
                infoRow("📍 Destination",  pkg.getDestination()),
                infoRow("🕒 Duration",     pkg.getDuration() + " days"),
                infoRow("💰 Price",        String.format("$%.2f per person", pkg.getPrice())),
                infoRow("🏨 Hotel",        nvl(pkg.getHotel())),
                infoRow("🚌 Transport",    nvl(pkg.getTransportation())),
                infoRow("🪑 Seats Left",   String.valueOf(pkg.getRemainingSeats()))
            );

            // Description paragraph
            Label descLbl = new Label(nvl(pkg.getDescription()));
            descLbl.setWrapText(true);
            descLbl.setStyle("-fx-text-fill: #555;");

            // Booking controls
            HBox bookingRow = new HBox(10);
            bookingRow.setAlignment(Pos.CENTER_LEFT);
            Label personsLbl = new Label("Persons:");
            // Spinner: min=1, max=remaining seats, default=1
            Spinner<Integer> spinner = new Spinner<>(1, Math.max(1, pkg.getRemainingSeats()), 1);
            spinner.setPrefWidth(80);

            Button bookBtn = makeBtn("📅 Book This Package", "btn-success");
            bookBtn.setDisable(!pkg.checkAvailability()); // disable if FULL

            // Total price label — updates live with spinner
            Label totalLbl = new Label(String.format("Total: $%.2f", pkg.getPrice()));
            totalLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #1a237e; -fx-font-size: 14px;");

            spinner.valueProperty().addListener((o, ov, nv) ->
                totalLbl.setText(String.format("Total: $%.2f", nv * pkg.getPrice())));

            // Book button action
            bookBtn.setOnAction(e -> {
                int persons = spinner.getValue();
                double total = persons * pkg.getPrice();

                // Confirm before booking
                boolean confirmed = AlertUtil.showConfirm("Confirm Booking",
                    String.format("Book '%s' for %d person(s)?\nTotal Amount: $%.2f",
                        pkg.getTitle(), persons, total));
                if (!confirmed) return;

                Customer cu = (Customer) Session.getCurrentUser();
                Booking booking = new Booking(cu.getUserId(), pkg.getPackageId(), persons, pkg.getPrice());

                if (bookingDAO.createBooking(booking)) {
                    // Update package booking count in DB
                    packageDAO.incrementBookingCount(pkg.getPackageId());
                    AlertUtil.showInfo("Booking Confirmed! ✅",
                        "Your booking has been confirmed.\nDate: " + booking.getBookingDate() +
                        "\nTotal Paid: $" + String.format("%.2f", total));
                    // Refresh the packages table
                    table.setItems(FXCollections.observableArrayList(packageDAO.getAvailablePackages()));
                    detailPanel.getChildren().setAll(hint);
                } else {
                    AlertUtil.showError("Booking Failed",
                        "Could not complete booking. Please try again.");
                }
            });

            bookingRow.getChildren().addAll(personsLbl, spinner, bookBtn, totalLbl);
            detailPanel.getChildren().addAll(titleLbl, info, descLbl, new Separator(), bookingRow);
        });

        // Search action
        searchBtn.setOnAction(e -> {
            String query = searchField.getText().toLowerCase().trim();
            List<TourPackage> all = packageDAO.getAvailablePackages();
            if (!query.isEmpty()) {
                all = all.stream().filter(p ->
                    p.getTitle().toLowerCase().contains(query) ||
                    p.getDestination().toLowerCase().contains(query)
                ).toList();
            }
            table.setItems(FXCollections.observableArrayList(all));
        });

        // Clear search
        clearBtn.setOnAction(e -> {
            searchField.clear();
            table.setItems(FXCollections.observableArrayList(packageDAO.getAvailablePackages()));
        });

        // Split: table on left (60%), detail on right (40%)
        SplitPane splitPane = new SplitPane(table, detailPanel);
        splitPane.setDividerPositions(0.58);
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        content.getChildren().addAll(searchBar, splitPane);
        tab.setContent(content);
        return tab;
    }

    /** Builds the tour packages TableView with all columns */
    private TableView<TourPackage> buildPackageTable() {
        TableView<TourPackage> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<TourPackage, String> titleCol = new TableColumn<>("Package Name");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<TourPackage, String> destCol = new TableColumn<>("Destination");
        destCol.setCellValueFactory(new PropertyValueFactory<>("destination"));

        TableColumn<TourPackage, Integer> durCol = new TableColumn<>("Days");
        durCol.setCellValueFactory(new PropertyValueFactory<>("duration"));
        durCol.setMaxWidth(60);

        // Format price as "$1,500.00"
        TableColumn<TourPackage, Double> priceCol = new TableColumn<>("Price (USD)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("$%.2f", v));
            }
        });

        // Colour-coded status column
        TableColumn<TourPackage, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle("AVAILABLE".equals(v)
                    ? "-fx-text-fill: #2e7d32; -fx-font-weight: bold;"
                    : "-fx-text-fill: #c62828; -fx-font-weight: bold;");
            }
        });

        // Remaining seats column (derived field)
        TableColumn<TourPackage, String> seatsCol = new TableColumn<>("Seats Left");
        seatsCol.setCellValueFactory(p ->
            new SimpleStringProperty(String.valueOf(p.getValue().getRemainingSeats())));
        seatsCol.setMaxWidth(85);

        table.getColumns().addAll(titleCol, destCol, durCol, priceCol, statusCol, seatsCol);
        return table;
    }

    // ================================================================
    // TAB 2: MY BOOKINGS
    // ================================================================
    private Tab buildMyBookingsTab() {
        Tab tab = new Tab("📋  My Bookings");
        VBox content = new VBox(14);
        content.setPadding(new Insets(18));

        Label pageTitle = new Label("My Bookings");
        pageTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        pageTitle.setStyle("-fx-text-fill: #1a237e;");

        // Bookings table
        TableView<Booking> table = buildBookingsTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        Customer cu = (Customer) Session.getCurrentUser();
        // LinkedList from BookingDAO — converted to ObservableList for TableView
        table.setItems(FXCollections.observableArrayList(
            bookingDAO.getBookingsByCustomer(cu.getUserId())));

        // Cancel and Refresh buttons
        Button cancelBtn  = makeBtn("❌  Cancel Booking", "btn-danger");
        Button refreshBtn = makeBtn("🔄  Refresh", "btn-secondary");
        cancelBtn.setDisable(true); // enabled only when a confirmed booking is selected

        // Enable cancel only for CONFIRMED bookings
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, b) ->
            cancelBtn.setDisable(b == null || !"CONFIRMED".equals(b.getStatus())));

        // Cancel booking action
        cancelBtn.setOnAction(e -> {
            Booking selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;

            boolean confirmed = AlertUtil.showConfirm("Cancel Booking",
                "Cancel Booking #" + selected.getBookingId() +
                " for '" + selected.getPackageTitle() + "'?");
            if (!confirmed) return;

            if (bookingDAO.cancelBooking(selected.getBookingId())) {
                // Decrement the package's booking counter
                packageDAO.decrementBookingCount(selected.getPackageId());
                AlertUtil.showInfo("Cancelled", "Booking has been cancelled successfully.");
                // Refresh the table
                table.setItems(FXCollections.observableArrayList(
                    bookingDAO.getBookingsByCustomer(cu.getUserId())));
            } else {
                AlertUtil.showError("Error", "Could not cancel the booking.");
            }
        });

        refreshBtn.setOnAction(e ->
            table.setItems(FXCollections.observableArrayList(
                bookingDAO.getBookingsByCustomer(cu.getUserId()))));

        HBox btnBar = new HBox(10, cancelBtn, refreshBtn);
        content.getChildren().addAll(pageTitle, table, btnBar);
        tab.setContent(content);
        return tab;
    }

    /** Builds the bookings TableView with all columns */
    private TableView<Booking> buildBookingsTable() {
        TableView<Booking> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<Booking, Integer> idCol = new TableColumn<>("Booking #");
        idCol.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        idCol.setMaxWidth(90);

        TableColumn<Booking, String> pkgCol = new TableColumn<>("Package");
        pkgCol.setCellValueFactory(new PropertyValueFactory<>("packageTitle"));

        TableColumn<Booking, String> destCol = new TableColumn<>("Destination");
        destCol.setCellValueFactory(new PropertyValueFactory<>("destination"));

        TableColumn<Booking, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("bookingDate"));

        TableColumn<Booking, Integer> personsCol = new TableColumn<>("Persons");
        personsCol.setCellValueFactory(new PropertyValueFactory<>("numberOfPersons"));
        personsCol.setMaxWidth(75);

        TableColumn<Booking, Double> amtCol = new TableColumn<>("Total");
        amtCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        amtCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("$%.2f", v));
            }
        });

        // Colour-coded status
        TableColumn<Booking, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle(switch (v) {
                    case "CONFIRMED"  -> "-fx-text-fill: #2e7d32; -fx-font-weight: bold;";
                    case "CANCELLED"  -> "-fx-text-fill: #c62828; -fx-font-weight: bold;";
                    default           -> "-fx-text-fill: #e65100; -fx-font-weight: bold;";
                });
            }
        });

        table.getColumns().addAll(idCol, pkgCol, destCol, dateCol, personsCol, amtCol, statusCol);
        return table;
    }

    // ================================================================
    // TAB 3: MY PROFILE
    // ================================================================
    private Tab buildProfileTab() {
        Tab tab = new Tab("👤  My Profile");
        VBox content = new VBox(16);
        content.setPadding(new Insets(28));

        Customer cu = (Customer) Session.getCurrentUser();

        Label pageTitle = new Label("My Profile");
        pageTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        pageTitle.setStyle("-fx-text-fill: #1a237e;");

        // Profile info card
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setMaxWidth(480);
        card.setStyle(
            "-fx-background-color: #e8eaf6;" +
            "-fx-background-radius: 10;"
        );
        card.getChildren().addAll(
            profileRow("Full Name",    cu.getName()),
            profileRow("Email",        cu.getEmail()),
            profileRow("Phone",        nvl(cu.getPhone())),
            profileRow("Address",      nvl(cu.getAddress())),
            profileRow("Account Type", "Customer")
        );

        // Statistics card
        int totalBookings = bookingDAO.getBookingsByCustomer(cu.getUserId()).size();
        long confirmedCount = bookingDAO.getBookingsByCustomer(cu.getUserId())
            .stream().filter(b -> "CONFIRMED".equals(b.getStatus())).count();

        VBox statsCard = new VBox(8);
        statsCard.setPadding(new Insets(16));
        statsCard.setMaxWidth(480);
        statsCard.setStyle(
            "-fx-background-color: #c5cae9;" +
            "-fx-background-radius: 8;"
        );
        Label statsTitle = new Label("📊  My Statistics");
        statsTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        statsCard.getChildren().addAll(
            statsTitle,
            profileRow("Total Bookings",     String.valueOf(totalBookings)),
            profileRow("Active Bookings",    String.valueOf(confirmedCount))
        );

        content.getChildren().addAll(pageTitle, card, statsCard);
        tab.setContent(content);
        return tab;
    }

    // ================================================================
    // Shared UI Helpers
    // ================================================================

    /** Two-column info row for the package detail panel */
    private HBox infoRow(String label, String value) {
        Label lbl = new Label(label + ":");
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #333; -fx-min-width: 110;");
        Label val = new Label(value);
        val.setStyle("-fx-text-fill: #555;");
        return new HBox(8, lbl, val);
    }

    /** Two-column row for the profile card */
    private HBox profileRow(String label, String value) {
        Label lbl = new Label(label + ":");
        lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #333; -fx-min-width: 120;");
        Label val = new Label(value);
        val.setStyle("-fx-text-fill: #555;");
        return new HBox(10, lbl, val);
    }

    /** Returns "Not set" if the value is null or empty */
    private String nvl(String value) {
        return (value == null || value.isEmpty()) ? "Not set" : value;
    }

    /** Creates a styled button */
    private Button makeBtn(String text, String styleClass) {
        Button b = new Button(text);
        b.getStyleClass().add(styleClass);
        return b;
    }

    /** Returns the root Parent node for scene mounting */
    public Parent getView() {
        return root;
    }
}
