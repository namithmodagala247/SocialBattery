package com.socialbattery;

import com.socialbattery.dao.UserDAO;
import com.socialbattery.model.User;
import com.socialbattery.util.PasswordUtil;
import com.socialbattery.dao.BatteryDAO;

import com.socialbattery.dao.InteractionDAO;
import com.socialbattery.model.Interaction;
import com.socialbattery.service.InteractionService;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;


public class App extends Application {

    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        showLogin();
    }

    // =========================
    // LOGIN SCREEN
    // =========================
    private void showLogin() {

        Label title = new Label("🔋 Social Battery Simulator");
        title.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;"
        );

        Label welcome = new Label("Welcome Back");
        welcome.setStyle("-fx-font-size: 20px;");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setMaxWidth(300);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(300);

        Button loginButton = new Button("Login");
        loginButton.setPrefWidth(300);

        Label registerLabel =
                new Label("Don't have an account? Register");

        registerLabel.setStyle(
                "-fx-text-fill: #2563eb;" +
                "-fx-cursor: hand;"
        );

        registerLabel.setOnMouseClicked(
                event -> showRegister()
        );

        loginButton.setOnAction(event -> {

    String email = emailField.getText().trim();
    String password = passwordField.getText();

    if (email.isEmpty() || password.isEmpty()) {

        showAlert(
                Alert.AlertType.WARNING,
                "Missing Information",
                "Please enter email and password."
        );

        return;
    }

    UserDAO userDAO = new UserDAO();

    User user = userDAO.findByEmail(email);

    if (user == null) {

        showAlert(
                Alert.AlertType.ERROR,
                "Login Failed",
                "No account found with this email."
        );

        return;
    }

    boolean passwordCorrect =
            PasswordUtil.checkPassword(
                    password,
                    user.getPasswordHash()
            );

    if (passwordCorrect) {

    showDashboard(user);

} 
    else {

        showAlert(
                Alert.AlertType.ERROR,
                "Login Failed",
                "Incorrect password."
        );
    }
});

        VBox root = new VBox(
                12,
                title,
                welcome,
                emailField,
                passwordField,
                loginButton,
                registerLabel
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        stage.setScene(
                new Scene(root, 900, 600)
        );

        stage.setTitle("Social Battery Simulator");
        stage.show();
    }

    // =========================
    // REGISTRATION SCREEN
    // =========================
    private void showRegister() {

        Label title =
                new Label("Create Your Account");

        title.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;"
        );

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");
        nameField.setMaxWidth(300);

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setMaxWidth(300);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(300);

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm Password");
        confirmField.setMaxWidth(300);

        Button registerButton =
                new Button("Create Account");

        registerButton.setPrefWidth(300);

        Label backLabel =
                new Label("← Back to Login");

        backLabel.setStyle(
                "-fx-text-fill: #2563eb;" +
                "-fx-cursor: hand;"
        );

        backLabel.setOnMouseClicked(
                event -> showLogin()
        );

        registerButton.setOnAction(event -> {

            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String confirm = confirmField.getText();

            // Validation
            if (name.isEmpty()
                    || email.isEmpty()
                    || password.isEmpty()
                    || confirm.isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Missing Information",
                        "Please fill in all fields."
                );
                return;
            }

            if (!password.equals(confirm)) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Password Error",
                        "Passwords do not match."
                );
                return;
            }

            if (password.length() < 6) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Password Error",
                        "Password must contain at least 6 characters."
                );
                return;
            }

            // Hash password
            String hashedPassword =
                    PasswordUtil.hashPassword(password);

            User user =
                    new User(
                            name,
                            email,
                            hashedPassword
                    );

            UserDAO userDAO = new UserDAO();

            boolean success = userDAO.register(user);

            if (success) {

    BatteryDAO batteryDAO = new BatteryDAO();

    boolean batteryCreated =
            batteryDAO.createBattery(user.getId());

    if (batteryCreated) {

        showAlert(
                Alert.AlertType.INFORMATION,
                "Registration Successful",
                "Account created successfully."
        );

        showLogin();

    } else {

        showAlert(
                Alert.AlertType.ERROR,
                "Registration Error",
                "Account created, but battery could not be initialized."
        );
    }
} else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Registration Failed",
                        "This email may already be registered."
                );
            }
        });

        VBox root = new VBox(
                12,
                title,
                nameField,
                emailField,
                passwordField,
                confirmField,
                registerButton,
                backLabel
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        stage.setScene(
                new Scene(root, 900, 600)
        );

        stage.setTitle("Create Account");
        stage.show();
    }

    // =========================
    // ALERT HELPER
    // =========================
    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
    private void showDashboard(User user) {

    // Load current battery from database
    BatteryDAO batteryDAO = new BatteryDAO();

com.socialbattery.model.Battery battery =
        batteryDAO.getBattery(user.getId());

if (battery == null) {

    // Create battery for existing users
    boolean created =
            batteryDAO.createBattery(user.getId());

    if (created) {

        battery =
                batteryDAO.getBattery(user.getId());

    } else {

        showAlert(
                Alert.AlertType.ERROR,
                "Battery Error",
                "Could not create your battery data."
        );

        return;
    }
}

    double socialEnergy =
            battery.getSocialEnergy();

    double mentalEnergy =
            battery.getMentalEnergy();

    double emotionalEnergy =
            battery.getEmotionalEnergy();


    Label title =
            new Label("🔋 Social Battery");

    title.setStyle(
            "-fx-font-size: 30px;" +
            "-fx-font-weight: bold;"
    );


    Label welcome =
            new Label(
                    "Welcome, " + user.getName() + "!"
            );

    welcome.setStyle("-fx-font-size: 18px;");


    // =========================
    // SOCIAL ENERGY
    // =========================

    Label socialTitle =
            new Label("Social Energy");

    Label socialValue =
            new Label(
                    String.format("%.0f%%", socialEnergy)
            );

    socialValue.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;"
    );

    ProgressBar socialBar =
            new ProgressBar(socialEnergy / 100);

    socialBar.setPrefWidth(220);

    VBox socialBox =
            new VBox(
                    10,
                    socialTitle,
                    socialBar,
                    socialValue
            );


    // =========================
    // MENTAL ENERGY
    // =========================

    Label mentalTitle =
            new Label("Mental Energy");

    Label mentalValue =
            new Label(
                    String.format("%.0f%%", mentalEnergy)
            );

    mentalValue.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;"
    );

    ProgressBar mentalBar =
            new ProgressBar(mentalEnergy / 100);

    mentalBar.setPrefWidth(220);

    VBox mentalBox =
            new VBox(
                    10,
                    mentalTitle,
                    mentalBar,
                    mentalValue
            );


    // =========================
    // EMOTIONAL ENERGY
    // =========================

    Label emotionalTitle =
            new Label("Emotional Energy");

    Label emotionalValue =
            new Label(
                    String.format("%.0f%%", emotionalEnergy)
            );

    emotionalValue.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;"
    );

    ProgressBar emotionalBar =
            new ProgressBar(emotionalEnergy / 100);

    emotionalBar.setPrefWidth(220);

    VBox emotionalBox =
            new VBox(
                    10,
                    emotionalTitle,
                    emotionalBar,
                    emotionalValue
            );


    // =========================
    // BATTERY ROW
    // =========================

    HBox batteryRow =
            new HBox(
                    30,
                    socialBox,
                    mentalBox,
                    emotionalBox
            );

    batteryRow.setAlignment(Pos.CENTER);


    Label todayLabel =
            new Label("Today's Activity");

    todayLabel.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;"
    );


    // =========================
    // BUTTONS
    // =========================

    Button logButton =
            new Button("➕ Log Interaction");

    logButton.setPrefWidth(220);

    logButton.setOnAction(
            event -> showLogInteraction(user)
    );


    Button historyButton =
        new Button("📊 View History");

