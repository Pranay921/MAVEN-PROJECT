package com.devops.multitool.view;

import com.devops.multitool.controller.JsonFormatterController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;

/**
 * View for the JSON Formatter tool.
 */
public class JsonFormatterView {

    private final ScrollPane root;
    private final JsonFormatterController controller = new JsonFormatterController();

    private TextArea inputArea, outputArea;
    private Label statusLabel, statsLabel;

    public JsonFormatterView() {
        VBox content = new VBox(20);
        content.getStyleClass().add("tool-panel");
        content.setPadding(new Insets(30));

        // Header
        Label header = new Label("📦  JSON Formatter");
        header.getStyleClass().add("tool-header");

        Label subtitle = new Label("Format, minify, and validate JSON data instantly");
        subtitle.getStyleClass().add("tool-subtitle");

        // Action buttons row
        HBox actionRow = new HBox(12);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        Button formatBtn = new Button("✨ Format");
        formatBtn.getStyleClass().add("primary-button");
        formatBtn.setOnAction(e -> formatJson());

        Button minifyBtn = new Button("🗜 Minify");
        minifyBtn.getStyleClass().add("secondary-button");
        minifyBtn.setOnAction(e -> minifyJson());

        Button validateBtn = new Button("✅ Validate");
        validateBtn.getStyleClass().add("secondary-button");
        validateBtn.setOnAction(e -> validateJson());

        Button copyBtn = new Button("📋 Copy Output");
        copyBtn.getStyleClass().add("secondary-button");
        copyBtn.setOnAction(e -> copyOutput());

        Button clearBtn = new Button("🗑 Clear");
        clearBtn.getStyleClass().add("danger-button");
        clearBtn.setOnAction(e -> {
            inputArea.clear();
            outputArea.clear();
            statusLabel.setText("");
            statsLabel.setText("");
        });

        actionRow.getChildren().addAll(formatBtn, minifyBtn, validateBtn, copyBtn, clearBtn);

        // Status & stats row
        HBox statusRow = new HBox(20);
        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");
        statsLabel = new Label();
        statsLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12px;");
        statusRow.getChildren().addAll(statusLabel, statsLabel);

        // Editor area — side by side
        HBox editorArea = new HBox(15);
        VBox.setVgrow(editorArea, Priority.ALWAYS);

        // Input card
        VBox inputCard = new VBox(10);
        inputCard.getStyleClass().add("result-card");
        inputCard.setPadding(new Insets(15));
        HBox.setHgrow(inputCard, Priority.ALWAYS);

        Label inputTitle = new Label("📥  Input JSON");
        inputTitle.getStyleClass().add("card-title");

        inputArea = new TextArea();
        inputArea.setPromptText("Paste your JSON here...\n\n{\n  \"example\": \"value\"\n}");
        inputArea.getStyleClass().add("text-area-input");
        inputArea.setWrapText(true);
        inputArea.setPrefRowCount(18);
        inputArea.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 13px;");
        VBox.setVgrow(inputArea, Priority.ALWAYS);

        inputCard.getChildren().addAll(inputTitle, inputArea);

        // Output card
        VBox outputCard = new VBox(10);
        outputCard.getStyleClass().add("result-card");
        outputCard.setPadding(new Insets(15));
        HBox.setHgrow(outputCard, Priority.ALWAYS);

        Label outputTitle = new Label("📤  Output");
        outputTitle.getStyleClass().add("card-title");

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.getStyleClass().add("text-area-input");
        outputArea.setWrapText(true);
        outputArea.setPrefRowCount(18);
        outputArea.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 13px;");
        VBox.setVgrow(outputArea, Priority.ALWAYS);

        outputCard.getChildren().addAll(outputTitle, outputArea);

        editorArea.getChildren().addAll(inputCard, outputCard);

        content.getChildren().addAll(header, subtitle, actionRow, statusRow, editorArea);

        // Wrap in ScrollPane
        root = new ScrollPane(content);
        root.setFitToWidth(true);
        root.setFitToHeight(true);
        root.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
    }

    private void formatJson() {
        String input = inputArea.getText().trim();
        if (input.isEmpty()) {
            statusLabel.setText("⚠ Please paste some JSON first");
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }
        try {
            String formatted = controller.format(input);
            outputArea.setText(formatted);
            statusLabel.setText("✅ JSON formatted successfully!");
            statusLabel.setStyle("-fx-text-fill: #4ecca3;");
            statsLabel.setText(controller.getStats(input));
        } catch (Exception e) {
            statusLabel.setText("❌ Invalid JSON: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
            outputArea.clear();
        }
    }

    private void minifyJson() {
        String input = inputArea.getText().trim();
        if (input.isEmpty()) {
            statusLabel.setText("⚠ Please paste some JSON first");
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }
        try {
            String minified = controller.minify(input);
            outputArea.setText(minified);
            statusLabel.setText("✅ JSON minified! (" + input.length() + " → " + minified.length() + " chars)");
            statusLabel.setStyle("-fx-text-fill: #4ecca3;");
            statsLabel.setText("");
        } catch (Exception e) {
            statusLabel.setText("❌ Invalid JSON: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
        }
    }

    private void validateJson() {
        String input = inputArea.getText().trim();
        if (input.isEmpty()) {
            statusLabel.setText("⚠ Please paste some JSON first");
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }
        String error = controller.validate(input);
        if (error == null) {
            statusLabel.setText("✅ Valid JSON!");
            statusLabel.setStyle("-fx-text-fill: #4ecca3;");
            statsLabel.setText(controller.getStats(input));
            outputArea.setText("✅ JSON is valid!\n\n" + controller.getStats(input));
        } else {
            statusLabel.setText("❌ Invalid JSON: " + error);
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
            outputArea.setText("❌ Validation Failed\n\n" + error);
            statsLabel.setText("");
        }
    }

    private void copyOutput() {
        String output = outputArea.getText();
        if (output == null || output.isEmpty()) {
            statusLabel.setText("⚠ Nothing to copy");
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }
        ClipboardContent cc = new ClipboardContent();
        cc.putString(output);
        Clipboard.getSystemClipboard().setContent(cc);
        statusLabel.setText("📋 Output copied to clipboard!");
        statusLabel.setStyle("-fx-text-fill: #4ecca3;");
    }

    public ScrollPane getRoot() {
        return root;
    }
}
