package com.devops.multitool.view;

import com.devops.multitool.controller.FileOrganizerController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;

import java.io.File;

/**
 * View for the File Organizer tool.
 */
public class FileOrganizerView {

    private final VBox root;
    private final FileOrganizerController controller = new FileOrganizerController();

    private TextField pathField;
    private TextArea logArea;
    private Label statusLabel;

    public FileOrganizerView() {
        root = new VBox(20);
        root.getStyleClass().add("tool-panel");
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);

        // Header
        Label header = new Label("📁  File Organizer");
        header.getStyleClass().add("tool-header");

        Label subtitle = new Label("Automatically sort files into categorized folders (Images, Docs, Videos, etc.)");
        subtitle.getStyleClass().add("tool-subtitle");

        // Input card
        VBox inputCard = new VBox(15);
        inputCard.getStyleClass().add("result-card");
        inputCard.setMaxWidth(600);
        inputCard.setPadding(new Insets(25));

        Label pathLabel = new Label("Directory Path");
        pathLabel.getStyleClass().add("field-label");

        HBox pathBox = new HBox(10);
        pathField = new TextField();
        pathField.setPromptText("Enter directory path or use Browse...");
        pathField.getStyleClass().add("text-input");
        HBox.setHgrow(pathField, Priority.ALWAYS);

        Button browseBtn = new Button("📂 Browse");
        browseBtn.getStyleClass().add("secondary-button");
        browseBtn.setOnAction(e -> browseDirectory());

        pathBox.getChildren().addAll(pathField, browseBtn);

        // Warning
        Label warningLabel = new Label("⚠ Warning: This will move files into subfolders. Use on a test directory first!");
        warningLabel.setStyle("-fx-text-fill: #f0a500; -fx-font-size: 12px;");
        warningLabel.setWrapText(true);

        // Categories info
        Label catTitle = new Label("File Categories:");
        catTitle.getStyleClass().add("field-label");

        GridPane catGrid = new GridPane();
        catGrid.setHgap(20);
        catGrid.setVgap(5);
        String[][] categories = {
            {"📸 Images", "jpg, png, gif, svg..."},
            {"📄 Documents", "pdf, doc, txt, xls..."},
            {"🎬 Videos", "mp4, avi, mkv, mov..."},
            {"🎵 Music", "mp3, wav, flac, aac..."},
            {"📦 Archives", "zip, rar, 7z, tar..."},
            {"💻 Code", "java, py, js, html..."},
            {"⚙ Executables", "exe, msi, jar, apk..."},
            {"📎 Other", "Everything else"}
        };

        for (int i = 0; i < categories.length; i++) {
            Label catName = new Label(categories[i][0]);
            catName.getStyleClass().add("detail-title");
            catName.setMinWidth(120);
            Label catExts = new Label(categories[i][1]);
            catExts.getStyleClass().add("detail-value");
            catGrid.add(catName, i % 2 * 2, i / 2);
            catGrid.add(catExts, i % 2 * 2 + 1, i / 2);
        }

        // Organize button
        Button organizeBtn = new Button("📁 Organize Files");
        organizeBtn.getStyleClass().add("primary-button");
        organizeBtn.setMaxWidth(Double.MAX_VALUE);
        organizeBtn.setPrefHeight(42);
        organizeBtn.setOnAction(e -> organizeFiles());

        inputCard.getChildren().addAll(pathLabel, pathBox, warningLabel, catTitle, catGrid, organizeBtn);

        // Status
        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        // Log area
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.getStyleClass().add("text-area-input");
        logArea.setPrefRowCount(10);
        logArea.setMaxWidth(600);
        logArea.setVisible(false);
        logArea.setManaged(false);
        VBox.setVgrow(logArea, Priority.ALWAYS);

        root.getChildren().addAll(header, subtitle, inputCard, statusLabel, logArea);
    }

    private void browseDirectory() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Select Directory to Organize");

        File selected = chooser.showDialog(root.getScene().getWindow());
        if (selected != null) {
            pathField.setText(selected.getAbsolutePath());
        }
    }

    private void organizeFiles() {
        String path = pathField.getText().trim();
        if (path.isEmpty()) {
            statusLabel.setText("⚠ Please enter a directory path");
            statusLabel.setStyle("-fx-text-fill: #e94560;");
            return;
        }

        statusLabel.setText("🔄 Organizing files...");
        statusLabel.setStyle("-fx-text-fill: #aaa;");

        new Thread(() -> {
            try {
                String result = controller.organizeFiles(path);
                javafx.application.Platform.runLater(() -> {
                    logArea.setText(result);
                    logArea.setVisible(true);
                    logArea.setManaged(true);

                    if (result.startsWith("Error")) {
                        statusLabel.setText("❌ " + result.split("\n")[0]);
                        statusLabel.setStyle("-fx-text-fill: #e94560;");
                    } else {
                        statusLabel.setText("✅ Files organized successfully!");
                        statusLabel.setStyle("-fx-text-fill: #4ecca3;");
                    }
                });
            } catch (Exception ex) {
                javafx.application.Platform.runLater(() -> {
                    statusLabel.setText("❌ Error: " + ex.getMessage());
                    statusLabel.setStyle("-fx-text-fill: #e94560;");
                });
            }
        }).start();
    }

    public VBox getRoot() {
        return root;
    }
}
