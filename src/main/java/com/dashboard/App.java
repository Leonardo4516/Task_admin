package com.dashboard;

import com.dashboard.components.ParticleBackground;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class App extends Application {

    public static final int WINDOW_WIDTH = 1280;
    public static final int WINDOW_HEIGHT = 800;

    @Override
    public void start(Stage stage) {
        // Fondo con particulas animadas (capa 1)
        ParticleBackground particleBackground = new ParticleBackground(WINDOW_WIDTH, WINDOW_HEIGHT);

        // Contenedor raiz: particulas abajo, UI del dashboard encima
        StackPane root = new StackPane();
        root.getChildren().add(particleBackground);

        // TODO: aqui se agrega el layout principal (sidebar + header + contenido)
        // root.getChildren().add(mainLayout);

        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/styles/dark-premium.css").toExternalForm());

        stage.setTitle("System Dashboard");
        stage.setScene(scene);
        stage.setMinWidth(1024);
        stage.setMinHeight(700);

        // Pequeña animacion de entrada (fade-in) al abrir la app
        root.setOpacity(0);
        stage.show();
        FadeTransition fadeIn = new FadeTransition(Duration.millis(600), root);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        particleBackground.start();
    }

    @Override
    public void stop() {
        // TODO: detener hilos de metricas / animaciones si quedan corriendo en background
    }

    public static void main(String[] args) {
        launch(args);
    }
}