historyButton.setPrefWidth(220);

historyButton.setOnAction(
        event -> showHistory(user)
);


    Button simulatorButton =
        new Button("🔮 Future Simulator");

simulatorButton.setPrefWidth(220);

simulatorButton.setOnAction(
        event -> showFutureSimulator(user)
);
Button patternButton = new Button("📈 Pattern Analysis");
patternButton.setPrefWidth(220);

patternButton.setOnAction(
        event -> showPatternAnalysis(user)
);


    VBox buttons =
            new VBox(
                    10,
                    logButton,
                    historyButton,
                    simulatorButton,
                    patternButton
            );

    buttons.setAlignment(Pos.CENTER);


    // =========================
    // ROOT
    // =========================

    VBox root =
            new VBox(
                    25,
                    title,
                    welcome,
                    batteryRow,
                    todayLabel,
                    buttons
            );

    root.setAlignment(Pos.CENTER);
    root.setPadding(new Insets(30));


    Scene scene =
            new Scene(root, 1000, 650);

    stage.setScene(scene);
    stage.setTitle("Social Battery Dashboard");
    stage.show();
}
private void showHistory(User user) {

    Label title =
            new Label("📊 Interaction History");

    title.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;"
    );


    TableView<Interaction> table =
            new TableView<>();


    // =========================
    // ACTIVITY COLUMN
    // =========================

    TableColumn<Interaction, String> typeColumn =
            new TableColumn<>("Activity");

    typeColumn.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue().getType()
            )
    );


    // =========================
    // INTENSITY COLUMN
    // =========================

    TableColumn<Interaction, String> intensityColumn =
            new TableColumn<>("Intensity");

    intensityColumn.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    String.valueOf(
                            data.getValue().getIntensity()
                    )
            )
    );


    // =========================
    // DURATION COLUMN
    // =========================

    TableColumn<Interaction, String> durationColumn =
            new TableColumn<>("Duration");

    durationColumn.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    data.getValue().getDuration() + " min"
            )
    );


    // =========================
    // SOCIAL EFFECT
    // =========================

    TableColumn<Interaction, String> socialColumn =
            new TableColumn<>("Social");

    socialColumn.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    String.format(
                            "%.2f",
                            data.getValue().getSocialEffect()
                    )
            )
    );


    // =========================
    // MENTAL EFFECT
    // =========================

    TableColumn<Interaction, String> mentalColumn =
            new TableColumn<>("Mental");

    mentalColumn.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    String.format(
                            "%.2f",
                            data.getValue().getMentalEffect()
                    )
            )
    );


    // =========================
    // EMOTIONAL EFFECT
    // =========================

    TableColumn<Interaction, String> emotionalColumn =
            new TableColumn<>("Emotional");

    emotionalColumn.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    String.format(
                            "%.2f",
                            data.getValue().getEmotionalEffect()
                    )
            )
    );


    // =========================
    // MOOD
    // =========================

    TableColumn<Interaction, String> moodColumn =
            new TableColumn<>("Mood");

    moodColumn.setCellValueFactory(
            data -> new javafx.beans.property.SimpleStringProperty(
                    String.valueOf(
                            data.getValue().getMoodRating()
                    )
            )
    );


    table.getColumns().addAll(
            typeColumn,
            intensityColumn,
            durationColumn,
            socialColumn,
            mentalColumn,
            emotionalColumn,
            moodColumn
    );


    // Load history from database

    InteractionDAO dao =
            new InteractionDAO();

    java.util.List<Interaction> history =
            dao.getHistory(user.getId());

    table.getItems().addAll(history);


    table.setPrefHeight(450);
    table.setPrefWidth(900);


    Button backButton =
            new Button("← Back to Dashboard");

    backButton.setPrefWidth(220);

    backButton.setOnAction(
            event -> showDashboard(user)
    );


    VBox root =
            new VBox(
                    20,
                    title,
                    table,
                    backButton
            );

    root.setAlignment(Pos.CENTER);
    root.setPadding(new Insets(25));


    Scene scene =
            new Scene(root, 1000, 650);

    stage.setScene(scene);
    stage.setTitle("Interaction History");
    stage.show();
}
private void showFutureSimulator(User user) {

    Label title =
            new Label("🔮 Future Battery Simulator");

    title.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;"
    );


    // =========================
    // CURRENT BATTERY
    // =========================

    BatteryDAO batteryDAO =
            new BatteryDAO();

    com.socialbattery.model.Battery battery =
            batteryDAO.getBattery(user.getId());

    if (battery == null) {

        showAlert(
                Alert.AlertType.ERROR,
                "Battery Error",
                "Could not load your current battery."
        );

        return;
    }


    double currentSocial =
            battery.getSocialEnergy();

    double currentMental =
            battery.getMentalEnergy();

    double currentEmotional =
            battery.getEmotionalEnergy();


    Label currentLabel =
            new Label(
                    String.format(
                            "Current Battery  →  Social: %.0f%%   Mental: %.0f%%   Emotional: %.0f%%",
                            currentSocial,
                            currentMental,
                            currentEmotional
                    )
            );

    currentLabel.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;"
    );


    // =========================
    // ACTIVITY
    // =========================

    Label activityLabel =
            new Label("Future Activity");

    ComboBox<String> activityBox =
            new ComboBox<>();

    activityBox.getItems().addAll(
            "Friend",
            "Family",
            "Stranger",
            "Class",
            "Presentation",
            "Group Discussion",
            "Party",
            "Phone Call",
            "Gaming",
            "Alone Time"
    );

    activityBox.setPromptText("Select activity");
    activityBox.setPrefWidth(300);


    // =========================
    // INTENSITY
    // =========================

    Label intensityLabel =
            new Label("Intensity: 3");

    Slider intensitySlider =
            new Slider(1, 5, 3);

    intensitySlider.setMajorTickUnit(1);
    intensitySlider.setMinorTickCount(0);
    intensitySlider.setBlockIncrement(1);
    intensitySlider.setShowTickLabels(true);
    intensitySlider.setShowTickMarks(true);
    intensitySlider.setPrefWidth(300);

    intensitySlider.valueProperty()
            .addListener((obs, oldValue, newValue) -> {

                intensityLabel.setText(
                        "Intensity: "
                                + newValue.intValue()
                );
            });


    // =========================
    // DURATION
    // =========================

    Label durationLabel =
            new Label("Duration (minutes)");

    TextField durationField =
            new TextField();

    durationField.setPromptText("Example: 60");
    durationField.setMaxWidth(300);


    // =========================
    // RESULT
    // =========================

    Label resultLabel =
            new Label(
                    "Projected battery will appear here"
            );

    resultLabel.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;"
    );


    // =========================
    // SIMULATE BUTTON
    // =========================
