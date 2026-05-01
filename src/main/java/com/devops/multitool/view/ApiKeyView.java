package com.devops.multitool.view;

import com.devops.multitool.controller.ApiKeyController;
import com.devops.multitool.model.ApiKey;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;

import java.util.List;

/**
 * View for the API Key Manager tool.
 */
public class ApiKeyView {

    private final ScrollPane root;
    private final ApiKeyController controller = new ApiKeyController();

    private TextField nameField, keyField;
    private ListView<String> keyListView;
    private ObservableList<String> keyItems;
    private List<ApiKey> currentKeys;
    private Label statusLabel;

    public ApiKeyView() {
        VBox content = new VBox(20);
        content.getStyleClass().add("tool-panel");
        content.setPadding(new Insets(30));

        // Header
        Label header = new Label("🔑  API Key Manager");
        header.getStyleClass().add("tool-header");

        Label subtitle = new Label("Store and retrieve your API keys securely");
        subtitle.getStyleClass().add("tool-subtitle");

        // Main content
        HBox mainContent = new HBox(20);
        VBox.setVgrow(mainContent, Priority.ALWAYS);

        // Add key card
        VBox addCard = new VBox(15);
        addCard.getStyleClass().add("result-card");
        addCard.setPadding(new Insets(20));
        HBox.setHgrow(addCard, Priority.ALWAYS);

        Label addTitle = new Label("➕  Store New Key");
        addTitle.getStyleClass().add("card-title");

        Label nameLabel = new Label("Service Name");
        nameLabel.getStyleClass().add("field-label");
        nameField = new TextField();
        nameField.setPromptText("e.g., OpenWeather, GitHub, AWS");
        nameField.getStyleClass().add("text-input");

        Label keyLabel = new Label("API Key");
        keyLabel.getStyleClass().add("field-label");
        keyField = new TextField();
        keyField.setPromptText("Paste your API key here");
        keyField.getStyleClass().add("text-input");

        Button saveBtn = new Button("🔒 Save Key");
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setPrefHeight(42);
        saveBtn.setOnAction(e -> saveKey());

        // Security note
        Label secNote = new Label("🛡 Keys are stored locally with Base64 encoding");
        secNote.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11px;");

        addCard.getChildren().addAll(addTitle, nameLabel, nameField, keyLabel, keyField, saveBtn, secNote);

        // Keys list card
        VBox listCard = new VBox(12);
        listCard.getStyleClass().add("result-card");
        listCard.setPadding(new Insets(20));
        listCard.setPrefWidth(380);

        Label listTitle = new Label("📋  Stored Keys");
        listTitle.getStyleClass().add("card-title");

        keyItems = FXCollections.observableArrayList();
        keyListView = new ListView<>(keyItems);
        keyListView.getStyleClass().add("notes-list");
        keyListView.setPrefHeight(300);
        VBox.setVgrow(keyListView, Priority.ALWAYS);

        HBox listBtns = new HBox(10);

        Button copyBtn = new Button("📋 Copy Key");
        copyBtn.getStyleClass().add("secondary-button");
        copyBtn.setOnAction(e -> copyKey());

        Button deleteBtn = new Button("🗑 Delete");
        deleteBtn.getStyleClass().add("danger-button");
        deleteBtn.setOnAction(e -> deleteKey());

        HBox.setHgrow(copyBtn, Priority.ALWAYS);
        HBox.setHgrow(deleteBtn, Priority.ALWAYS);
        copyBtn.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setMaxWidth(Double.MAX_VALUE);

        listBtns.getChildren().addAll(copyBtn, deleteBtn);
        listCard.getChildren().addAll(listTitle, keyListView, listBtns);

        mainContent.getChildren().addAll(addCard, listCard);

        // Status
        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        content.getChildren().addAll(header, subtitle, statusLabel, mainContent);

        // Wrap in ScrollPane
        root = new ScrollPane(content);
        root.setFitToWidth(true);
        root.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        // Load initial keys
        refreshKeys();
    }

    private void saveKey() {
        String name = nameField.getText().trim();
        String key = keyField.getText().trim();

        if (name.isEmpty()) {
            statusLabel.setText("⚠ Please enter a service name");
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }
        if (key.isEmpty()) {
            statusLabel.setText("⚠ Please enter the API key");
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }

        controller.saveKey(new ApiKey(name, key));
        nameField.clear();
        keyField.clear();
        statusLabel.setText("✅ Key saved securely!");
        statusLabel.setStyle("-fx-text-fill: #4ecca3;");
        refreshKeys();
    }

    private void copyKey() {
        int idx = keyListView.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            statusLabel.setText("⚠ Select a key to copy");
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }
        String keyValue = controller.getKeyValue(idx);
        ClipboardContent cc = new ClipboardContent();
        cc.putString(keyValue);
        Clipboard.getSystemClipboard().setContent(cc);
        statusLabel.setText("📋 Key copied to clipboard!");
        statusLabel.setStyle("-fx-text-fill: #4ecca3;");
    }

    private void deleteKey() {
        int idx = keyListView.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            statusLabel.setText("⚠ Select a key to delete");
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }
        controller.deleteKey(idx);
        statusLabel.setText("🗑 Key deleted");
        statusLabel.setStyle("-fx-text-fill: #4ecca3;");
        refreshKeys();
    }

    private void refreshKeys() {
        currentKeys = controller.loadKeys();
        keyItems.clear();
        for (ApiKey k : currentKeys) {
            keyItems.add(k.toString());
        }
    }

    public ScrollPane getRoot() {
        return root;
    }
}
