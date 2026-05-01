package com.devops.multitool.view;

import com.devops.multitool.controller.TaskSchedulerController;
import com.devops.multitool.model.ScheduledTask;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * View for the Task Scheduler tool.
 */
public class TaskSchedulerView {

    private final VBox root;
    private final TaskSchedulerController controller = new TaskSchedulerController();

    private TextField taskNameField, descField;
    private DatePicker datePicker;
    private Spinner<Integer> hourSpinner, minuteSpinner;
    private ListView<String> taskListView;
    private ObservableList<String> taskItems;
    private Label statusLabel;

    public TaskSchedulerView() {
        root = new VBox(20);
        root.getStyleClass().add("tool-panel");
        root.setPadding(new Insets(30));

        // Header
        Label header = new Label("⏱  Task Scheduler");
        header.getStyleClass().add("tool-header");

        Label subtitle = new Label("Schedule tasks with reminders — get notified when they're due");
        subtitle.getStyleClass().add("tool-subtitle");

        // Setup reminder callback
        controller.setOnReminder(task -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Task Reminder");
            alert.setHeaderText("⏰ Task Due!");
            alert.setContentText("Task: " + task.getName() + "\n\nScheduled: " + task.getFormattedDateTime());
            alert.showAndWait();
        });

        // Main content
        HBox mainContent = new HBox(20);
        VBox.setVgrow(mainContent, Priority.ALWAYS);

        // Add task card
        VBox addCard = new VBox(15);
        addCard.getStyleClass().add("result-card");
        addCard.setPadding(new Insets(20));
        HBox.setHgrow(addCard, Priority.ALWAYS);

        Label addTitle = new Label("➕  Add New Task");
        addTitle.getStyleClass().add("card-title");

        Label nameLabel = new Label("Task Name");
        nameLabel.getStyleClass().add("field-label");
        taskNameField = new TextField();
        taskNameField.setPromptText("Enter task name");
        taskNameField.getStyleClass().add("text-input");

        Label descLabel = new Label("Description (Optional)");
        descLabel.getStyleClass().add("field-label");
        descField = new TextField();
        descField.setPromptText("Enter description");
        descField.getStyleClass().add("text-input");

        Label dateLabel = new Label("Date");
        dateLabel.getStyleClass().add("field-label");
        datePicker = new DatePicker(LocalDate.now());
        datePicker.getStyleClass().add("text-input");
        datePicker.setMaxWidth(Double.MAX_VALUE);

        Label timeLabel = new Label("Time");
        timeLabel.getStyleClass().add("field-label");

