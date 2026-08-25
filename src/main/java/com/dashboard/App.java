package com.dashboard;

import com.dashboard.infrastructure.adapter.in.javafx.DashboardController;
import com.dashboard.infrastructure.adapter.in.javafx.components.ParticleBackground;
import com.dashboard.infrastructure.config.DependencyInjector;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class App extends Application {

    public static final int WINDOW_WIDTH = 1280;
    public static final int WINDOW_HEIGHT = 800;

    private DashboardController controller;

    @Override
    public void start(Stage stage) {
        // Wiring manual de dependencias
        DependencyInjector di = new DependencyInjector();

        // Fondo con particulas animadas (capa 1)
        ParticleBackground particleBackground = new ParticleBackground(WINDOW_WIDTH, WINDOW_HEIGHT);

        // Controlador que orquesta la UI (capa 2)
        controller = new DashboardController(di.getSystemMetrics(), particleBackground);
        StackPane dashboardLayout = controller.buildLayout();

        // Contenedor raiz: particulas abajo, dashboard encima
        StackPane root = new StackPane();
        root.getChildren().addAll(particleBackground, dashboardLayout);

        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/styles/dark-premium.css").toExternalForm());

        stage.setTitle("System Dashboard");
        stage.setScene(scene);
        stage.setMinWidth(1024);
        stage.setMinHeight(700);

        root.setOpacity(0);
        stage.show();
        FadeTransition fadeIn = new FadeTransition(Duration.millis(600), root);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        particleBackground.start();
        controller.startPolling();
    }

    @Override
    public void stop() {
        if (controller != null) {
            controller.stopPolling();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
