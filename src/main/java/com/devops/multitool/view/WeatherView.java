package com.devops.multitool.view;

import com.devops.multitool.controller.WeatherController;
import com.devops.multitool.model.WeatherData;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

/**
 * View for the Weather tool.
 */
public class WeatherView {

    private final VBox root;
    private final WeatherController controller = new WeatherController();

    // UI components
    private TextField cityField;
    private Label tempLabel, feelsLikeLabel, humidityLabel, conditionLabel, windLabel, cityResultLabel;
    private ImageView weatherIcon;
    private VBox resultCard;
    private Label statusLabel;

    public WeatherView() {
        root = new VBox(20);
        root.getStyleClass().add("tool-panel");
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);

        // Header
        Label header = new Label("🌦  Weather Tool");
        header.getStyleClass().add("tool-header");

        Label subtitle = new Label("Get real-time weather information for any city worldwide");
        subtitle.getStyleClass().add("tool-subtitle");

        // Input section
        HBox inputBox = new HBox(12);
        inputBox.setAlignment(Pos.CENTER);
        inputBox.setMaxWidth(500);

        cityField = new TextField();
        cityField.setPromptText("Enter city name (e.g., London, New York)");
        cityField.getStyleClass().add("text-input");
        cityField.setPrefWidth(350);
        HBox.setHgrow(cityField, Priority.ALWAYS);

        Button searchBtn = new Button("🔍 Get Weather");
        searchBtn.getStyleClass().add("primary-button");
        searchBtn.setOnAction(e -> fetchWeather());
        cityField.setOnAction(e -> fetchWeather());

        inputBox.getChildren().addAll(cityField, searchBtn);

        // Status
        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        // Result card (initially hidden)
        resultCard = buildResultCard();
        resultCard.setVisible(false);
        resultCard.setManaged(false);

        root.getChildren().addAll(header, subtitle, inputBox, statusLabel, resultCard);
    }

    private VBox buildResultCard() {
        VBox card = new VBox(15);
        card.getStyleClass().add("result-card");
        card.setMaxWidth(500);
        card.setPadding(new Insets(25));
        card.setAlignment(Pos.CENTER);

        // City name and icon
        cityResultLabel = new Label();
        cityResultLabel.getStyleClass().add("result-city");

        weatherIcon = new ImageView();
        weatherIcon.setFitWidth(80);
        weatherIcon.setFitHeight(80);

        HBox cityRow = new HBox(10, weatherIcon, cityResultLabel);
        cityRow.setAlignment(Pos.CENTER);

        // Temperature
        tempLabel = new Label();
        tempLabel.getStyleClass().add("result-temp");

        conditionLabel = new Label();
        conditionLabel.getStyleClass().add("result-condition");

        // Details grid
        GridPane details = new GridPane();
        details.setHgap(30);
        details.setVgap(10);
        details.setAlignment(Pos.CENTER);

        feelsLikeLabel = new Label();
        humidityLabel = new Label();
        windLabel = new Label();

        Label flTitle = new Label("Feels Like");
        flTitle.getStyleClass().add("detail-title");
        Label hmTitle = new Label("Humidity");
        hmTitle.getStyleClass().add("detail-title");
        Label wdTitle = new Label("Wind Speed");
        wdTitle.getStyleClass().add("detail-title");

        feelsLikeLabel.getStyleClass().add("detail-value");
        humidityLabel.getStyleClass().add("detail-value");
        windLabel.getStyleClass().add("detail-value");

        details.add(flTitle, 0, 0);
        details.add(feelsLikeLabel, 0, 1);
        details.add(hmTitle, 1, 0);
        details.add(humidityLabel, 1, 1);
        details.add(wdTitle, 2, 0);
        details.add(windLabel, 2, 1);

        card.getChildren().addAll(cityRow, tempLabel, conditionLabel, new Separator(), details);
        return card;
    }

    private void fetchWeather() {
        String city = cityField.getText().trim();
        if (city.isEmpty()) {
            statusLabel.setText("⚠ Please enter a city name");
            statusLabel.setStyle("-fx-text-fill: #e94560;");
            return;
        }

        statusLabel.setText("🔄 Fetching weather data...");
        statusLabel.setStyle("-fx-text-fill: #aaa;");

        new Thread(() -> {
            try {
                WeatherData data = controller.getWeather(city);
                javafx.application.Platform.runLater(() -> displayResults(data));
            } catch (Exception ex) {
                javafx.application.Platform.runLater(() -> {
                    statusLabel.setText("❌ Error: " + ex.getMessage());
                    statusLabel.setStyle("-fx-text-fill: #e94560;");
                    resultCard.setVisible(false);
                    resultCard.setManaged(false);
                });
            }
        }).start();
    }

    private void displayResults(WeatherData data) {
        statusLabel.setText("");
        cityResultLabel.setText(data.getCity());
        tempLabel.setText(String.format("%.1f°C", data.getTemperature()));
        conditionLabel.setText(capitalizeFirst(data.getCondition()));
        feelsLikeLabel.setText(String.format("%.1f°C", data.getFeelsLike()));
        humidityLabel.setText(data.getHumidity() + "%");
        windLabel.setText(String.format("%.1f m/s", data.getWindSpeed()));

        // Load weather icon
        try {
            String iconUrl = controller.getIconUrl(data.getIcon());
            weatherIcon.setImage(new Image(iconUrl, true));
        } catch (Exception e) {
            // Icon loading failed, ignore
        }

        resultCard.setVisible(true);
        resultCard.setManaged(true);
    }

    private String capitalizeFirst(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    public VBox getRoot() {
        return root;
    }
}
