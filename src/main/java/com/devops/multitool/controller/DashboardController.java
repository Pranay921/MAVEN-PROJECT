package com.devops.multitool.controller;

import com.devops.multitool.view.*;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller for the Dashboard.
 * Manages navigation between tool views.
 */
public class DashboardController {

    private final StackPane contentArea;
    private final Map<String, Node> viewCache = new HashMap<>();

    public DashboardController(StackPane contentArea) {
        this.contentArea = contentArea;
    }

    /**
     * Navigate to a specific tool view.
     * Views are created lazily and cached.
     */
    public void navigateTo(String toolName) {
        Node view = viewCache.computeIfAbsent(toolName, this::createView);
        contentArea.getChildren().clear();
        contentArea.getChildren().add(view);
    }

    /**
     * Factory method to create tool views.
     */
    private Node createView(String toolName) {
        switch (toolName) {
            case "Weather":
                return new WeatherView().getRoot();
            case "Currency Converter":
                return new CurrencyView().getRoot();
            case "Notes Manager":
                return new NotesView().getRoot();
            case "System Info":
                return new SystemInfoView().getRoot();
            case "Password Generator":
                return new PasswordView().getRoot();
            case "File Organizer":
                return new FileOrganizerView().getRoot();
            case "Task Scheduler":
                return new TaskSchedulerView().getRoot();
            case "API Key Manager":
                return new ApiKeyView().getRoot();
            case "JSON Formatter":
                return new JsonFormatterView().getRoot();
            case "Disk Usage":
                return new DiskUsageView().getRoot();
            case "API Tester":
                return new ApiTesterView().getRoot();
            default:
                return new javafx.scene.control.Label("Unknown tool: " + toolName);
        }
    }
}
