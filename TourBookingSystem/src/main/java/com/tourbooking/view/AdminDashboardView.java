package com.tourbooking.view;

import com.tourbooking.MainApp;
import com.tourbooking.dao.BookingDAO;
import com.tourbooking.dao.TourPackageDAO;
import com.tourbooking.dao.UserDAO;
import com.tourbooking.model.Booking;
import com.tourbooking.model.Customer;
import com.tourbooking.model.TourPackage;
import com.tourbooking.util.AlertUtil;
import com.tourbooking.util.Session;
import com.tourbooking.validation.InputValidator;
import com.tourbooking.validation.InputValidator.ValidationResult;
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
 * AdminDashboardView — MVC View Layer
 * -----------------------------------------------
 * Full administration interface.
 *
 * Tabs:
 *   1. Dashboard        — live stats overview
 *   2. Manage Packages  — full CRUD with validation
 *   3. All Bookings     — system-wide bookings report
 *   4. Customers        — registered customer list
 *
 * Validation is applied in the Add/Edit package form:
 *   - Title       : required, min 3 chars
 *   - Destination : required, must contain letters
 *   - Duration    : positive integer
 *   - Price       : positive decimal
 *   - Capacity    : positive integer
 */
public class AdminDashboardView {

    /** DAO instances for all database operations */
    private final TourPackageDAO packageDAO = new TourPackageDAO();
    private final BookingDAO     bookingDAO = new BookingDAO();
    private final UserDAO        userDAO    = new UserDAO();

    /** Root layout */
    private final BorderPane root = new BorderPane();

    /** Tab pane — wired from sidebar buttons */
    private TabPane tabPane;

    // ----------------------------------------------------------------
    // Constructor
    // ----------------------------------------------------------------
    public AdminDashboardView() {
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
        header.setStyle("-fx-background-color: #b71c1c;"); // deep red for admin

        Label logo = new Label("🛡️  Admin Panel — Tour Package Booking System");
        logo.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 15px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLbl = new Label("👤  " + Session.getCurrentUser().getName());
        userLbl.setStyle("-fx-text-fill: #ffcdd2;");

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
            "-fx-background-color: #7f0000; -fx-text-fill: white;" +
            "-fx-background-radius: 5; -fx-padding: 5 14; -fx-cursor: hand;"
        );
        logoutBtn.setOnAction(e -> {
            Session.logout();
            MainApp.navigateTo(new LoginView().getView(), "Login");
        });

