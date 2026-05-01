package com.devops.multitool.view;

import com.devops.multitool.controller.ApiTesterController;
import com.devops.multitool.controller.ApiTesterController.ApiResponse;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * View for the API Tester (Mini Postman) tool.
 */
public class ApiTesterView {

    private final ScrollPane root;
    private final ApiTesterController controller = new ApiTesterController();

    private ComboBox<String> methodCombo;
    private TextField urlField;
    private TextArea headersArea, bodyArea, responseArea;
    private Label statusLabel, responseStatusLabel, responseTimeLabel;
    private VBox responseCard;

    public ApiTesterView() {
        VBox content = new VBox(18);
        content.getStyleClass().add("tool-panel");
        content.setPadding(new Insets(30));

        // Header
        Label header = new Label("🚀  API Tester");
        header.getStyleClass().add("tool-header");

        Label subtitle = new Label("Send HTTP requests and inspect responses — your Mini Postman");
        subtitle.getStyleClass().add("tool-subtitle");

        // Request builder card
        VBox requestCard = new VBox(14);
        requestCard.getStyleClass().add("result-card");
        requestCard.setPadding(new Insets(20));

        Label reqTitle = new Label("📤  Request Builder");
        reqTitle.getStyleClass().add("card-title");

        // Method + URL row
        HBox urlRow = new HBox(10);
        urlRow.setAlignment(Pos.CENTER_LEFT);

        methodCombo = new ComboBox<>();
        methodCombo.getItems().addAll("GET", "POST", "PUT", "DELETE");
        methodCombo.setValue("GET");
        methodCombo.getStyleClass().add("combo-input");
        methodCombo.setPrefWidth(110);

        urlField = new TextField();
        urlField.setPromptText("https://api.example.com/endpoint");
        urlField.getStyleClass().add("text-input");
        HBox.setHgrow(urlField, Priority.ALWAYS);

        Button sendBtn = new Button("⚡ Send");
        sendBtn.getStyleClass().add("primary-button");
        sendBtn.setPrefHeight(38);
        sendBtn.setOnAction(e -> sendRequest());

        urlRow.getChildren().addAll(methodCombo, urlField, sendBtn);

        // Headers and Body in columns
        HBox paramsRow = new HBox(15);

        // Headers
        VBox headersCol = new VBox(8);
        HBox.setHgrow(headersCol, Priority.ALWAYS);

        Label headersLabel = new Label("Headers (one per line: Key: Value)");
        headersLabel.getStyleClass().add("field-label");

        headersArea = new TextArea();
        headersArea.setPromptText("Content-Type: application/json\nAuthorization: Bearer <token>");
        headersArea.getStyleClass().add("text-area-input");
        headersArea.setPrefRowCount(4);
        headersArea.setWrapText(true);
        headersArea.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 12px;");

        headersCol.getChildren().addAll(headersLabel, headersArea);

        // Body
        VBox bodyCol = new VBox(8);
        HBox.setHgrow(bodyCol, Priority.ALWAYS);

        Label bodyLabel = new Label("Request Body (JSON)");
        bodyLabel.getStyleClass().add("field-label");

        bodyArea = new TextArea();
        bodyArea.setPromptText("{\n  \"key\": \"value\"\n}");
        bodyArea.getStyleClass().add("text-area-input");
        bodyArea.setPrefRowCount(4);
        bodyArea.setWrapText(true);
        bodyArea.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 12px;");

        bodyCol.getChildren().addAll(bodyLabel, bodyArea);

        paramsRow.getChildren().addAll(headersCol, bodyCol);

        // Quick test URLs
        HBox quickLinks = new HBox(8);
        quickLinks.setAlignment(Pos.CENTER_LEFT);
        Label quickLabel = new Label("Quick Test:");
        quickLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12px;");

        String[][] quickUrls = {
                {"JSONPlaceholder", "https://jsonplaceholder.typicode.com/posts/1"},
                {"HTTPBin", "https://httpbin.org/get"},
                {"Random User", "https://randomuser.me/api/"}
        };

        quickLinks.getChildren().add(quickLabel);
        for (String[] q : quickUrls) {
            Hyperlink link = new Hyperlink(q[0]);
            link.setStyle("-fx-text-fill: #06d6a0; -fx-font-size: 12px;");
            link.setOnAction(e -> {
                urlField.setText(q[1]);
                methodCombo.setValue("GET");
            });
            quickLinks.getChildren().add(link);
        }

        requestCard.getChildren().addAll(reqTitle, urlRow, paramsRow, quickLinks);

        // Status
        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        // Response card
        responseCard = new VBox(12);
        responseCard.getStyleClass().add("result-card");
        responseCard.setPadding(new Insets(20));
        responseCard.setVisible(false);
        responseCard.setManaged(false);

        Label resTitle = new Label("📥  Response");
        resTitle.getStyleClass().add("card-title");

        HBox resMetaRow = new HBox(20);
        resMetaRow.setAlignment(Pos.CENTER_LEFT);

        responseStatusLabel = new Label();
        responseStatusLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        responseTimeLabel = new Label();
        responseTimeLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13px;");

        resMetaRow.getChildren().addAll(responseStatusLabel, responseTimeLabel);

        responseArea = new TextArea();
        responseArea.setEditable(false);
        responseArea.getStyleClass().add("text-area-input");
        responseArea.setPrefRowCount(16);
        responseArea.setWrapText(true);
        responseArea.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 13px;");
        VBox.setVgrow(responseArea, Priority.ALWAYS);

        responseCard.getChildren().addAll(resTitle, resMetaRow, responseArea);

        content.getChildren().addAll(header, subtitle, requestCard, statusLabel, responseCard);

        // Wrap in ScrollPane
        root = new ScrollPane(content);
        root.setFitToWidth(true);
        root.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
    }

