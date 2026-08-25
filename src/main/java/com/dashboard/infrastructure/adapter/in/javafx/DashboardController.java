// infrastructure/adapter/in/javafx — Controlador principal: orquesta UI del dashboard
package com.dashboard.infrastructure.adapter.in.javafx;

import com.dashboard.domain.model.SystemSnapshot;
import com.dashboard.domain.port.in.GetSystemMetricsUseCase;
import com.dashboard.infrastructure.adapter.in.javafx.components.ParticleBackground;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Controlador principal del dashboard.
 * Recibe los casos de uso por inyección y arma el layout.
 */
public class DashboardController {

    private final GetSystemMetricsUseCase getSystemMetrics;
    private final ParticleBackground particleBackground;
    private AnimationTimer pollingTimer;

    // Labels de métricas para actualizar en vivo
    private final Map<String, Label> metricLabels = new HashMap<>();

    public DashboardController(GetSystemMetricsUseCase getSystemMetrics,
                                ParticleBackground particleBackground) {
        this.getSystemMetrics = getSystemMetrics;
        this.particleBackground = particleBackground;
    }

    /**
     * Construye el layout principal del dashboard.
     * @return el nodo raíz del dashboard (se superpone sobre ParticleBackground)
     */
    public StackPane buildLayout() {
        StackPane dashboardRoot = new StackPane();
        dashboardRoot.setPadding(new Insets(20));

        BorderPane mainLayout = new BorderPane();
        mainLayout.setLeft(buildSidebar());
        mainLayout.setCenter(buildContent());

        dashboardRoot.getChildren().add(mainLayout);
        return dashboardRoot;
    }

    public void startPolling() {
        pollingTimer = new AnimationTimer() {
            private long lastUpdate = 0;
            private static final long INTERVAL_NS = 1_000_000_000L; // 1 segundo

            @Override
            public void handle(long now) {
                if (now - lastUpdate < INTERVAL_NS) return;
                lastUpdate = now;
                updateMetrics();
            }
        };
        pollingTimer.start();
    }

    public void stopPolling() {
        if (pollingTimer != null) {
            pollingTimer.stop();
        }
    }

    private void updateMetrics() {
        try {
            SystemSnapshot snapshot = getSystemMetrics.getMetrics();

            updateLabel("cpu-usage", String.format("%.1f%%", snapshot.cpu().usagePercent()));
            updateLabel("cpu-cores", String.format("%d / %d", snapshot.cpu().physicalCores(), snapshot.cpu().logicalCores()));
            updateLabel("cpu-freq", String.format("%.0f MHz", snapshot.cpu().frequencyMhz()));

            updateLabel("mem-usage", String.format("%.1f%%", snapshot.memory().usagePercent()));
            updateLabel("mem-used", String.format("%.1f GB", snapshot.memory().usedGigabytes()));
            updateLabel("mem-total", String.format("%.1f GB", snapshot.memory().totalGigabytes()));

            updateLabel("timestamp", snapshot.timestamp()
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("HH:mm:ss")));

            // Actualizar partículas según uso de CPU
            particleBackground.setActivityLevel(snapshot.cpu().usagePercent() / 30.0);

        } catch (Exception e) {
            updateLabel("timestamp", "Error: " + e.getMessage());
        }
    }

    private void updateLabel(String key, String value) {
        Label label = metricLabels.get(key);
        if (label != null) {
            label.setText(value);
        }
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(200);
        sidebar.setPadding(new Insets(16));

        Label logo = new Label("System Dashboard");
        logo.getStyleClass().add("title-text");

        Label item1 = new Label("  Overview");
        item1.getStyleClass().add("sidebar-item-active");

        Label item2 = new Label("  Processes");
        item2.getStyleClass().add("sidebar-item");

        Label item3 = new Label("  Network");
        item3.getStyleClass().add("sidebar-item");

        sidebar.getChildren().addAll(logo, item1, item2, item3);
        return sidebar;
    }

    private GridPane buildContent() {
        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);
        grid.setPadding(new Insets(0, 0, 0, 16));

        // Header
        Label header = new Label("System Overview");
        header.getStyleClass().add("title-text");
        grid.add(header, 0, 0, 3, 1);

        // CPU Card
        grid.add(buildMetricCard("CPU Usage", "cpu-usage", "—"), 0, 1);
        // Memory Card
        grid.add(buildMetricCard("Memory", "mem-usage", "—"), 1, 1);
        // Info Card
        grid.add(buildMetricCard("Last Update", "timestamp", "—"), 2, 1);

        // CPU Details
        grid.add(buildDetailCard("Cores", "cpu-cores", "—"), 0, 2);
        grid.add(buildDetailCard("Frequency", "cpu-freq", "—"), 1, 2);
        grid.add(buildDetailCard("Memory Used", "mem-used", "—"), 2, 2);

        return grid;
    }

    private VBox buildMetricCard(String title, String metricKey, String initialValue) {
        VBox card = new VBox(8);
        card.getStyleClass().add("metric-card");
        card.setPrefWidth(220);
        card.setPrefHeight(120);
        card.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("metric-label");

        Label valueLabel = new Label(initialValue);
        valueLabel.getStyleClass().add("metric-value");
        metricLabels.put(metricKey, valueLabel);

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    private VBox buildDetailCard(String title, String metricKey, String initialValue) {
        VBox card = new VBox(4);
        card.getStyleClass().add("metric-card");
        card.setPrefWidth(220);
        card.setPrefHeight(80);
        card.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("metric-label");

        Label valueLabel = new Label(initialValue);
        valueLabel.getStyleClass().add("metric-value");
        valueLabel.setStyle("-fx-font-size: 20px;");
        metricLabels.put(metricKey, valueLabel);

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }
}
