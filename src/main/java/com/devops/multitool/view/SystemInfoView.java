package com.devops.multitool.view;

import com.devops.multitool.controller.SystemInfoController;
import com.devops.multitool.model.SystemData;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

/**
 * View for the System Info tool.
 */
public class SystemInfoView {

    private final ScrollPane root;
    private final SystemInfoController controller = new SystemInfoController();

    public SystemInfoView() {
        VBox content = new VBox(20);
        content.getStyleClass().add("tool-panel");
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.TOP_CENTER);

        // Header
        Label header = new Label("📊  System Information");
        header.getStyleClass().add("tool-header");

        Label subtitle = new Label("View detailed information about your system");
        subtitle.getStyleClass().add("tool-subtitle");

        // Refresh button
        Button refreshBtn = new Button("🔄 Refresh System Info");
        refreshBtn.getStyleClass().add("primary-button");

        // Info cards container
        VBox cardsContainer = new VBox(15);
        cardsContainer.setMaxWidth(600);
        cardsContainer.setAlignment(Pos.CENTER);

        refreshBtn.setOnAction(e -> {
            cardsContainer.getChildren().clear();
            cardsContainer.getChildren().addAll(buildInfoCards());
        });

        // Load initial data
        cardsContainer.getChildren().addAll(buildInfoCards());

        content.getChildren().addAll(header, subtitle, refreshBtn, cardsContainer);

        // Wrap in ScrollPane for scrolling support
        root = new ScrollPane(content);
        root.setFitToWidth(true);
        root.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        root.setStyle("-fx-background-color: transparent; -fx-background: #0f0f1a;");
    }

    private VBox[] buildInfoCards() {
        SystemData data = controller.getSystemInfo();

        // OS Card
        VBox osCard = createInfoCard("🖥  Operating System", new String[][]{
            {"OS Name", data.getOsName()},
            {"OS Version", data.getOsVersion()},
            {"Architecture", data.getOsArch()}
        });

        // Java Card
        VBox javaCard = createInfoCard("☕  Java Runtime", new String[][]{
            {"Java Version", data.getJavaVersion()},
            {"Java Vendor", data.getJavaVendor()}
        });

        // Hardware Card
        VBox hwCard = createInfoCard("⚙  Hardware", new String[][]{
            {"CPU Cores", String.valueOf(data.getAvailableProcessors())},
            {"Total Memory (JVM)", SystemInfoController.formatBytes(data.getTotalMemory())},
            {"Free Memory (JVM)", SystemInfoController.formatBytes(data.getFreeMemory())},
            {"Max Memory (JVM)", SystemInfoController.formatBytes(data.getMaxMemory())}
        });

        // User Card
        VBox userCard = createInfoCard("👤  User Info", new String[][]{
            {"Username", data.getUserName()},
            {"Home Directory", data.getUserHome()}
        });

        return new VBox[]{osCard, javaCard, hwCard, userCard};
    }

    private VBox createInfoCard(String title, String[][] fields) {
        VBox card = new VBox(10);
        card.getStyleClass().add("result-card");
        card.setPadding(new Insets(20));

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title");
        card.getChildren().add(titleLabel);

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(8);

        for (int i = 0; i < fields.length; i++) {
            Label keyLabel = new Label(fields[i][0]);
            keyLabel.getStyleClass().add("detail-title");
            keyLabel.setMinWidth(150);

            Label valueLabel = new Label(fields[i][1]);
            valueLabel.getStyleClass().add("detail-value");
            valueLabel.setWrapText(true);

            grid.add(keyLabel, 0, i);
            grid.add(valueLabel, 1, i);
        }

        card.getChildren().add(grid);
        return card;
    }

    public ScrollPane getRoot() {
        return root;
    }
}