    private void sendRequest() {
        String url = urlField.getText().trim();
        if (url.isEmpty()) {
            statusLabel.setText("⚠ Please enter a URL");
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }

        String method = methodCombo.getValue();
        statusLabel.setText("🔄 Sending " + method + " request...");
        statusLabel.setStyle("-fx-text-fill: #aaa;");
        responseCard.setVisible(false);
        responseCard.setManaged(false);

        // Parse headers
        Map<String, String> headers = new LinkedHashMap<>();
        String headersText = headersArea.getText().trim();
        if (!headersText.isEmpty()) {
            for (String line : headersText.split("\n")) {
                int idx = line.indexOf(':');
                if (idx > 0) {
                    headers.put(line.substring(0, idx).trim(), line.substring(idx + 1).trim());
                }
            }
        }

        String body = bodyArea.getText().trim();

        new Thread(() -> {
            try {
                ApiResponse response = controller.sendRequest(method, url, headers, body);
                javafx.application.Platform.runLater(() -> displayResponse(response));
            } catch (Exception ex) {
                javafx.application.Platform.runLater(() -> {
                    statusLabel.setText("❌ Request failed: " + ex.getMessage());
                    statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
                    responseCard.setVisible(false);
                    responseCard.setManaged(false);
                });
            }
        }).start();
    }

    private void displayResponse(ApiResponse response) {
        statusLabel.setText("✅ Response received");
        statusLabel.setStyle("-fx-text-fill: #4ecca3;");

        responseStatusLabel.setText("Status: " + response.getStatusText());
        responseStatusLabel.setStyle(response.getStatusStyle() + " -fx-font-size: 16px; -fx-font-weight: bold;");

        responseTimeLabel.setText("⏱ " + response.getResponseTimeMs() + " ms");

        responseArea.setText(response.getPrettyBody());

        responseCard.setVisible(true);
        responseCard.setManaged(true);
    }

    public ScrollPane getRoot() {
        return root;
    }
}
