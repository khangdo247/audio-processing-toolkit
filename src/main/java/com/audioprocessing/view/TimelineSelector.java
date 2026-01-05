package com.audioprocessing.view;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class TimelineSelector extends VBox {
    private final Canvas canvas;
    private final Label rangeLabel;

    private final DoubleProperty startPosition;
    private final DoubleProperty endPosition;
    private double duration;

    private static final double HANDLE_WIDTH = 10;
    private static final double CANVAS_WIDTH = 700;
    private static final double CANVAS_HEIGHT = 60;
    private boolean draggingStart = false;
    private boolean draggingEnd = false;

    public TimelineSelector() {
        this.canvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        this.rangeLabel = new Label("Selection: 0.00s - 0.00s");
        this.startPosition = new SimpleDoubleProperty(0.0);
        this.endPosition = new SimpleDoubleProperty(1.0);
        this.duration = 0.0;

        setupUI();
        setupEventHandlers();

        startPosition.addListener((obs, old, newVal) -> updateDisplay());
        endPosition.addListener((obs, old, newVal) -> updateDisplay());
    }

    private void setupUI() {
        rangeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666;");

        getChildren().addAll(canvas, rangeLabel);
        setSpacing(5);
        setPadding(new Insets(10));
    }

    private void setupEventHandlers() {
        canvas.setOnMousePressed(this::handleMousePressed);
        canvas.setOnMouseDragged(this::handleMouseDragged);
        canvas.setOnMouseReleased(this::handleMouseReleased);
    }

    public void setDuration(double durationSeconds) {
        this.duration = durationSeconds;
        startPosition.set(0.0);
        endPosition.set(duration);
        updateDisplay();
    }

    public void reset() {
        if (duration > 0) {
            startPosition.set(0.0);
            endPosition.set(duration);
            updateDisplay();
        }
    }

    private void handleMousePressed(MouseEvent event) {
        if (duration <= 0) return;

        double x = event.getX();
        double startX = (startPosition.get() / duration) * CANVAS_WIDTH;
        double endX = (endPosition.get() / duration) * CANVAS_WIDTH;

        if (Math.abs(x - startX) < HANDLE_WIDTH) {
            draggingStart = true;
        } else if (Math.abs(x - endX) < HANDLE_WIDTH) {
            draggingEnd = true;
        }
    }

    private void handleMouseDragged(MouseEvent event) {
        if (duration <= 0) return;

        double x = Math.max(0, Math.min(event.getX(), CANVAS_WIDTH));
        double position = (x / CANVAS_WIDTH) * duration;

        if (draggingStart) {
            if (position < endPosition.get()) {
                startPosition.set(position);
            }
        } else if (draggingEnd) {
            if (position > startPosition.get()) {
                endPosition.set(position);
            }
        }
    }

    private void handleMouseReleased(MouseEvent event) {
        draggingStart = false;
        draggingEnd = false;
    }

    private void updateDisplay() {
        draw();
        rangeLabel.setText(String.format("Selection: %.2fs - %.2fs (Duration: %.2fs)",
            startPosition.get(), endPosition.get(), endPosition.get() - startPosition.get()));
    }

    private void draw() {
        if (duration <= 0) {
            return;
        }

        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.setFill(Color.web("#F5F5F5"));
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        gc.setFill(Color.web("#E0E0E0"));
        gc.fillRect(0, 10, CANVAS_WIDTH, CANVAS_HEIGHT - 20);

        double startX = (startPosition.get() / duration) * CANVAS_WIDTH;
        double endX = (endPosition.get() / duration) * CANVAS_WIDTH;

        gc.setFill(Color.web("#BDBDBD"));
        gc.fillRect(0, 10, startX, CANVAS_HEIGHT - 20);
        gc.fillRect(endX, 10, CANVAS_WIDTH - endX, CANVAS_HEIGHT - 20);

        gc.setFill(Color.web("#2196F3", 0.3));
        gc.fillRect(startX, 10, endX - startX, CANVAS_HEIGHT - 20);

        gc.setFill(Color.web("#2196F3"));
        gc.fillRect(startX - HANDLE_WIDTH / 2, 5, HANDLE_WIDTH, CANVAS_HEIGHT - 10);
        gc.fillRect(endX - HANDLE_WIDTH / 2, 5, HANDLE_WIDTH, CANVAS_HEIGHT - 10);

        gc.setStroke(Color.web("#999999"));
        gc.setLineWidth(1);
        int numTicks = 10;
        for (int i = 0; i <= numTicks; i++) {
            double x = (i / (double) numTicks) * CANVAS_WIDTH;
            gc.strokeLine(x, CANVAS_HEIGHT - 5, x, CANVAS_HEIGHT);
        }
    }

    public double getStartPosition() {
        return startPosition.get();
    }

    public double getEndPosition() {
        return endPosition.get();
    }

    public DoubleProperty startPositionProperty() {
        return startPosition;
    }

    public DoubleProperty endPositionProperty() {
        return endPosition;
    }
}