Label learningLabel =
        new Label("Using standard activity prediction");

learningLabel.setStyle(
        "-fx-font-size: 14px;" +
        "-fx-font-style: italic;"
);

    Button simulateButton =
            new Button("🔮 Simulate");

    

    simulateButton.setPrefWidth(300);

    simulateButton.setOnAction(event -> {

        String type =
                activityBox.getValue();

        if (type == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Missing Activity",
                    "Please select an activity."
            );

            return;
        }


        int duration;

        try {

            duration =
                    Integer.parseInt(
                            durationField
                                    .getText()
                                    .trim()
                    );

            if (duration <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Duration",
                    "Enter a valid number of minutes."
            );

            return;
        }


        int intensity =
                (int) intensitySlider.getValue();


       InteractionService service =
        new InteractionService();

double[] effect =
        service.calculateEffect(
                type,
                intensity,
                duration
        );

// =========================
// PERSONALIZED LEARNING
// =========================

InteractionDAO interactionDAO =
        new InteractionDAO();

double[] personalEffect =
        interactionDAO.getPersonalAverageEffect(
                user.getId(),
                type
        );

int previousRecords =
        (int) personalEffect[3];
if (previousRecords >= 3) {

    learningLabel.setText(
            "🧠 Personalized prediction based on "
            + previousRecords
            + " previous records"
    );

} else {

    learningLabel.setText(
            "Using standard activity prediction"
    );
}


// Use personal history when enough data exists
if (previousRecords >= 3) {

    double learningWeight = 0.7;
    double defaultWeight = 0.3;

    effect[0] =
            (personalEffect[0] * learningWeight)
            + (effect[0] * defaultWeight);

    effect[1] =
            (personalEffect[1] * learningWeight)
            + (effect[1] * defaultWeight);

    effect[2] =
            (personalEffect[2] * learningWeight)
            + (effect[2] * defaultWeight);
}


        double projectedSocial =
                Math.max(
                        0,
                        Math.min(
                                100,
                                currentSocial + effect[0]
                        )
                );

        double projectedMental =
                Math.max(
                        0,
                        Math.min(
                                100,
                                currentMental + effect[1]
                        )
                );

        double projectedEmotional =
                Math.max(
                        0,
                        Math.min(
                                100,
                                currentEmotional + effect[2]
                        )
                );


        resultLabel.setText(
                String.format(
                        "Projected → Social: %.0f%%   |   Mental: %.0f%%   |   Emotional: %.0f%%",
                        projectedSocial,
                        projectedMental,
                        projectedEmotional
                )
        );
    });


    // =========================
    // BACK BUTTON
    // =========================

    Button backButton =
            new Button("← Back");

    backButton.setOnAction(
            event -> showDashboard(user)
    );


    // =========================
    // ROOT
    // =========================

    VBox root =
            new VBox(
                    15,
                    title,
                    currentLabel,
                    activityLabel,
                    activityBox,
                    intensityLabel,
                    intensitySlider,
                    durationLabel,
                    durationField,
                    simulateButton,
                    learningLabel,
                    resultLabel,
                    backButton
            );

    root.setAlignment(Pos.CENTER);
    root.setPadding(new Insets(25));


    Scene scene =
            new Scene(root, 900, 700);

    stage.setScene(scene);
    stage.setTitle("Future Simulator");
    stage.show();
}

