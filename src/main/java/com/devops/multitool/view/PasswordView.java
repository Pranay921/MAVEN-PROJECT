package com.devops.multitool.view;

import com.devops.multitool.controller.PasswordController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;

/**
 * View for the Password Generator tool.
 */
public class PasswordView {

    private final VBox root;
    private final PasswordController controller = new PasswordController();

    private Spinner<Integer> lengthSpinner;
    private CheckBox uppercaseCheck, numbersCheck, symbolsCheck;
    private TextField passwordOutput;
    private Label strengthLabel, statusLabel;

    public PasswordView() {
        root = new VBox(20);
        root.getStyleClass().add("tool-panel");
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);

        // Header
        Label header = new Label("🔐  Password Generator");
        header.getStyleClass().add("tool-header");

        Label subtitle = new Label("Generate secure random passwords with custom options");
        subtitle.getStyleClass().add("tool-subtitle");

        // Options card
        VBox optionsCard = new VBox(18);
        optionsCard.getStyleClass().add("result-card");
        optionsCard.setMaxWidth(500);
        optionsCard.setPadding(new Insets(25));

        // Length
        Label lengthLabel = new Label("Password Length");
        lengthLabel.getStyleClass().add("field-label");
        lengthSpinner = new Spinner<>(4, 128, 16);
        lengthSpinner.setEditable(true);
        lengthSpinner.getStyleClass().add("text-input");
        lengthSpinner.setMaxWidth(Double.MAX_VALUE);

        // Checkboxes
        Label optionsLabel = new Label("Character Types");
        optionsLabel.getStyleClass().add("field-label");

        uppercaseCheck = new CheckBox("Include Uppercase (A-Z)");
        uppercaseCheck.setSelected(true);
        uppercaseCheck.getStyleClass().add("check-option");

        numbersCheck = new CheckBox("Include Numbers (0-9)");
        numbersCheck.setSelected(true);
        numbersCheck.getStyleClass().add("check-option");

        symbolsCheck = new CheckBox("Include Symbols (!@#$%...)");
        symbolsCheck.setSelected(true);
        symbolsCheck.getStyleClass().add("check-option");

        VBox checkboxes = new VBox(10, uppercaseCheck, numbersCheck, symbolsCheck);
        checkboxes.setPadding(new Insets(5, 0, 5, 10));

        // Generate button
        Button generateBtn = new Button("🎲 Generate Password");
        generateBtn.getStyleClass().add("primary-button");
        generateBtn.setMaxWidth(Double.MAX_VALUE);
        generateBtn.setPrefHeight(42);
        generateBtn.setOnAction(e -> generate());

        optionsCard.getChildren().addAll(lengthLabel, lengthSpinner, optionsLabel, checkboxes, generateBtn);

        // Output card
        VBox outputCard = new VBox(15);
        outputCard.getStyleClass().add("result-card");
        outputCard.setMaxWidth(500);
        outputCard.setPadding(new Insets(25));

        Label outputTitle = new Label("Generated Password");
        outputTitle.getStyleClass().add("card-title");

        passwordOutput = new TextField();
        passwordOutput.setEditable(false);
        passwordOutput.getStyleClass().addAll("text-input", "password-output");
        passwordOutput.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace; -fx-font-size: 16px;");

        // Strength indicator
        strengthLabel = new Label();
        strengthLabel.getStyleClass().add("detail-value");

        // Copy button
        Button copyBtn = new Button("📋 Copy to Clipboard");
        copyBtn.getStyleClass().add("secondary-button");
        copyBtn.setMaxWidth(Double.MAX_VALUE);
        copyBtn.setOnAction(e -> {
            String pwd = passwordOutput.getText();
            if (!pwd.isEmpty()) {
                ClipboardContent content = new ClipboardContent();
                content.putString(pwd);
                Clipboard.getSystemClipboard().setContent(content);
                statusLabel.setText("✅ Copied to clipboard!");
                statusLabel.setStyle("-fx-text-fill: #4ecca3;");
            }
        });

        // Regenerate button
        Button regenBtn = new Button("🔄 Regenerate");
        regenBtn.getStyleClass().add("secondary-button");
        regenBtn.setMaxWidth(Double.MAX_VALUE);
        regenBtn.setOnAction(e -> generate());

        HBox actionBtns = new HBox(10, copyBtn, regenBtn);
        HBox.setHgrow(copyBtn, Priority.ALWAYS);
        HBox.setHgrow(regenBtn, Priority.ALWAYS);

        outputCard.getChildren().addAll(outputTitle, passwordOutput, strengthLabel, actionBtns);

        // Status
        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        root.getChildren().addAll(header, subtitle, optionsCard, outputCard, statusLabel);

        // Generate initial password
        generate();
    }

    private void generate() {
        int length = lengthSpinner.getValue();
        boolean upper = uppercaseCheck.isSelected();
        boolean nums = numbersCheck.isSelected();
        boolean syms = symbolsCheck.isSelected();

        String password = controller.generatePassword(length, upper, nums, syms);
        passwordOutput.setText(password);

        String strength = controller.evaluateStrength(password);
        strengthLabel.setText("Strength: " + strength);

        switch (strength) {
            case "Weak":
                strengthLabel.setStyle("-fx-text-fill: #e94560;");
                break;
            case "Medium":
                strengthLabel.setStyle("-fx-text-fill: #f0a500;");
                break;
            case "Strong":
                strengthLabel.setStyle("-fx-text-fill: #4ecca3;");
                break;
        }

        statusLabel.setText("");
    }

    public VBox getRoot() {
        return root;
    }
}
