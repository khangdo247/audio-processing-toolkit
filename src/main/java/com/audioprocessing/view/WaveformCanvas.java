package com.audioprocessing.view;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class WaveformCanvas extends Canvas {
    private float[] samples;
    private Color waveColor = Color.web("#333333");
    private static final double CANVAS_WIDTH = 700;
    private static final double CANVAS_HEIGHT = 100;

    public WaveformCanvas() {
        super(CANVAS_WIDTH, CANVAS_HEIGHT);
        drawEmptyState();
    }

    @Override
    public boolean isResizable() {
        return false;
    }

    @Override
    public double prefWidth(double height) {
        return CANVAS_WIDTH;
    }

    @Override
    public double prefHeight(double width) {
        return CANVAS_HEIGHT;
    }

    @Override
    public double minWidth(double height) {
        return CANVAS_WIDTH;
    }

    @Override
    public double minHeight(double width) {
        return CANVAS_HEIGHT;
    }

    @Override
    public double maxWidth(double height) {
        return CANVAS_WIDTH;
    }

    @Override
    public double maxHeight(double width) {
        return CANVAS_HEIGHT;
    }

    public void setSamples(float[] samples) {
        this.samples = samples;
        draw();
    }

    public void setWaveColor(Color color) {
        this.waveColor = color;
        draw();
    }

    private void drawEmptyState() {
        GraphicsContext gc = getGraphicsContext2D();

        gc.setFill(Color.web("#FAFAFA"));
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        gc.setStroke(Color.web("#E0E0E0"));
        gc.setLineWidth(1.0);
        gc.strokeLine(0, CANVAS_HEIGHT / 2, CANVAS_WIDTH, CANVAS_HEIGHT / 2);

        gc.setFill(Color.web("#CCCCCC"));
        gc.fillText("No audio loaded", CANVAS_WIDTH / 2 - 40, CANVAS_HEIGHT / 2 + 5);
    }

    private void draw() {
        if (samples == null || samples.length == 0) {
            drawEmptyState();
            return;
        }

        GraphicsContext gc = getGraphicsContext2D();

        gc.setFill(Color.web("#FAFAFA"));
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        gc.setStroke(Color.web("#E0E0E0"));
        gc.setLineWidth(1.0);
        gc.strokeLine(0, CANVAS_HEIGHT / 2, CANVAS_WIDTH, CANVAS_HEIGHT / 2);

        gc.setStroke(waveColor);
        gc.setLineWidth(1.5);

        int samplesPerPixel = Math.max(1, samples.length / (int) CANVAS_WIDTH);
        double centerY = CANVAS_HEIGHT / 2;

        for (int x = 0; x < CANVAS_WIDTH - 1; x++) {
            int startIndex = x * samplesPerPixel;
            int endIndex = Math.min(startIndex + samplesPerPixel, samples.length);

            if (startIndex >= samples.length) break;

            float max = 0;
            for (int i = startIndex; i < endIndex; i++) {
                max = Math.max(max, Math.abs(samples[i]));
            }

            double amplitude = max * (CANVAS_HEIGHT / 2) * 0.9;
            double y1 = centerY - amplitude;
            double y2 = centerY + amplitude;

            gc.strokeLine(x, y1, x, y2);
        }
    }

    public void clear() {
        samples = null;
        drawEmptyState();
    }
}