        SpinnerValueFactory.IntegerSpinnerValueFactory hourFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, LocalTime.now().getHour());
        hourFactory.setWrapAround(true);
        hourSpinner = new Spinner<>(hourFactory);
        hourSpinner.setEditable(true);
        hourSpinner.setPrefWidth(90);
        hourSpinner.getStyleClass().add("text-input");
        // Commit typed value on focus lost
        hourSpinner.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused) {
                try {
                    int val = Integer.parseInt(hourSpinner.getEditor().getText());
                    if (val >= 0 && val <= 23) hourSpinner.getValueFactory().setValue(val);
                } catch (NumberFormatException ex) {
                    hourSpinner.getEditor().setText(String.valueOf(hourSpinner.getValue()));
                }
            }
        });

        Label colonLabel = new Label(":");
        colonLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #ccc;");

        SpinnerValueFactory.IntegerSpinnerValueFactory minuteFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, LocalTime.now().getMinute());
        minuteFactory.setWrapAround(true);
        minuteSpinner = new Spinner<>(minuteFactory);
        minuteSpinner.setEditable(true);
        minuteSpinner.setPrefWidth(90);
        minuteSpinner.getStyleClass().add("text-input");
        // Commit typed value on focus lost
        minuteSpinner.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused) {
                try {
                    int val = Integer.parseInt(minuteSpinner.getEditor().getText());
                    if (val >= 0 && val <= 59) minuteSpinner.getValueFactory().setValue(val);
                } catch (NumberFormatException ex) {
                    minuteSpinner.getEditor().setText(String.valueOf(minuteSpinner.getValue()));
                }
            }
        });

        HBox timeBox = new HBox(8, hourSpinner, colonLabel, minuteSpinner);
        timeBox.setAlignment(Pos.CENTER_LEFT);

        Button addBtn = new Button("➕ Add Task");
        addBtn.getStyleClass().add("primary-button");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setPrefHeight(42);
        addBtn.setOnAction(e -> addTask());

        addCard.getChildren().addAll(addTitle, nameLabel, taskNameField, descLabel, descField,
                dateLabel, datePicker, timeLabel, timeBox, addBtn);

        // Task list card
        VBox listCard = new VBox(12);
        listCard.getStyleClass().add("result-card");
        listCard.setPadding(new Insets(20));
        listCard.setPrefWidth(350);

        Label listTitle = new Label("📋  Scheduled Tasks");
        listTitle.getStyleClass().add("card-title");

        taskItems = FXCollections.observableArrayList();
        taskListView = new ListView<>(taskItems);
        taskListView.getStyleClass().add("notes-list");
        taskListView.setPrefHeight(300);
        VBox.setVgrow(taskListView, Priority.ALWAYS);

        HBox listBtns = new HBox(10);
        Button completeBtn = new Button("✅ Complete");
        completeBtn.getStyleClass().add("secondary-button");
        completeBtn.setOnAction(e -> completeTask());

        Button removeBtn = new Button("🗑 Remove");
        removeBtn.getStyleClass().add("danger-button");
        removeBtn.setOnAction(e -> removeTask());

        HBox.setHgrow(completeBtn, Priority.ALWAYS);
        HBox.setHgrow(removeBtn, Priority.ALWAYS);
        completeBtn.setMaxWidth(Double.MAX_VALUE);
        removeBtn.setMaxWidth(Double.MAX_VALUE);

        listBtns.getChildren().addAll(completeBtn, removeBtn);
        listCard.getChildren().addAll(listTitle, taskListView, listBtns);

        mainContent.getChildren().addAll(addCard, listCard);

        // Status
        statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        root.getChildren().addAll(header, subtitle, statusLabel, mainContent);
    }

    private void addTask() {
        String name = taskNameField.getText().trim();
        if (name.isEmpty()) {
            statusLabel.setText("⚠ Please enter a task name");
            statusLabel.setStyle("-fx-text-fill: #e94560;");
            return;
        }

        LocalDate date = datePicker.getValue();
        if (date == null) {
            statusLabel.setText("⚠ Please select a date");
            statusLabel.setStyle("-fx-text-fill: #e94560;");
            return;
        }

        LocalTime time = LocalTime.of(hourSpinner.getValue(), minuteSpinner.getValue());
        LocalDateTime dateTime = LocalDateTime.of(date, time);

        ScheduledTask task = new ScheduledTask(name, descField.getText().trim(), dateTime);
        controller.addTask(task);

        taskNameField.clear();
        descField.clear();
        statusLabel.setText("✅ Task added: " + name);
        statusLabel.setStyle("-fx-text-fill: #4ecca3;");
        refreshTaskList();
    }

    private void completeTask() {
        int idx = taskListView.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            statusLabel.setText("⚠ Select a task to complete");
            statusLabel.setStyle("-fx-text-fill: #e94560;");
            return;
        }
        controller.completeTask(idx);
        statusLabel.setText("✅ Task marked as complete");
        statusLabel.setStyle("-fx-text-fill: #4ecca3;");
        refreshTaskList();
    }

    private void removeTask() {
        int idx = taskListView.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            statusLabel.setText("⚠ Select a task to remove");
            statusLabel.setStyle("-fx-text-fill: #e94560;");
            return;
        }
        controller.removeTask(idx);
        statusLabel.setText("🗑 Task removed");
        statusLabel.setStyle("-fx-text-fill: #4ecca3;");
        refreshTaskList();
    }

    private void refreshTaskList() {
        taskItems.clear();
        for (ScheduledTask task : controller.getTasks()) {
            taskItems.add(task.toString());
        }
    }

    public VBox getRoot() {
        return root;
    }
}