private void showLogInteraction(User user) {

    Label title =
            new Label("➕ Log Interaction");

    title.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;"
    );

    Label typeLabel =
            new Label("Interaction Type");

    ComboBox<String> typeBox =
            new ComboBox<>();

    typeBox.getItems().addAll(
            "Friend",
            "Family",
            "Stranger",
            "Class",
            "Presentation",
            "Group Discussion",
            "Party",
            "Phone Call",
            "Gaming",
            "Alone Time"
    );

    typeBox.setPromptText("Select activity");
    typeBox.setPrefWidth(300);

    Label intensityLabel =
            new Label("Intensity: 3");

    Slider intensitySlider =
            new Slider(1, 5, 3);

    intensitySlider.setMajorTickUnit(1);
    intensitySlider.setMinorTickCount(0);
    intensitySlider.setBlockIncrement(1);
    intensitySlider.setShowTickLabels(true);
    intensitySlider.setShowTickMarks(true);
    intensitySlider.setPrefWidth(300);

    intensitySlider.valueProperty()
            .addListener((obs, oldValue, newValue) -> {

                intensityLabel.setText(
                        "Intensity: "
                                + newValue.intValue()
                );
            });

    Label durationLabel =
            new Label("Duration (minutes)");

    TextField durationField =
            new TextField();

    durationField.setPromptText(
            "Example: 60"
    );

    durationField.setMaxWidth(300);

    Label moodLabel =
            new Label("Mood Rating: 3");

    Slider moodSlider =
            new Slider(1, 5, 3);

    moodSlider.setMajorTickUnit(1);
    moodSlider.setMinorTickCount(0);
    moodSlider.setBlockIncrement(1);
    moodSlider.setShowTickLabels(true);
    moodSlider.setShowTickMarks(true);
    moodSlider.setPrefWidth(300);

    moodSlider.valueProperty()
            .addListener((obs, oldValue, newValue) -> {

                moodLabel.setText(
                        "Mood Rating: "
                                + newValue.intValue()
                );
            });

    Label resultLabel =
            new Label("Effect will appear here");

    resultLabel.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;"
    );

    Button calculateButton =
            new Button("Calculate Effect");

    calculateButton.setPrefWidth(300);

    calculateButton.setOnAction(event -> {

        String type = typeBox.getValue();

        if (type == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Missing Activity",
                    "Please select an interaction type."
            );

            return;
        }

        int duration;

        try {

            duration =
                    Integer.parseInt(
                            durationField.getText().trim()
                    );

            if (duration <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Duration",
                    "Enter a valid number of minutes."
            );

            return;
        }

        int intensity =
        (int) intensitySlider.getValue();

        int mood =
        (int) moodSlider.getValue();

        InteractionService service =
                new InteractionService();

        double[] effect =
                service.calculateEffect(
                        type,
                        intensity,
                        duration
                );

        resultLabel.setText(
                String.format(
                        "Social: %.2f   |   Mental: %.2f   |   Emotional: %.2f",
                        effect[0],
                        effect[1],
                        effect[2]
                )
        );
    });

    Button saveButton =
            new Button("Save Interaction");

    saveButton.setPrefWidth(300);

    saveButton.setOnAction(event -> {

        String type = typeBox.getValue();

        if (type == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Missing Activity",
                    "Please select an interaction type."
            );

            return;
        }

        int duration;

        try {

            duration =
                    Integer.parseInt(
                            durationField.getText().trim()
                    );

            if (duration <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Duration",
                    "Enter a valid number of minutes."
            );

            return;
        }

        int intensity =
        (int) intensitySlider.getValue();

        int mood =
        (int) moodSlider.getValue();

        InteractionService service =
                new InteractionService();

        double[] effect =
                service.calculateEffect(
                        type,
                        intensity,
                        duration
                );

        Interaction interaction =
                new Interaction(
                        user.getId(),
                        type,
                        intensity,
                        duration,
                        effect[0],
                        effect[1],
                        effect[2],
                        mood
                );

        InteractionDAO dao =
                new InteractionDAO();

        boolean saved =
        dao.save(interaction);

if (saved) {

    BatteryDAO batteryDAO =
            new BatteryDAO();

    com.socialbattery.model.Battery battery =
            batteryDAO.getBattery(user.getId());

    if (battery == null) {

        showAlert(
                Alert.AlertType.ERROR,
                "Battery Error",
                "Interaction was saved, but battery data could not be found."
        );

        return;
    }

    double newSocial =
            Math.max(
                    0,
                    Math.min(
                            100,
                            battery.getSocialEnergy()
                                    + effect[0]
                    )
            );

    double newMental =
            Math.max(
                    0,
                    Math.min(
                            100,
                            battery.getMentalEnergy()
                                    + effect[1]
                    )
            );

    double newEmotional =
            Math.max(
                    0,
                    Math.min(
                            100,
                            battery.getEmotionalEnergy()
                                    + effect[2]
                    )
            );

    battery.setSocialEnergy(newSocial);
    battery.setMentalEnergy(newMental);
    battery.setEmotionalEnergy(newEmotional);

    boolean batteryUpdated =
            batteryDAO.updateBattery(battery);

    if (batteryUpdated) {

        showAlert(
                Alert.AlertType.INFORMATION,
                "Saved!",
                "Interaction saved and battery updated."
        );

        showDashboard(user);

    } else {

        showAlert(
                Alert.AlertType.ERROR,
                "Battery Error",
                "Interaction was saved, but battery could not be updated."
        );
    }

}else {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    "Could not save interaction."
            );
        }
    });

    Button backButton =
            new Button("← Back");

    backButton.setOnAction(
            event -> showDashboard(user)
    );

    VBox root = new VBox(
            12,
            title,
            typeLabel,
            typeBox,
            intensityLabel,
            intensitySlider,
            durationLabel,
            durationField,
            moodLabel,
            moodSlider,
            calculateButton,
            resultLabel,
            saveButton,
            backButton
    );

    root.setAlignment(Pos.CENTER);
    root.setPadding(new Insets(25));

    Scene scene =
            new Scene(root, 900, 700);

    stage.setScene(scene);
    stage.setTitle("Log Interaction");
    stage.show();
}
private void showPatternAnalysis(User user) {

    Label title =
            new Label("📈 Pattern Analysis");

    title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;"
    );

    InteractionDAO dao =
            new InteractionDAO();

    java.util.List<Interaction> history =
            dao.getHistory(user.getId());

    // No history
    if (history.isEmpty()) {

        Label message =
                new Label(
                        "Not enough data yet.\n" +
                        "Log some interactions to see your personal patterns."
                );

        message.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;"
        );

        Button backButton =
                new Button("← Back to Dashboard");

        backButton.setPrefWidth(220);

        backButton.setOnAction(
                event -> showDashboard(user)
        );

        VBox root =
                new VBox(
                        25,
                        title,
                        message,
                        backButton
                );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        Scene scene =
                new Scene(root, 900, 600);

        stage.setScene(scene);
        stage.setTitle("Pattern Analysis");
        stage.show();

        return;
    }

    // =========================
    // FREQUENCY ANALYSIS
    // =========================

    java.util.Map<String, Integer> frequency =
            new java.util.HashMap<>();

    for (Interaction interaction : history) {

        String type =
                interaction.getType();

        frequency.put(
                type,
                frequency.getOrDefault(type, 0) + 1
        );
    }

    String mostFrequent =
            frequency.entrySet()
                    .stream()
                    .max(
                            java.util.Map.Entry.comparingByValue()
                    )
                    .get()
                    .getKey();

    // =========================
    // AVERAGES
    // =========================

    double totalMood = 0;
    double totalSocial = 0;
    double totalMental = 0;
    double totalEmotional = 0;

    Interaction mostDraining = history.get(0);
    Interaction mostRestorative = history.get(0);

    double drainingScore =
            mostDraining.getSocialEffect()
            + mostDraining.getMentalEffect()
            + mostDraining.getEmotionalEffect();

    double restorativeScore =
            drainingScore;

    for (Interaction interaction : history) {

        totalMood +=
                interaction.getMoodRating();

        totalSocial +=
                interaction.getSocialEffect();

        totalMental +=
                interaction.getMentalEffect();

        totalEmotional +=
                interaction.getEmotionalEffect();

        double score =
                interaction.getSocialEffect()
                + interaction.getMentalEffect()
                + interaction.getEmotionalEffect();

        if (score < drainingScore) {

            drainingScore = score;
            mostDraining = interaction;
        }

        if (score > restorativeScore) {

            restorativeScore = score;
            mostRestorative = interaction;
        }
    }

    double averageMood =
            totalMood / history.size();

    double averageSocial =
            totalSocial / history.size();

    double averageMental =
            totalMental / history.size();

    double averageEmotional =
            totalEmotional / history.size();

    // =========================
    // DISPLAY
    // =========================

    Label totalLabel =
            new Label(
                    "Total Interactions: "
                    + history.size()
            );

    Label frequentLabel =
            new Label(
                    "Most Frequent Activity: "
                    + mostFrequent
                    + " ("
                    + frequency.get(mostFrequent)
                    + " times)"
            );

    Label drainingLabel =
            new Label(
                    "Most Draining Activity: "
                    + mostDraining.getType()
            );

    Label restorativeLabel =
            new Label(
                    "Most Restorative Activity: "
                    + mostRestorative.getType()
            );

    Label moodLabel =
            new Label(
                    String.format(
                            "Average Mood: %.2f / 5",
                            averageMood
                    )
            );

    Label socialLabel =
            new Label(
                    String.format(
                            "Average Social Effect: %+.2f",
                            averageSocial
                    )
            );

    Label mentalLabel =
            new Label(
                    String.format(
                            "Average Mental Effect: %+.2f",
                            averageMental
                    )
            );

    Label emotionalLabel =
            new Label(
                    String.format(
                            "Average Emotional Effect: %+.2f",
                            averageEmotional
                    )
            );

    String cardStyle =
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;";

    totalLabel.setStyle(cardStyle);
    frequentLabel.setStyle(cardStyle);
    drainingLabel.setStyle(cardStyle);
    restorativeLabel.setStyle(cardStyle);
    moodLabel.setStyle(cardStyle);
    socialLabel.setStyle(cardStyle);
    mentalLabel.setStyle(cardStyle);
    emotionalLabel.setStyle(cardStyle);

    Button backButton =
            new Button("← Back to Dashboard");

    backButton.setPrefWidth(220);

    backButton.setOnAction(
            event -> showDashboard(user)
    );

    VBox root =
            new VBox(
                    15,
                    title,
                    totalLabel,
                    frequentLabel,
                    drainingLabel,
                    restorativeLabel,
                    moodLabel,
                    socialLabel,
                    mentalLabel,
                    emotionalLabel,
                    backButton
            );

    root.setAlignment(Pos.CENTER);
    root.setPadding(new Insets(30));

    Scene scene =
            new Scene(root, 900, 700);

    stage.setScene(scene);
    stage.setTitle("Pattern Analysis");
    stage.show();
}
    public static void main(String[] args) {
        launch(args);
    }
}