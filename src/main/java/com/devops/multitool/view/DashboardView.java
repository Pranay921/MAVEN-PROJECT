package com.devops.multitool.view;

import com.devops.multitool.controller.DashboardController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

/**
 * Dashboard View — main screen with sidebar navigation and content area.
 */
public class DashboardView {

    private final BorderPane root;
    private final StackPane contentArea;
    private final DashboardController controller;
    private Button activeButton = null;

    // Tool definitions: name, emoji icon
    private static final String[][] TOOLS = {
        {"Weather",            "🌦"},
        {"Currency Converter", "💱"},
        {"Notes Manager",      "📝"},
        {"System Info",        "📊"},
        {"Password Generator", "🔐"},
        {"File Organizer",     "📁"},
        {"Task Scheduler",     "⏱"},
        {"API Key Manager",    "🔑"},
        {"JSON Formatter",     "📦"},
        {"Disk Usage",         "💾"},
        {"API Tester",         "🚀"}
    };

    public DashboardView() {
        root = new BorderPane();
        root.getStyleClass().add("root-pane");

        contentArea = new StackPane();
        contentArea.getStyleClass().add("content-area");

        controller = new DashboardController(contentArea);

        // Build sidebar
        VBox sidebar = buildSidebar();

        // Welcome screen
        VBox welcome = buildWelcomeScreen();
        contentArea.getChildren().add(welcome);

        root.setLeft(sidebar);
        root.setCenter(contentArea);
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(250);
        sidebar.setSpacing(4);
        sidebar.setPadding(new Insets(0, 0, 20, 0));

        // App title
        Label titleIcon = new Label("⚙");
        titleIcon.setStyle("-fx-font-size: 28px;");
        Label titleLabel = new Label("DevOps\nMulti-Tool");
        titleLabel.getStyleClass().add("sidebar-title");
        VBox titleBox = new VBox(5, titleIcon, titleLabel);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(30, 20, 30, 20));
        titleBox.getStyleClass().add("sidebar-header");

        sidebar.getChildren().add(titleBox);

        // Separator
        Region sep = new Region();
        sep.getStyleClass().add("sidebar-separator");
        sep.setPrefHeight(1);
        HBox.setHgrow(sep, Priority.ALWAYS);
        VBox sepBox = new VBox(sep);
        sepBox.setPadding(new Insets(0, 15, 10, 15));
        sidebar.getChildren().add(sepBox);

        // Tool buttons
        for (String[] tool : TOOLS) {
            Button btn = createNavButton(tool[1], tool[0]);
            sidebar.getChildren().add(btn);
        }

        // Spacer
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);

        // Version label
        Label version = new Label("v1.0.0 • Maven Build");
        version.getStyleClass().add("version-label");
        VBox versionBox = new VBox(version);
        versionBox.setAlignment(Pos.CENTER);
        versionBox.setPadding(new Insets(10));
        sidebar.getChildren().add(versionBox);

        return sidebar;
    }

    private Button createNavButton(String icon, String name) {
        Button btn = new Button(icon + "   " + name);
        btn.getStyleClass().add("nav-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(45);
        btn.setAlignment(Pos.CENTER_LEFT);

        btn.setOnAction(e -> {
            if (activeButton != null) {
                activeButton.getStyleClass().remove("nav-button-active");
            }
            btn.getStyleClass().add("nav-button-active");
            activeButton = btn;
            controller.navigateTo(name);
        });

        return btn;
    }

    private VBox buildWelcomeScreen() {
        Label welcomeIcon = new Label("🛠");
        welcomeIcon.setStyle("-fx-font-size: 64px;");

        Label welcomeTitle = new Label("Welcome to DevOps Multi-Tool");
        welcomeTitle.getStyleClass().add("welcome-title");

        Label welcomeSubtitle = new Label("Select a tool from the sidebar to get started");
        welcomeSubtitle.getStyleClass().add("welcome-subtitle");

        // Tool cards grid
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(30, 0, 0, 0));

        String[][] descriptions = {
            {"🌦", "Weather", "Get real-time weather data"},
            {"💱", "Currency", "Convert between currencies"},
            {"📝", "Notes", "Save and manage notes"},
            {"📊", "System", "View system information"},
            {"🔐", "Password", "Generate secure passwords"},
            {"📁", "Files", "Organize files by type"},
            {"⏱", "Tasks", "Schedule and track tasks"},
            {"🔑", "API Keys", "Store keys securely"},
            {"📦", "JSON", "Format & validate JSON"},
            {"💾", "Disk", "Analyze disk usage"},
            {"🚀", "API Test", "Send HTTP requests"}
        };

        for (int i = 0; i < descriptions.length; i++) {
            VBox card = createToolCard(descriptions[i][0], descriptions[i][1], descriptions[i][2]);
            grid.add(card, i % 4, i / 4);
        }

        VBox welcome = new VBox(20, welcomeIcon, welcomeTitle, welcomeSubtitle, grid);
        welcome.setAlignment(Pos.CENTER);
        welcome.setPadding(new Insets(60));

        return welcome;
    }

    private VBox createToolCard(String icon, String name, String desc) {
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 32px;");

        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("card-title");

        Label descLabel = new Label(desc);
        descLabel.getStyleClass().add("card-desc");

        VBox card = new VBox(8, iconLabel, nameLabel, descLabel);
        card.getStyleClass().add("tool-card");
        card.setAlignment(Pos.CENTER);
        card.setPrefSize(160, 130);

        return card;
    }

    public BorderPane getRoot() {
        return root;
    }
}
