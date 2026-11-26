package com.sehatharian.util;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Komponen animasi kanvas latar belakang banner SehatHarian.
 * Menghasilkan visual efek cairan/air yang saling bercampur secara organik:
 * gradasi biru tua (#162842) dan hijau limau (#9fe833) yang bergerak pelan dan
 * saling menyatu halus seperti tetesan tinta dalam air tanpa mengganggu keterbacaan teks.
 */
public class BannerAnimationCanvas extends Canvas {

    private static class LiquidParticle {
        double x, y;
        double vx, vy;
        double radius;
        double baseRadius;
        double phase;
        double speed;
        Color color;

        LiquidParticle(double x, double y, double radius, Color color, double speed) {
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.baseRadius = radius;
            this.color = color;
            this.speed = speed;
            this.phase = Math.random() * Math.PI * 2;
            this.vx = (Math.random() - 0.5) * 0.8;
            this.vy = (Math.random() - 0.5) * 0.8;
        }

        void update(double width, double height, double mouseX, double mouseY) {
            phase += speed;
            x += vx + Math.sin(phase) * 0.6;
            y += vy + Math.cos(phase * 0.8) * 0.5;

            // Efek interaksi mouse lembut
            double dx = x - mouseX;
            double dy = y - mouseY;
            double dist = Math.sqrt(dx * dx + dy * dy);
            if (dist < 180 && dist > 1) {
                x += (dx / dist) * 1.5;
                y += (dy / dist) * 1.5;
            }

            // Batas pantulan lembut
            if (x < -50) x = width + 50;
            if (x > width + 50) x = -50;
            if (y < -50) y = height + 50;
            if (y > height + 50) y = -50;

            radius = baseRadius + Math.sin(phase * 1.2) * 20;
        }
    }

    private final List<LiquidParticle> particles = new ArrayList<>();
    private AnimationTimer timer;
    private double mouseX = -999;
    private double mouseY = -999;
    private double wavePhase = 0;

    public BannerAnimationCanvas() {
        initParticles();
        setupListeners();
        startAnimation();
    }

    private void initParticles() {
        particles.clear();
        // Palet warna SehatHarian
        Color deepNavy = Color.web("#162842", 0.95);
        Color limeVibrant = Color.web("#9fe833", 0.45);
        Color limeSoft = Color.web("#bbf455", 0.35);
        Color cyanTeal = Color.web("#00e5ff", 0.25);
        Color mintGreen = Color.web("#6ee7b7", 0.30);

        particles.add(new LiquidParticle(120, 80, 110, limeVibrant, 0.012));
        particles.add(new LiquidParticle(320, 140, 140, limeSoft, 0.009));
        particles.add(new LiquidParticle(560, 90, 120, cyanTeal, 0.015));
        particles.add(new LiquidParticle(780, 160, 130, mintGreen, 0.011));
        particles.add(new LiquidParticle(950, 110, 100, limeVibrant, 0.013));
        particles.add(new LiquidParticle(450, 60, 90, limeSoft, 0.014));
    }

    private void setupListeners() {
        setOnMouseMoved(e -> {
            mouseX = e.getX();
            mouseY = e.getY();
        });
        setOnMouseExited(e -> {
            mouseX = -999;
            mouseY = -999;
        });
    }

    public void startAnimation() {
        if (timer != null) timer.stop();
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                render();
            }
        };
        timer.start();
    }

    public void stopAnimation() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    private void render() {
        double w = getWidth();
        double h = getHeight();
        if (w <= 0 || h <= 0) return;

        GraphicsContext gc = getGraphicsContext2D();

        // 1. Latar belakang dasar: gradasi deep navy elegan
        LinearGradient bgGrad = new LinearGradient(
            0, 0, w, h, false, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#111f33")),
            new Stop(0.5, Color.web("#162842")),
            new Stop(1, Color.web("#0e1a2b"))
        );
        gc.setFill(bgGrad);
        gc.fillRect(0, 0, w, h);

        // 2. Partikel metaball cairan
        for (LiquidParticle p : particles) {
            p.update(w, h, mouseX, mouseY);

            RadialGradient rad = new RadialGradient(
                0, 0, p.x, p.y, Math.max(10, p.radius), false, CycleMethod.NO_CYCLE,
                new Stop(0, p.color),
                new Stop(0.6, Color.color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), p.color.getOpacity() * 0.4)),
                new Stop(1, Color.color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(), 0.0))
            );
            gc.setFill(rad);
            gc.fillOval(p.x - p.radius, p.y - p.radius, p.radius * 2, p.radius * 2);
        }

        // 3. Gelombang cairan lembut (water wave overlay) di bagian bawah kanvas
        wavePhase += 0.015;
        gc.beginPath();
        gc.moveTo(0, h);
        for (double x = 0; x <= w; x += 15) {
            double waveY = h - 25 + Math.sin(x * 0.008 + wavePhase) * 12
                                  + Math.cos(x * 0.015 - wavePhase * 0.8) * 8;
            gc.lineTo(x, waveY);
        }
        gc.lineTo(w, h);
        gc.closePath();

        LinearGradient waveGrad = new LinearGradient(
            0, h - 40, 0, h, false, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#9fe833", 0.08)),
            new Stop(1, Color.web("#9fe833", 0.18))
        );
        gc.setFill(waveGrad);
        gc.fill();
    }
}
