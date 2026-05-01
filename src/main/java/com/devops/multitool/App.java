package com.devops.multitool;

import com.devops.multitool.view.DashboardView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Main JavaFX Application class.
 * Sets up the primary stage with the Dashboard view.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        DashboardView dashboard = new DashboardView();
        Scene scene = new Scene(dashboard.getRoot(), 1100, 750);

        // Load CSS stylesheet
        String css = getClass().getResource("/styles/style.css").toExternalForm();
        scene.getStylesheets().add(css);

        primaryStage.setTitle("DevOps Multi-Tool");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
