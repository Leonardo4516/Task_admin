package com.dashboard.components;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Fondo de particulas conectadas por lineas finas, estilo "particles.js".
 * La densidad/velocidad se puede ajustar con setActivityLevel() para que
 * el fondo "reaccione" a la carga real del sistema (ej. uso de CPU).
 */
public class ParticleBackground extends Canvas {

    private static final int PARTICLE_COUNT = 60;
    private static final double CONNECT_DISTANCE = 130;
    private static final double BASE_SPEED = 0.15;
    private static final Color PARTICLE_COLOR = Color.web("#8b5cf6", 0.55);
    private static final Color LINE_COLOR = Color.web("#8b5cf6", 0.12);

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();
    private AnimationTimer timer;

    // Multiplicador de velocidad/actividad, pensado para conectarse a metricas reales despues
    private double activityLevel = 1.0;

    public ParticleBackground(double width, double height) {
        super(width, height);
        initParticles(width, height);

        // Que el canvas se redimensione junto con la ventana
        widthProperty().addListener((obs, oldVal, newVal) -> draw());
        heightProperty().addListener((obs, oldVal, newVal) -> draw());
    }

    private void initParticles(double width, double height) {
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            double x = random.nextDouble() * width;
            double y = random.nextDouble() * height;
            double vx = (random.nextDouble() - 0.5) * BASE_SPEED;
            double vy = (random.nextDouble() - 0.5) * BASE_SPEED;
            particles.add(new Particle(x, y, vx, vy));
        }
    }

    public void start() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                update();
                draw();
            }
        };
        timer.start();
    }

    public void stop() {
        if (timer != null) timer.stop();
    }

    /**
     * Ajusta que tan "activo" se ve el fondo (0.5 = calmado, 2.0 = agitado).
     * Pensado para llamarse con el % de uso de CPU u otra metrica en vivo.
     */
    public void setActivityLevel(double level) {
        this.activityLevel = Math.max(0.3, Math.min(level, 3.0));
    }

    private void update() {
        double w = getWidth();
        double h = getHeight();
        for (Particle p : particles) {
            p.x += p.vx * activityLevel;
            p.y += p.vy * activityLevel;

            if (p.x < 0 || p.x > w) p.vx *= -1;
            if (p.y < 0 || p.y > h) p.vy *= -1;
        }
    }

    private void draw() {
        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());

        // Lineas de conexion entre particulas cercanas
        for (int i = 0; i < particles.size(); i++) {
            Particle a = particles.get(i);
            for (int j = i + 1; j < particles.size(); j++) {
                Particle b = particles.get(j);
                double dist = distance(a, b);
                if (dist < CONNECT_DISTANCE) {
                    double opacity = 1 - (dist / CONNECT_DISTANCE);
                    gc.setStroke(LINE_COLOR.deriveColor(0, 1, 1, opacity));
                    gc.setLineWidth(0.6);
                    gc.strokeLine(a.x, a.y, b.x, b.y);
                }
            }
        }

        // Puntos de las particulas
        gc.setFill(PARTICLE_COLOR);
        for (Particle p : particles) {
            gc.fillOval(p.x - 1.5, p.y - 1.5, 3, 3);
        }
    }

    private double distance(Particle a, Particle b) {
        double dx = a.x - b.x;
        double dy = a.y - b.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public boolean isResizable() {
        return true;
    }

    private static class Particle {
        double x, y, vx, vy;

        Particle(double x, double y, double vx, double vy) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
        }
    }
}
