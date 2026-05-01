package com.devops.multitool.view;

import com.devops.multitool.controller.CurrencyController;
import com.devops.multitool.model.CurrencyData;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * View for the Currency Converter tool.
 */
public class CurrencyView {

    private final VBox root;
    private final CurrencyController controller = new CurrencyController();

    private ComboBox<String> fromCombo, toCombo;
    private TextField amountField;
    private Label resultLabel, rateLabel, statusLabel;
    private VBox resultCard;

    public CurrencyView() {
        root = new VBox(20);
        root.getStyleClass().add("tool-panel");
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);

        // Header
        Label header = new Label("💱  Currency Converter");
        header.getStyleClass().add("tool-header");

        Label subtitle = new Label("Convert between 22+ world currencies with live exchange rates");
        subtitle.getStyleClass().add("tool-subtitle");

        // Converter card
        VBox converterCard = new VBox(20);
        converterCard.getStyleClass().add("result-card");
        converterCard.setMaxWidth(500);
        converterCard.setPadding(new Insets(30));

        // From currency
        Label fromLabel = new Label("From Currency");
        fromLabel.getStyleClass().add("field-label");
        fromCombo = new ComboBox<>();
        fromCombo.getItems().addAll(CurrencyController.CURRENCIES);
        fromCombo.setValue("USD");
        fromCombo.getStyleClass().add("combo-input");
        fromCombo.setMaxWidth(Double.MAX_VALUE);

        // Amount
        Label amtLabel = new Label("Amount");
        amtLabel.getStyleClass().add("field-label");
        amountField = new TextField("1.00");
        amountField.getStyleClass().add("text-input");
        amountField.setMaxWidth(Double.MAX_VALUE);

        // Swap button
        Button swapBtn = new Button("⇅ Swap");
        swapBtn.getStyleClass().add("secondary-button");
        swapBtn.setOnAction(e -> {
            String temp = fromCombo.getValue();
            fromCombo.setValue(toCombo.getValue());
            toCombo.setValue(temp);
        });

        HBox swapBox = new HBox(swapBtn);
        swapBox.setAlignment(Pos.CENTER);

        // To currency
        Label toLabel = new Label("To Currency");
        toLabel.getStyleClass().add("field-label");
        toCombo = new ComboBox<>();
        toCombo.getItems().addAll(CurrencyController.CURRENCIES);
        toCombo.setValue("INR");
        toCombo.getStyleClass().add("combo-input");
        toCombo.setMaxWidth(Double.MAX_VALUE);

        // Convert button
        Button convertBtn = new Button("💱 Convert");
        convertBtn.getStyleClass().add("primary-button");
        convertBtn.setMaxWidth(Double.MAX_VALUE);
        convertBtn.setPrefHeight(42);
        convertBtn.setOnAction(e -> convert());
        amountField.setOnAction(e -> convert());

        converterCard.getChildren().addAll(
            fromLabel, fromCombo,
            amtLabel, amountField,
            swapBox,
            toLabel, toCombo,
            convertBtn
        );

        // Status
        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        // Result card
        resultCard = new VBox(10);
        resultCard.getStyleClass().add("result-card");
        resultCard.setMaxWidth(500);
        resultCard.setPadding(new Insets(25));
        resultCard.setAlignment(Pos.CENTER);
        resultCard.setVisible(false);
        resultCard.setManaged(false);

        resultLabel = new Label();
        resultLabel.getStyleClass().add("result-temp");

        rateLabel = new Label();
        rateLabel.getStyleClass().add("detail-value");

        resultCard.getChildren().addAll(resultLabel, rateLabel);

        root.getChildren().addAll(header, subtitle, converterCard, statusLabel, resultCard);
    }

    private void convert() {
        String from = fromCombo.getValue();
        String to = toCombo.getValue();
        String amountText = amountField.getText().trim();

        if (from == null || to == null) {
            statusLabel.setText("⚠ Please select both currencies");
            statusLabel.setStyle("-fx-text-fill: #e94560;");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            statusLabel.setText("⚠ Please enter a valid number");
            statusLabel.setStyle("-fx-text-fill: #e94560;");
            return;
        }

        statusLabel.setText("🔄 Converting...");
        statusLabel.setStyle("-fx-text-fill: #aaa;");

        new Thread(() -> {
            try {
                CurrencyData data = controller.convert(from, to, amount);
                javafx.application.Platform.runLater(() -> {
                    statusLabel.setText("");
                    resultLabel.setText(String.format("%.2f %s = %.2f %s",
                            data.getAmount(), data.getFromCurrency(),
                            data.getConvertedAmount(), data.getToCurrency()));
                    rateLabel.setText(String.format("Exchange Rate: 1 %s = %.4f %s",
                            data.getFromCurrency(), data.getRate(), data.getToCurrency()));
                    resultCard.setVisible(true);
                    resultCard.setManaged(true);
                });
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

    public VBox getRoot() {
        return root;
    }
}
