package com.tourbooking.view;

import com.tourbooking.MainApp;
import com.tourbooking.dao.UserDAO;
import com.tourbooking.model.Admin;
import com.tourbooking.model.Customer;
import com.tourbooking.model.User;
import com.tourbooking.util.AlertUtil;
import com.tourbooking.util.Session;
import com.tourbooking.validation.InputValidator;
import com.tourbooking.validation.InputValidator.ValidationResult;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * LoginView — MVC View Layer
 * -----------------------------------------------
 * Displays the Login and Registration screens.
 *
 * Validation rules enforced here:
 *   - Full Name  : letters only (no numbers or symbols)
 *   - Email      : must match format like aashutosh987@gmail.com
 *   - Password   : minimum 6 characters
 *   - Phone      : exactly 10 digits
 *   - Address    : must contain letters, min 5 chars
 *
 * Uses InputValidator class for all validation logic.
 */
public class LoginView {

    /** DAO for login and registration database operations */
    private final UserDAO userDAO = new UserDAO();

    /** Root container — swapped between login and register forms */
    private final StackPane root = new StackPane();

    // ----------------------------------------------------------------
    // Constructor — shows the login form immediately
    // ----------------------------------------------------------------
    public LoginView() {
        // Deep blue gradient background
        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #1a237e, #283593);"
        );
        showLoginForm();
    }

    // ================================================================
    // LOGIN FORM
    // ================================================================
    private void showLoginForm() {
        VBox card = makeCard();

        // Title
        Text title = new Text("🌍  Tour Package Booking System");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 21));
        title.setStyle("-fx-fill: #1a237e;");

        Label subtitle = new Label("Sign in to your account");
        subtitle.setStyle("-fx-text-fill: #888; -fx-font-size: 13px;");

        // Email field
        Label emailLbl = fieldLabel("Email Address");
        TextField emailField = inputField("e.g. aashutosh987@gmail.com");
        Label emailErr = errorLabel();

        // Password field
        Label passLbl = fieldLabel("Password");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter your password");
        passField.getStyleClass().add("form-field");
        Label passErr = errorLabel();

        // Hint for demo credentials
        Label hint = new Label("Demo Admin: admin@tourbooking.com / admin123");
        hint.setStyle("-fx-text-fill: #aaa; -fx-font-size: 11px;");

        // Sign In button
        Button loginBtn = makeButton("Sign In", "btn-primary");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        // Register link
        Button regBtn = makeButton("Create New Account →", "btn-link");

        // ── Login action ──
        loginBtn.setOnAction(e -> {
            // Clear previous error labels
            emailErr.setText("");
            passErr.setText("");

            String email = emailField.getText().trim();
            String pass  = passField.getText();

            // Validate email format
            ValidationResult emailCheck = InputValidator.validateEmail(email);
            if (!emailCheck.isValid) {
                emailErr.setText(emailCheck.message);
                return;
            }
            // Password must not be empty
            if (pass.isEmpty()) {
                passErr.setText("Password is required.");
                return;
            }

            // Attempt database authentication
            User user = userDAO.login(email, pass);
            if (user != null) {
                Session.setCurrentUser(user);
                // Route to the correct dashboard based on role
                if (user instanceof Admin) {
                    MainApp.navigateTo(new AdminDashboardView().getView(), "Admin Dashboard");
                } else {
                    MainApp.navigateTo(new CustomerDashboardView().getView(), "Customer Dashboard");
                }
            } else {
                AlertUtil.showError("Login Failed",
                    "Invalid email or password.\nPlease check your credentials and try again.");
                passField.clear();
            }
        });

        // Allow pressing Enter on the password field to trigger login
        passField.setOnAction(e -> loginBtn.fire());

        // Switch to registration form
        regBtn.setOnAction(e -> showRegisterForm());

        card.getChildren().addAll(
            title, subtitle,
            emailLbl, emailField, emailErr,
            passLbl, passField, passErr,
            loginBtn, new Separator(),
            regBtn, hint
        );
        root.getChildren().setAll(card);
    }

    // ================================================================
    // REGISTRATION FORM
    // ================================================================
    private void showRegisterForm() {
        VBox card = makeCard();
        card.setMaxWidth(500);

        Text title = new Text("📝  Create New Account");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 19));
        title.setStyle("-fx-fill: #1a237e;");

        // ── Form fields with individual error labels ──

        TextField     nameField    = inputField("Letters only, e.g. Aashutosh Mandal");
        Label         nameErr      = errorLabel();

        TextField     emailField   = inputField("e.g. aashutosh987@gmail.com");
        Label         emailErr     = errorLabel();

        PasswordField passField    = new PasswordField();
        passField.setPromptText("Minimum 6 characters");
        passField.getStyleClass().add("form-field");
        Label         passErr      = errorLabel();

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Re-enter your password");
        confirmField.getStyleClass().add("form-field");
        Label         confirmErr   = errorLabel();

        TextField     phoneField   = inputField("Exactly 10 digits, e.g. 9812345678");
        Label         phoneErr     = errorLabel();

        TextField     addrField    = inputField("e.g. Kathmandu, Nepal");
        Label         addrErr      = errorLabel();

        // ── Grid layout for label + field pairs ──
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(4);

        // Row 0: Full Name
        grid.add(fieldLabel("Full Name *"),       0, 0);
        grid.add(nameField,                        1, 0);
        grid.add(nameErr,                          1, 1);

        // Row 2: Email
        grid.add(fieldLabel("Email Address *"),   0, 2);
        grid.add(emailField,                       1, 2);
        grid.add(emailErr,                         1, 3);

        // Row 4: Password
        grid.add(fieldLabel("Password *"),        0, 4);
        grid.add(passField,                        1, 4);
        grid.add(passErr,                          1, 5);

        // Row 6: Confirm Password
        grid.add(fieldLabel("Confirm Password *"),0, 6);
        grid.add(confirmField,                     1, 6);
        grid.add(confirmErr,                       1, 7);

        // Row 8: Phone
        grid.add(fieldLabel("Phone Number"),      0, 8);
        grid.add(phoneField,                       1, 8);
        grid.add(phoneErr,                         1, 9);

        // Row 10: Address
        grid.add(fieldLabel("Address"),           0, 10);
        grid.add(addrField,                        1, 10);
        grid.add(addrErr,                          1, 11);

        // Column sizing
        ColumnConstraints c1 = new ColumnConstraints(140);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        Button regBtn  = makeButton("Register", "btn-primary");
        regBtn.setMaxWidth(Double.MAX_VALUE);
        Button backBtn = makeButton("← Back to Login", "btn-link");

        // ── Register action with full validation ──
        regBtn.setOnAction(e -> {
            // Clear all error labels before re-validating
            nameErr.setText("");    emailErr.setText("");
            passErr.setText("");    confirmErr.setText("");
            phoneErr.setText("");   addrErr.setText("");

            String name    = nameField.getText().trim();
            String email   = emailField.getText().trim();
            String pass    = passField.getText();
            String confirm = confirmField.getText();
            String phone   = phoneField.getText().trim();
            String addr    = addrField.getText().trim();

            boolean valid = true;

            // 1. Full Name: letters and spaces only
            ValidationResult nameCheck = InputValidator.validateName(name);
            if (!nameCheck.isValid) {
                nameErr.setText(nameCheck.message);
                valid = false;
            }

            // 2. Email: must match aashutosh987@gmail.com format
            ValidationResult emailCheck = InputValidator.validateEmail(email);
            if (!emailCheck.isValid) {
                emailErr.setText(emailCheck.message);
                valid = false;
            }

            // 3. Password: minimum 6 characters
            ValidationResult passCheck = InputValidator.validatePassword(pass);
            if (!passCheck.isValid) {
                passErr.setText(passCheck.message);
                valid = false;
            }

            // 4. Confirm password must match
            ValidationResult confirmCheck = InputValidator.validateConfirmPassword(pass, confirm);
            if (!confirmCheck.isValid) {
                confirmErr.setText(confirmCheck.message);
                valid = false;
            }

            // 5. Phone: exactly 10 digits (optional but if entered must be valid)
            if (!phone.isEmpty()) {
                ValidationResult phoneCheck = InputValidator.validatePhone(phone);
                if (!phoneCheck.isValid) {
                    phoneErr.setText(phoneCheck.message);
                    valid = false;
                }
            }

            // 6. Address: must contain letters (optional but if entered must be valid)
            if (!addr.isEmpty()) {
                ValidationResult addrCheck = InputValidator.validateAddress(addr);
                if (!addrCheck.isValid) {
                    addrErr.setText(addrCheck.message);
                    valid = false;
                }
            }

            // Stop if any validation failed
            if (!valid) return;

            // Check if email is already registered in the database
            if (userDAO.emailExists(email)) {
                emailErr.setText("This email is already registered. Please log in.");
                return;
            }

            // All valid — create the customer account
            Customer customer = new Customer(0, name, email, pass, phone, addr);
            if (userDAO.registerCustomer(customer)) {
                AlertUtil.showInfo("Registration Successful",
                    "Your account has been created!\nYou can now sign in.");
                showLoginForm();
            } else {
                AlertUtil.showError("Registration Failed",
                    "Could not create account. Please try again.");
            }
        });

        backBtn.setOnAction(e -> showLoginForm());

        card.getChildren().addAll(title, grid, regBtn, backBtn);
        root.getChildren().setAll(card);
    }

    // ================================================================
    // Helper Methods
    // ================================================================

    /** Creates the white rounded card container */
    private VBox makeCard() {
        VBox card = new VBox(10);
        card.setPadding(new Insets(38, 48, 38, 48));
        card.setMaxWidth(460);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 14;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.30), 22, 0, 0, 5);"
        );
        return card;
    }

    /** Creates a styled text input field */
    private TextField inputField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.getStyleClass().add("form-field");
        return tf;
    }

    /** Creates a bold form label */
    private Label fieldLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #444; -fx-font-size: 12px;");
        return l;
    }

    /** Creates a small red error label (hidden until validation fails) */
    private Label errorLabel() {
        Label l = new Label("");
        l.setStyle("-fx-text-fill: #c62828; -fx-font-size: 11px;");
        l.setMinHeight(14);
        return l;
    }

    /** Creates a styled button with the given style class */
    private Button makeButton(String text, String styleClass) {
        Button b = new Button(text);
        b.getStyleClass().add(styleClass);
        return b;
    }

    /** Returns the root Parent node for scene mounting */
    public Parent getView() {
        return root;
    }
}