        header.getChildren().addAll(logo, spacer, userLbl, logoutBtn);
        return header;
    }

    // ================================================================
    // SIDEBAR
    // ================================================================
    private VBox buildSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.setPadding(new Insets(20, 10, 20, 10));
        sidebar.setStyle("-fx-background-color: #c62828; -fx-pref-width: 190;");

        Label menuTitle = new Label("ADMIN MENU");
        menuTitle.setStyle(
            "-fx-text-fill: #ffcdd2; -fx-font-size: 11px;" +
            "-fx-font-weight: bold; -fx-padding: 0 0 8 8;"
        );
        sidebar.getChildren().add(menuTitle);

        String[] items = {
            "📊  Dashboard",
            "🏖️  Manage Packages",
            "📋  All Bookings",
            "👥  Customers"
        };
        for (int i = 0; i < items.length; i++) {
            int idx = i;
            Button btn = sidebarButton(items[i]);
            btn.setOnAction(e -> tabPane.getSelectionModel().select(idx));
            sidebar.getChildren().add(btn);
        }
        return sidebar;
    }

    private Button sidebarButton(String text) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        String normal  = "-fx-background-color: transparent; -fx-text-fill: #ffebee;" +
                         "-fx-font-size: 13px; -fx-alignment: CENTER_LEFT;" +
                         "-fx-padding: 10 12; -fx-background-radius: 6; -fx-cursor: hand;";
        String hovered = "-fx-background-color: #e53935; -fx-text-fill: white;" +
                         "-fx-font-size: 13px; -fx-alignment: CENTER_LEFT;" +
                         "-fx-padding: 10 12; -fx-background-radius: 6; -fx-cursor: hand;";
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(hovered));
        b.setOnMouseExited(e -> b.setStyle(normal));
        return b;
    }

    // ================================================================
    // TAB PANE
    // ================================================================
    private TabPane buildTabPane() {
        TabPane tp = new TabPane();
        tp.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tp.getTabs().addAll(
            buildDashboardTab(),
            buildManagePackagesTab(),
            buildAllBookingsTab(),
            buildCustomersTab()
        );
        return tp;
    }

    // ================================================================
    // TAB 1: DASHBOARD — live stats
    // ================================================================
    private Tab buildDashboardTab() {
        Tab tab = new Tab("📊  Dashboard");
        VBox content = new VBox(20);
        content.setPadding(new Insets(24));

        Label pageTitle = new Label("System Overview");
        pageTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        pageTitle.setStyle("-fx-text-fill: #b71c1c;");

        // Fetch live counts from the database
        int    totalBookings  = bookingDAO.getTotalBookingCount();
        double totalRevenue   = bookingDAO.getTotalRevenue();
        int    totalPackages  = packageDAO.getAllPackages().size();
        int    totalCustomers = userDAO.getAllCustomers().size();

        // Stat cards row
        HBox statsRow = new HBox(15);
        statsRow.getChildren().addAll(
            statCard("📋  Bookings",   String.valueOf(totalBookings),          "#1565c0"),
            statCard("💰  Revenue",    String.format("$%.0f", totalRevenue),   "#2e7d32"),
            statCard("🏖️  Packages",   String.valueOf(totalPackages),          "#f57f17"),
            statCard("👥  Customers",  String.valueOf(totalCustomers),          "#6a1b9a")
        );

        // Recent bookings preview
        Label recentTitle = new Label("Recent Bookings");
        recentTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));

        TableView<Booking> recentTable = buildBookingsTable();
        List<Booking> all = bookingDAO.getAllBookings();
        // Show only the latest 8 bookings on the dashboard
        recentTable.setItems(FXCollections.observableArrayList(
            all.subList(0, Math.min(8, all.size()))
        ));
        recentTable.setPrefHeight(220);

        content.getChildren().addAll(pageTitle, statsRow, recentTitle, recentTable);
        tab.setContent(new ScrollPane(content));
        return tab;
    }

    /** Creates a coloured stat card for the dashboard */
    private VBox statCard(String label, String value, String colour) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(18));
        card.setAlignment(Pos.CENTER);
        card.setMinWidth(155);
        card.setStyle("-fx-background-color: " + colour + "; -fx-background-radius: 10;");
        HBox.setHgrow(card, Priority.ALWAYS);

        Label valLbl = new Label(value);
        valLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        valLbl.setStyle("-fx-text-fill: white;");

        Label nameLbl = new Label(label);
        nameLbl.setStyle("-fx-text-fill: rgba(255,255,255,0.85); -fx-font-size: 13px;");

        card.getChildren().addAll(valLbl, nameLbl);
        return card;
    }

    // ================================================================
    // TAB 2: MANAGE PACKAGES — full CRUD with validation
    // ================================================================
    private Tab buildManagePackagesTab() {
        Tab tab = new Tab("🏖️  Manage Packages");
        VBox content = new VBox(14);
        content.setPadding(new Insets(18));

        Label pageTitle = new Label("Manage Tour Packages");
        pageTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        pageTitle.setStyle("-fx-text-fill: #b71c1c;");

        // ── Packages table ──
        TableView<TourPackage> table = buildPackageTable();
        table.setItems(FXCollections.observableArrayList(packageDAO.getAllPackages()));
        VBox.setVgrow(table, Priority.ALWAYS);

        // ── Form fields (right panel) ──
        // We use a holder array so lambdas can access them
        TextField[]  fields     = new TextField[7];    // [title, dest, dur, price, hotel, transport, capacity]
        TextArea[]   descHolder = new TextArea[1];      // [description]
        Label[]      errors     = new Label[7];         // one error label per field

        VBox formPanel = buildPackageForm(fields, descHolder, errors);

        // ── Action buttons ──
        Button addBtn    = makeBtn("➕  Add New",        "btn-success");
        Button editBtn   = makeBtn("✏️  Update Selected", "btn-primary");
        Button deleteBtn = makeBtn("🗑️  Delete Selected", "btn-danger");
        Button clearBtn  = makeBtn("Clear Form",          "btn-secondary");

        editBtn.setDisable(true);
        deleteBtn.setDisable(true);

        // When a row is selected, populate the form with that package's data
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, pkg) -> {
            editBtn.setDisable(pkg == null);
            deleteBtn.setDisable(pkg == null);
            if (pkg != null) {
                fields[0].setText(pkg.getTitle());
                fields[1].setText(pkg.getDestination());
                fields[2].setText(String.valueOf(pkg.getDuration()));
                fields[3].setText(String.valueOf(pkg.getPrice()));
                fields[4].setText(nvl(pkg.getHotel()));
                fields[5].setText(nvl(pkg.getTransportation()));
                fields[6].setText(String.valueOf(pkg.getMaxCapacity()));
                descHolder[0].setText(nvl(pkg.getDescription()));
                // Clear any stale error labels
                for (Label err : errors) if (err != null) err.setText("");
            }
        });

        // ── ADD button action ──
        addBtn.setOnAction(e -> {
            TourPackage pkg = validateAndBuildPackage(fields, descHolder, errors, null);
            if (pkg == null) return; // validation failed
            if (packageDAO.addPackage(pkg)) {
                AlertUtil.showInfo("Success", "Package added successfully.");
                table.setItems(FXCollections.observableArrayList(packageDAO.getAllPackages()));
                clearForm(fields, descHolder, errors);
            } else {
                AlertUtil.showError("Error", "Failed to add package.");
            }
        });

        // ── EDIT/UPDATE button action ──
        editBtn.setOnAction(e -> {
            TourPackage selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            TourPackage pkg = validateAndBuildPackage(fields, descHolder, errors, selected.getPackageId());
            if (pkg == null) return;
            if (packageDAO.updatePackage(pkg)) {
                AlertUtil.showInfo("Success", "Package updated successfully.");
                table.setItems(FXCollections.observableArrayList(packageDAO.getAllPackages()));
                clearForm(fields, descHolder, errors);
            } else {
                AlertUtil.showError("Error", "Failed to update package.");
            }
        });

        // ── DELETE button action ──
        deleteBtn.setOnAction(e -> {
            TourPackage selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) return;
            boolean confirmed = AlertUtil.showConfirm("Delete Package",
                "Delete '" + selected.getTitle() + "'?\nThis cannot be undone.");
            if (!confirmed) return;
            if (packageDAO.deletePackage(selected.getPackageId())) {
                AlertUtil.showInfo("Deleted", "Package deleted successfully.");
                table.setItems(FXCollections.observableArrayList(packageDAO.getAllPackages()));
                clearForm(fields, descHolder, errors);
            } else {
                AlertUtil.showError("Error", "Failed to delete package.");
            }
        });

        clearBtn.setOnAction(e -> clearForm(fields, descHolder, errors));

        HBox btnBar = new HBox(8, addBtn, editBtn, deleteBtn, clearBtn);

        // Split: table left (55%), form right (45%)
        SplitPane split = new SplitPane(table, formPanel);
        split.setDividerPositions(0.52);
        VBox.setVgrow(split, Priority.ALWAYS);

        content.getChildren().addAll(pageTitle, btnBar, split);
        tab.setContent(content);
        return tab;
    }

    /**
     * Builds the package add/edit form panel.
     * Fields and error labels are passed as arrays so the
     * calling method can read the values in button actions.
     */
    private VBox buildPackageForm(TextField[] fields, TextArea[] descHolder, Label[] errors) {
        VBox form = new VBox(6);
        form.setPadding(new Insets(14));
        form.setStyle("-fx-background-color: #fafafa;");

        Label formTitle = new Label("Package Details");
        formTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

        // Initialise fields
        fields[0] = inputField("e.g. Everest Base Camp Trek");
        fields[1] = inputField("e.g. Nepal");
        fields[2] = inputField("e.g. 14");
        fields[3] = inputField("e.g. 1500.00");
        fields[4] = inputField("e.g. Yak & Yeti Hotel");
        fields[5] = inputField("e.g. Domestic Flight + Trek");
        fields[6] = inputField("e.g. 20");

        descHolder[0] = new TextArea();
        descHolder[0].setPromptText("Optional: brief description of the package");
        descHolder[0].setPrefRowCount(3);

        // Initialise error labels
        for (int i = 0; i < errors.length; i++) {
            errors[i] = errorLabel();
        }

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(4);

        // Row layout: label | field | error
        String[] labels = {
            "Title *", "Destination *", "Duration (days) *",
            "Price (USD) *", "Hotel", "Transportation", "Max Capacity *"
        };
        for (int i = 0; i < labels.length; i++) {
            grid.add(fieldLabel(labels[i]), 0, i * 2);
            grid.add(fields[i],             1, i * 2);
            grid.add(errors[i],             1, i * 2 + 1);
        }

        // Description spans below the grid
        int descRow = labels.length * 2;
        grid.add(fieldLabel("Description"), 0, descRow);
        grid.add(descHolder[0],              1, descRow);

        ColumnConstraints c1 = new ColumnConstraints(130);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        form.getChildren().addAll(formTitle, grid);
        return form;
    }

    /**
     * Validates all package form fields using InputValidator.
     * Returns a built TourPackage on success, or null if any field is invalid.
     * @param existingId pass the existing packageId when updating, null when adding
     */
    private TourPackage validateAndBuildPackage(
            TextField[] fields, TextArea[] descHolder, Label[] errors, Integer existingId) {

        // Clear previous errors
        for (Label err : errors) if (err != null) err.setText("");

        boolean valid = true;

        // Validate Title
        ValidationResult titleCheck = InputValidator.validatePackageTitle(fields[0].getText());
        if (!titleCheck.isValid) { errors[0].setText(titleCheck.message); valid = false; }

        // Validate Destination
        ValidationResult destCheck = InputValidator.validateDestination(fields[1].getText());
        if (!destCheck.isValid) { errors[1].setText(destCheck.message); valid = false; }

        // Validate Duration
        ValidationResult durCheck = InputValidator.validateDuration(fields[2].getText());
        if (!durCheck.isValid) { errors[2].setText(durCheck.message); valid = false; }

        // Validate Price
        ValidationResult priceCheck = InputValidator.validatePrice(fields[3].getText());
        if (!priceCheck.isValid) { errors[3].setText(priceCheck.message); valid = false; }

        // Validate Capacity
        ValidationResult capCheck = InputValidator.validateCapacity(fields[6].getText());
        if (!capCheck.isValid) { errors[6].setText(capCheck.message); valid = false; }

        if (!valid) return null; // stop if any field failed

        // Build the TourPackage object from validated inputs
        TourPackage pkg = new TourPackage();
        if (existingId != null) pkg.setPackageId(existingId);
        pkg.setTitle(fields[0].getText().trim());
        pkg.setDestination(fields[1].getText().trim());
        pkg.setDuration(Integer.parseInt(fields[2].getText().trim()));
        pkg.setPrice(Double.parseDouble(fields[3].getText().trim()));
        pkg.setHotel(fields[4].getText().trim().isEmpty() ? null : fields[4].getText().trim());
        pkg.setTransportation(fields[5].getText().trim().isEmpty() ? null : fields[5].getText().trim());
        pkg.setMaxCapacity(Integer.parseInt(fields[6].getText().trim()));
        pkg.setAvailabilityStatus("AVAILABLE");
        String desc = descHolder[0].getText().trim();
        pkg.setDescription(desc.isEmpty() ? null : desc);
        return pkg;
    }

    /** Clears all form fields and error labels */
    private void clearForm(TextField[] fields, TextArea[] descHolder, Label[] errors) {
        for (TextField f : fields) if (f != null) f.clear();
        if (descHolder[0] != null) descHolder[0].clear();
        for (Label err : errors) if (err != null) err.setText("");
    }

    /** Builds the admin packages TableView */
    private TableView<TourPackage> buildPackageTable() {
        TableView<TourPackage> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<TourPackage, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("packageId"));
        idCol.setMaxWidth(50);

        TableColumn<TourPackage, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<TourPackage, String> destCol = new TableColumn<>("Destination");
        destCol.setCellValueFactory(new PropertyValueFactory<>("destination"));

        TableColumn<TourPackage, Integer> durCol = new TableColumn<>("Days");
        durCol.setCellValueFactory(new PropertyValueFactory<>("duration"));
        durCol.setMaxWidth(55);

        TableColumn<TourPackage, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("$%.2f", v));
            }
        });

        TableColumn<TourPackage, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));

        // Bookings / Capacity column: "3/15"
        TableColumn<TourPackage, String> capCol = new TableColumn<>("Booked/Cap");
        capCol.setCellValueFactory(p -> new SimpleStringProperty(
            p.getValue().getCurrentBookings() + "/" + p.getValue().getMaxCapacity()
        ));

        table.getColumns().addAll(idCol, titleCol, destCol, durCol, priceCol, statusCol, capCol);
        return table;
    }

    // ================================================================
    // TAB 3: ALL BOOKINGS — admin report
    // ================================================================
    private Tab buildAllBookingsTab() {
        Tab tab = new Tab("📋  All Bookings");
        VBox content = new VBox(14);
        content.setPadding(new Insets(18));

        Label pageTitle = new Label("All Bookings Report");
        pageTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        pageTitle.setStyle("-fx-text-fill: #b71c1c;");

        TableView<Booking> table = buildBookingsTable();
        table.setItems(FXCollections.observableArrayList(bookingDAO.getAllBookings()));
        VBox.setVgrow(table, Priority.ALWAYS);

        // Revenue summary and refresh
        double revenue = bookingDAO.getTotalRevenue();
        Label revLbl = new Label(String.format("Total Confirmed Revenue: $%.2f", revenue));
        revLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #2e7d32; -fx-font-size: 14px;");

        Button refreshBtn = makeBtn("🔄  Refresh", "btn-secondary");
        refreshBtn.setOnAction(e -> {
            table.setItems(FXCollections.observableArrayList(bookingDAO.getAllBookings()));
        });

        HBox bar = new HBox(15, refreshBtn, revLbl);
        bar.setAlignment(Pos.CENTER_LEFT);

        content.getChildren().addAll(pageTitle, bar, table);
        tab.setContent(content);
        return tab;
    }

    /** Builds the shared bookings TableView (used in Dashboard and All Bookings) */
    private TableView<Booking> buildBookingsTable() {
        TableView<Booking> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<Booking, Integer> idCol = new TableColumn<>("#");
        idCol.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        idCol.setMaxWidth(50);

        TableColumn<Booking, String> custCol = new TableColumn<>("Customer");
        custCol.setCellValueFactory(new PropertyValueFactory<>("customerName"));

        TableColumn<Booking, String> pkgCol = new TableColumn<>("Package");
        pkgCol.setCellValueFactory(new PropertyValueFactory<>("packageTitle"));

        TableColumn<Booking, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("bookingDate"));

        TableColumn<Booking, Integer> personsCol = new TableColumn<>("Persons");
        personsCol.setCellValueFactory(new PropertyValueFactory<>("numberOfPersons"));
        personsCol.setMaxWidth(70);

        TableColumn<Booking, Double> amtCol = new TableColumn<>("Amount");
        amtCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        amtCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("$%.2f", v));
            }
        });

        TableColumn<Booking, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle("CONFIRMED".equals(v)
                    ? "-fx-text-fill: #2e7d32; -fx-font-weight: bold;"
                    : "-fx-text-fill: #c62828; -fx-font-weight: bold;");
            }
        });

        table.getColumns().addAll(idCol, custCol, pkgCol, dateCol, personsCol, amtCol, statusCol);
        return table;
    }

    // ================================================================
    // TAB 4: CUSTOMERS
    // ================================================================
    private Tab buildCustomersTab() {
        Tab tab = new Tab("👥  Customers");
        VBox content = new VBox(14);
        content.setPadding(new Insets(18));

        Label pageTitle = new Label("Registered Customers");
        pageTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        pageTitle.setStyle("-fx-text-fill: #b71c1c;");

        TableView<Customer> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<Customer, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("userId"));
        idCol.setMaxWidth(50);

        TableColumn<Customer, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Customer, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Customer, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Customer, String> addrCol = new TableColumn<>("Address");
        addrCol.setCellValueFactory(new PropertyValueFactory<>("address"));

        table.getColumns().addAll(idCol, nameCol, emailCol, phoneCol, addrCol);
        table.setItems(FXCollections.observableArrayList(userDAO.getAllCustomers()));
        VBox.setVgrow(table, Priority.ALWAYS);

        content.getChildren().addAll(pageTitle, table);
        tab.setContent(content);
        return tab;
    }

    // ================================================================
    // Shared UI Helpers
    // ================================================================

    private TextField inputField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.getStyleClass().add("form-field");
        return tf;
    }

    private Label fieldLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #444; -fx-font-size: 12px;");
        return l;
    }

    private Label errorLabel() {
        Label l = new Label("");
        l.setStyle("-fx-text-fill: #c62828; -fx-font-size: 11px;");
        l.setMinHeight(13);
        return l;
    }

    private Button makeBtn(String text, String styleClass) {
        Button b = new Button(text);
        b.getStyleClass().add(styleClass);
        return b;
    }

    /** Returns "Not set" for null or blank strings */
    private String nvl(String value) {
        return (value == null || value.isEmpty()) ? "Not set" : value;
    }

    public Parent getView() {
        return root;
    }
}
