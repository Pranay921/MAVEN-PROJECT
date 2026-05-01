package com.devops.multitool.view;

import com.devops.multitool.controller.NotesController;
import com.devops.multitool.model.Note;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * View for the Notes Manager tool.
 */
public class NotesView {

    private final VBox root;
    private final NotesController controller = new NotesController();

    private TextField titleField;
    private TextArea contentArea;
    private ListView<String> notesList;
    private ObservableList<String> notesItems;
    private List<Note> currentNotes;
    private Label statusLabel;

    public NotesView() {
        root = new VBox(20);
        root.getStyleClass().add("tool-panel");
        root.setPadding(new Insets(30));

        // Header
        Label header = new Label("📝  Notes Manager");
        header.getStyleClass().add("tool-header");

        Label subtitle = new Label("Create, view, and manage your notes locally");
        subtitle.getStyleClass().add("tool-subtitle");

        // Main content — split into editor and list
        HBox mainContent = new HBox(20);
        mainContent.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(mainContent, Priority.ALWAYS);

        // Editor section
        VBox editor = new VBox(12);
        editor.getStyleClass().add("result-card");
        editor.setPadding(new Insets(20));
        HBox.setHgrow(editor, Priority.ALWAYS);

        Label editorTitle = new Label("✏  Write a Note");
        editorTitle.getStyleClass().add("card-title");

        Label titleLabel = new Label("Title");
        titleLabel.getStyleClass().add("field-label");
        titleField = new TextField();
        titleField.setPromptText("Enter note title");
        titleField.getStyleClass().add("text-input");

        Label contentLabel = new Label("Content");
        contentLabel.getStyleClass().add("field-label");
        contentArea = new TextArea();
        contentArea.setPromptText("Write your note here...");
        contentArea.getStyleClass().add("text-area-input");
        contentArea.setPrefRowCount(10);
        contentArea.setWrapText(true);
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        Button saveBtn = new Button("💾 Save Note");
        saveBtn.getStyleClass().add("primary-button");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setOnAction(e -> saveNote());

        editor.getChildren().addAll(editorTitle, titleLabel, titleField, contentLabel, contentArea, saveBtn);

        // Notes list section
        VBox listSection = new VBox(12);
        listSection.getStyleClass().add("result-card");
        listSection.setPadding(new Insets(20));
        listSection.setPrefWidth(300);

        Label listTitle = new Label("📋  Saved Notes");
        listTitle.getStyleClass().add("card-title");

        notesItems = FXCollections.observableArrayList();
        notesList = new ListView<>(notesItems);
        notesList.getStyleClass().add("notes-list");
        notesList.setPrefHeight(300);
        VBox.setVgrow(notesList, Priority.ALWAYS);

        notesList.setOnMouseClicked(e -> {
            int idx = notesList.getSelectionModel().getSelectedIndex();
            if (idx >= 0 && idx < currentNotes.size()) {
                Note selected = currentNotes.get(idx);
                titleField.setText(selected.getTitle());
                contentArea.setText(selected.getContent());
            }
        });

        HBox listButtons = new HBox(10);
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.getStyleClass().add("secondary-button");
        refreshBtn.setOnAction(e -> refreshNotes());

        Button deleteBtn = new Button("🗑 Delete");
        deleteBtn.getStyleClass().add("danger-button");
        deleteBtn.setOnAction(e -> deleteNote());

        HBox.setHgrow(refreshBtn, Priority.ALWAYS);
        HBox.setHgrow(deleteBtn, Priority.ALWAYS);
        refreshBtn.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setMaxWidth(Double.MAX_VALUE);
        listButtons.getChildren().addAll(refreshBtn, deleteBtn);

        listSection.getChildren().addAll(listTitle, notesList, listButtons);

        mainContent.getChildren().addAll(editor, listSection);

        // Status
        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        root.getChildren().addAll(header, subtitle, statusLabel, mainContent);

        // Load initial notes
        refreshNotes();
    }

    private void saveNote() {
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();

        if (title.isEmpty()) {
            statusLabel.setText("⚠ Please enter a title");
            statusLabel.setStyle("-fx-text-fill: #e94560;");
            return;
        }
        if (content.isEmpty()) {
            statusLabel.setText("⚠ Please enter some content");
            statusLabel.setStyle("-fx-text-fill: #e94560;");
            return;
        }

        Note note = new Note(title, content);
        controller.saveNote(note);

        titleField.clear();
        contentArea.clear();
        statusLabel.setText("✅ Note saved successfully!");
        statusLabel.setStyle("-fx-text-fill: #4ecca3;");
        refreshNotes();
    }

    private void deleteNote() {
        int idx = notesList.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            statusLabel.setText("⚠ Please select a note to delete");
            statusLabel.setStyle("-fx-text-fill: #e94560;");
            return;
        }
        controller.deleteNote(idx);
        titleField.clear();
        contentArea.clear();
        statusLabel.setText("🗑 Note deleted");
        statusLabel.setStyle("-fx-text-fill: #4ecca3;");
        refreshNotes();
    }

    private void refreshNotes() {
        currentNotes = controller.loadNotes();
        notesItems.clear();
        for (Note note : currentNotes) {
            notesItems.add(note.toString());
        }
    }

    public VBox getRoot() {
        return root;
    }
}
