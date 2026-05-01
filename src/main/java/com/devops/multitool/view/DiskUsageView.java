package com.devops.multitool.view;

import com.devops.multitool.controller.DiskUsageController;
import com.devops.multitool.controller.DiskUsageController.DiskEntry;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * View for the Disk Usage Analyzer tool.
 */
public class DiskUsageView {

    private final ScrollPane root;
    private final DiskUsageController controller = new DiskUsageController();

    private TextField pathField;
    private VBox resultsContainer;
    private Label statusLabel;

    public DiskUsageView() {
        VBox content = new VBox(20);
        content.getStyleClass().add("tool-panel");
        content.setPadding(new Insets(30));

        // Header
        Label header = new Label("💾  Disk Usage Analyzer");
        header.getStyleClass().add("tool-header");

        Label subtitle = new Label("Analyze folder sizes and find large files on your system");
        subtitle.getStyleClass().add("tool-subtitle");

        // Drive info card
        VBox driveCard = new VBox(12);
        driveCard.getStyleClass().add("result-card");
        driveCard.setPadding(new Insets(20));

        Label driveTitle = new Label("🖴  Drive Overview");
        driveTitle.getStyleClass().add("card-title");

        GridPane driveGrid = new GridPane();
        driveGrid.setHgap(25);
        driveGrid.setVgap(10);
        driveGrid.setPadding(new Insets(10, 0, 0, 0));

        // Headers
        String[] driveHeaders = {"Drive", "Total", "Used", "Free", "Usage"};
        for (int i = 0; i < driveHeaders.length; i++) {
            Label h = new Label(driveHeaders[i]);
            h.getStyleClass().add("detail-title");
            h.setMinWidth(80);
            driveGrid.add(h, i, 0);
        }

        List<String[]> drives = controller.getDriveInfo();
        for (int r = 0; r < drives.size(); r++) {
            String[] d = drives.get(r);
            for (int c = 0; c < d.length; c++) {
                Label val = new Label(d[c]);
                val.getStyleClass().add("detail-value");
                val.setStyle(c == 4 ? "-fx-text-fill: #fbbf24;" : "");
                driveGrid.add(val, c, r + 1);
            }

            // Usage bar
            try {
                double pct = Double.parseDouble(d[4].replace("%", "")) / 100.0;
                ProgressBar bar = new ProgressBar(pct);
                bar.setPrefWidth(120);
                bar.setPrefHeight(12);
                bar.setStyle(pct > 0.85 ? "-fx-accent: #ef4444;" : "-fx-accent: #06d6a0;");
                driveGrid.add(bar, 5, r + 1);
            } catch (Exception e) {
                // ignore
            }
        }

        driveCard.getChildren().addAll(driveTitle, driveGrid);

        // Scan section
        HBox scanRow = new HBox(12);
        scanRow.setAlignment(Pos.CENTER_LEFT);

        pathField = new TextField(System.getProperty("user.home"));
        pathField.getStyleClass().add("text-input");
        pathField.setPrefWidth(400);
        HBox.setHgrow(pathField, Priority.ALWAYS);

        Button scanBtn = new Button("🔍 Scan Folder");
        scanBtn.getStyleClass().add("primary-button");
        scanBtn.setOnAction(e -> scanDirectory());

        Button largeBtn = new Button("📊 Top 10 Large Files");
        largeBtn.getStyleClass().add("secondary-button");
        largeBtn.setOnAction(e -> findLargeFiles());

        scanRow.getChildren().addAll(pathField, scanBtn, largeBtn);

        // Status
        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        // Results
        resultsContainer = new VBox(10);

        content.getChildren().addAll(header, subtitle, driveCard, scanRow, statusLabel, resultsContainer);

        // Wrap in ScrollPane
        root = new ScrollPane(content);
        root.setFitToWidth(true);
        root.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
    }

    private void scanDirectory() {
        String path = pathField.getText().trim();
        if (path.isEmpty()) {
            statusLabel.setText("⚠ Please enter a directory path");
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }

        statusLabel.setText("🔄 Scanning...");
        statusLabel.setStyle("-fx-text-fill: #aaa;");

        new Thread(() -> {
            try {
                List<DiskEntry> entries = controller.scanDirectory(path);
                javafx.application.Platform.runLater(() -> displayResults(entries, "Folder Contents: " + path));
            } catch (Exception ex) {
                javafx.application.Platform.runLater(() -> {
                    statusLabel.setText("❌ Error: " + ex.getMessage());
                    statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
                });
            }
        }).start();
    }

    private void findLargeFiles() {
        String path = pathField.getText().trim();
        if (path.isEmpty()) {
            statusLabel.setText("⚠ Please enter a directory path");
            statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
            return;
        }

        statusLabel.setText("🔄 Searching for large files...");
        statusLabel.setStyle("-fx-text-fill: #aaa;");

        new Thread(() -> {
            try {
                List<DiskEntry> entries = controller.findLargestFiles(path, 10);
                javafx.application.Platform.runLater(() -> displayResults(entries, "Top 10 Largest Files in: " + path));
            } catch (Exception ex) {
                javafx.application.Platform.runLater(() -> {
                    statusLabel.setText("❌ Error: " + ex.getMessage());
                    statusLabel.setStyle("-fx-text-fill: #ff6b6b;");
                });
            }
        }).start();
    }

    private void displayResults(List<DiskEntry> entries, String title) {
        resultsContainer.getChildren().clear();
        statusLabel.setText("✅ Found " + entries.size() + " items");
        statusLabel.setStyle("-fx-text-fill: #4ecca3;");

        VBox card = new VBox(10);
        card.getStyleClass().add("result-card");
        card.setPadding(new Insets(20));

        Label cardTitle = new Label("📂  " + title);
        cardTitle.getStyleClass().add("card-title");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(6);
        grid.setPadding(new Insets(10, 0, 0, 0));

        // Headers
        Label nameHeader = new Label("Name");
        nameHeader.getStyleClass().add("detail-title");
        nameHeader.setMinWidth(300);
        Label sizeHeader = new Label("Size");
        sizeHeader.getStyleClass().add("detail-title");
        sizeHeader.setMinWidth(100);
        Label typeHeader = new Label("Type");
        typeHeader.getStyleClass().add("detail-title");

        grid.add(nameHeader, 0, 0);
        grid.add(sizeHeader, 1, 0);
        grid.add(typeHeader, 2, 0);

        long totalSize = 0;
        for (int i = 0; i < entries.size(); i++) {
            DiskEntry entry = entries.get(i);
            totalSize += entry.getSize();

            Label name = new Label((entry.isDirectory() ? "📁 " : "📄 ") + entry.getName());
            name.setStyle("-fx-text-fill: #e0e0e0; -fx-font-size: 13px;");
            name.setMaxWidth(350);
            name.setWrapText(false);

            Label size = new Label(DiskUsageController.formatBytes(entry.getSize()));
            size.setStyle("-fx-text-fill: #fbbf24; -fx-font-size: 13px; -fx-font-weight: bold;");

            Label type = new Label(entry.isDirectory() ? "Folder" : "File");
            type.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12px;");

            grid.add(name, 0, i + 1);
            grid.add(size, 1, i + 1);
            grid.add(type, 2, i + 1);
        }

        // Total
        Label totalLabel = new Label("Total: " + DiskUsageController.formatBytes(totalSize));
        totalLabel.setStyle("-fx-text-fill: #06d6a0; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 0 0 0;");

        card.getChildren().addAll(cardTitle, grid, totalLabel);
        resultsContainer.getChildren().add(card);
    }

    public ScrollPane getRoot() {
        return root;
    }
}
