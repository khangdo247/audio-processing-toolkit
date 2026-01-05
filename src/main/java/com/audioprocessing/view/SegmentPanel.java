package com.audioprocessing.view;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class SegmentPanel extends VBox {
    
    private static int TOTAL_WIDTH = 700;
    private static int TOTAL_HEIGHT = 60;

    private Canvas canvas;
    private double PIXEL_PER_SECOND;
    private List<List<Double>> segmentPosition;
    private int HANDLE_WIDTH = 10;
    private boolean isDraggingStart;
    private boolean isDraggingEnd;
    private int draggingIndex;

    private VBox segmentInfo;
    private List<SegmentRow> segmentRows;
    private List<String> availableProfiles;

    private class SegmentRow extends HBox {
        private Label startLabel, endLabel, indexLabel;
        private ComboBox<String> profileCombo;
        private Button deleteButton;

        public SegmentRow(int index, double start, double end) {
            startLabel = new Label();
            endLabel = new Label();
            indexLabel = new Label();
            profileCombo = new ComboBox<>();
            deleteButton = new Button("Delete");

            deleteButton.setStyle(
                "-fx-background-color: #f44336;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-padding: 5 15;" +
                "-fx-background-radius: 4;" +
                "-fx-cursor: hand;"
            );

            deleteButton.setOnAction(e -> deleteSegment(this));

            startLabel.setText(String.format("%.2fs", start));
            endLabel.setText(String.format("%.2fs", end));
            indexLabel.setText(String.format("%d", index + 1));

            indexLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #333333; -fx-alignment: CENTER;");
            startLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #333333; -fx-alignment: CENTER;");
            endLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #333333; -fx-alignment: CENTER;");

            indexLabel.setMinWidth(50);
            indexLabel.setMaxWidth(50);
            indexLabel.setAlignment(javafx.geometry.Pos.CENTER);

            startLabel.setMinWidth(100);
            startLabel.setMaxWidth(100);
            startLabel.setAlignment(javafx.geometry.Pos.CENTER);

            endLabel.setMinWidth(100);
            endLabel.setMaxWidth(100);
            endLabel.setAlignment(javafx.geometry.Pos.CENTER);

            profileCombo.setMinWidth(200);
            profileCombo.setMaxWidth(200);
            profileCombo.getItems().addAll(availableProfiles);
            if (!availableProfiles.isEmpty()) {
                profileCombo.setValue(availableProfiles.get(0));
            }

            deleteButton.setMinWidth(80);
            deleteButton.setMaxWidth(80);

            setSpacing(0);
            setPadding(new Insets(10));
            setStyle("-fx-background-color: white; -fx-border-color: #E0E0E0; -fx-border-width: 0 1 1 1;");
            setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            getChildren().addAll(indexLabel, startLabel, endLabel, profileCombo, deleteButton);
        }

        public void updateTimes(double start, double end) {
            startLabel.setText(String.format("%.2fs" ,formatTime(start)));
            endLabel.setText(String.format("%.2fs", formatTime(end)));
        }

        private double formatTime(double position) {
            return position/PIXEL_PER_SECOND;
        }
    }


    public SegmentPanel(double duration, List<String> profileNames) {
        canvas = new Canvas(TOTAL_WIDTH, TOTAL_HEIGHT);

        PIXEL_PER_SECOND = TOTAL_WIDTH/duration;
        segmentPosition = new ArrayList<>();
        this.availableProfiles = profileNames != null ? profileNames : new ArrayList<>();

        canvas.setOnMousePressed(this::handleMouseClick);
        canvas.setOnMouseDragged(this::handleMouseDrag);
        canvas.setOnMouseReleased(this::handleMouseReleased);

        segmentInfo = new VBox();
        segmentInfo.setSpacing(0);
        segmentRows = new ArrayList<>();

        HBox tableHeader = createTableHeader();

        javafx.scene.control.ScrollPane scrollPane = new javafx.scene.control.ScrollPane(segmentInfo);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(200);
        scrollPane.setStyle("-fx-background-color: white; -fx-border-color: #E0E0E0; -fx-border-width: 1;");

        VBox tableContainer = new VBox(0);
        tableContainer.getChildren().addAll(tableHeader, scrollPane);

        setSpacing(15);
        setPadding(new Insets(10));
        getChildren().addAll(canvas, tableContainer);

        draw();
    }

    private HBox createTableHeader() {
        HBox header = new HBox(0);
        header.setPadding(new Insets(10));
        header.setStyle("-fx-background-color: #F5F5F5; -fx-border-color: #E0E0E0; -fx-border-width: 1 1 0 1;");
        header.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label idHeader = new Label("ID");
        idHeader.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        idHeader.setMinWidth(50);
        idHeader.setMaxWidth(50);
        idHeader.setAlignment(javafx.geometry.Pos.CENTER);

        Label startHeader = new Label("Start (s)");
        startHeader.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        startHeader.setMinWidth(100);
        startHeader.setMaxWidth(100);
        startHeader.setAlignment(javafx.geometry.Pos.CENTER);

        Label endHeader = new Label("End (s)");
        endHeader.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        endHeader.setMinWidth(100);
        endHeader.setMaxWidth(100);
        endHeader.setAlignment(javafx.geometry.Pos.CENTER);

        Label profileHeader = new Label("Profile");
        profileHeader.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        profileHeader.setMinWidth(200);
        profileHeader.setMaxWidth(200);
        profileHeader.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label actionHeader = new Label("Action");
        actionHeader.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        actionHeader.setMinWidth(80);
        actionHeader.setMaxWidth(80);
        actionHeader.setAlignment(javafx.geometry.Pos.CENTER);

        header.getChildren().addAll(idHeader, startHeader, endHeader, profileHeader, actionHeader);

        return header;
    }

    private void handleMouseClick(MouseEvent event) {
        double clickX = event.getX();
        for(int i = 0; i < segmentPosition.size(); i++) {
            List<Double> cord = segmentPosition.get(i);
            if((Math.abs(clickX-cord.get(0)) <= HANDLE_WIDTH)) {
                isDraggingStart = true;
                draggingIndex = i;
            }
            else if((Math.abs(clickX-cord.get(1)) <= HANDLE_WIDTH)) {
                isDraggingEnd = true;
                draggingIndex = i;
            }
        }
    }

    private void handleMouseDrag(MouseEvent event) {

        double x = event.getX();

        double maxBound;
        double minBound;
        
        if(isDraggingStart) {
            maxBound = segmentPosition.get(draggingIndex).get(1);
            if(draggingIndex > 0) {
                minBound = segmentPosition.get(draggingIndex-1).get(1);
            }
            else {
                minBound = 0;
            }
            if(x <= maxBound && x >= minBound) {
                segmentPosition.get(draggingIndex).set(0, x);
                segmentRows.get(draggingIndex).updateTimes(x, maxBound);
            }

            draw();
        }
        else if(isDraggingEnd) {
            minBound = segmentPosition.get(draggingIndex).get(0);
            if(draggingIndex < segmentPosition.size() - 1) {
                maxBound = segmentPosition.get(draggingIndex+1).get(0);
            }
            else {
                maxBound = TOTAL_WIDTH;
            }
            if(x <= maxBound && x >= minBound) {
                segmentPosition.get(draggingIndex).set(1, x);
                segmentRows.get(draggingIndex).updateTimes(minBound, x);
            }

            draw();
        }
    }

    private void handleMouseReleased(MouseEvent event) {

        isDraggingEnd = false;
        isDraggingStart = false;
        
    }

    private void draw() {

        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.setFill(Color.web("#F5F5F5"));
        gc.fillRect(0, 0, TOTAL_WIDTH, TOTAL_HEIGHT);

        for(int i = 0; i < segmentPosition.size(); i++) {
            double maxBound;
            double minBound;

            double startX = segmentPosition.get(i).get(0);
            double endX = segmentPosition.get(i).get(1);

            if(i > 0) {
                minBound = segmentPosition.get(i - 1).get(1);
                if(i < segmentPosition.size() - 1) {
                    maxBound = segmentPosition.get(i+1).get(0);
                }
                else {
                    maxBound = TOTAL_WIDTH;
                }
            }
            else {
                minBound = 0;
                if(segmentPosition.size() > 1) {
                    maxBound = segmentPosition.get(i+1).get(0);
                }
                else {
                    maxBound = TOTAL_WIDTH;
                }
            }
            gc.setFill(Color.web("#BDBDBD"));
            if(i == 0) {
                gc.fillRect(minBound, 10, startX-minBound, TOTAL_HEIGHT - 20);
            }
            else {
                gc.fillRect(minBound + HANDLE_WIDTH/2, 10, startX-(minBound + HANDLE_WIDTH/2), TOTAL_HEIGHT - 20);
            }
            gc.fillRect(endX, 10, maxBound - endX, TOTAL_HEIGHT - 20);

            gc.setFill(Color.web("#2196F3", 0.3));
            gc.fillRect(startX, 10, endX - startX, TOTAL_HEIGHT - 20);

            gc.setFill(Color.web("#2196F3"));
            gc.fillRect(startX - HANDLE_WIDTH / 2, 5, HANDLE_WIDTH, TOTAL_HEIGHT - 10);
            gc.fillRect(endX - HANDLE_WIDTH / 2, 5, HANDLE_WIDTH, TOTAL_HEIGHT - 10);
        }

    }

    public List<Double> addSegment() {
        double last;
        if(segmentPosition.size() > 0) {
            last = segmentPosition.get(segmentPosition.size() - 1).get(1);
        }
        else {
            last = 0;
        }

        double segmentWidth = 100.0;
        double newStart = last + 20;
        double newEnd = Math.min(newStart + segmentWidth, TOTAL_WIDTH);

        List<Double> newSegment = new ArrayList<>(Arrays.asList(newStart, newEnd));
        segmentPosition.add(newSegment);

        double startTime = newStart / PIXEL_PER_SECOND;
        double endTime = newEnd / PIXEL_PER_SECOND;

        SegmentRow segmentRow = new SegmentRow(segmentPosition.size()-1, startTime, endTime);
        segmentRows.add(segmentRow);
        segmentInfo.getChildren().add(segmentRow);

        draw();

        return Arrays.asList(startTime, endTime);
    }

    private void deleteSegment(SegmentRow row) {
        int currentIndex = segmentRows.indexOf(row);
        if(currentIndex == -1) return;

        segmentRows.remove(currentIndex);
        segmentPosition.remove(currentIndex);
        segmentInfo.getChildren().remove(currentIndex);

        for(int i = 0; i < segmentRows.size(); i++) {
            segmentRows.get(i).indexLabel.setText(String.format("%d", i + 1));
        }

        draw();
    }

    public List<SegmentConfig> getConfig() {
        List<SegmentConfig> configList = new ArrayList<>();

        for(int i = 0; i < segmentPosition.size(); i++) {
            String profileName = segmentRows.get(i).profileCombo.getValue();
            double startTime = segmentPosition.get(i).get(0) / PIXEL_PER_SECOND;
            double endTime = segmentPosition.get(i).get(1) / PIXEL_PER_SECOND;

            configList.add(new SegmentConfig(profileName, startTime, endTime));
        }

        return configList;
    }

    public static class SegmentConfig {
        public final String profileName;
        public final double startTime;
        public final double endTime;

        public SegmentConfig(String profileName, double startTime, double endTime) {
            this.profileName = profileName;
            this.startTime = startTime;
            this.endTime = endTime;
        }
    }

    public void clearSegments() {
        segmentPosition.clear();
        draw();
    }
}
