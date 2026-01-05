package com.audioprocessing.controller;

import com.audioprocessing.model.*;
import com.audioprocessing.model.processors.*;
import com.audioprocessing.model.processors.Normalizer.NormalizationType;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.DirectoryChooser;

import java.io.File;

public class BatchController {

    @FXML private TextField inputFolderField;
    @FXML private TextField outputFolderField;
    @FXML private Label fileCountLabel;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;
    @FXML private Button startButton;
    @FXML private Button cancelButton;

    @FXML private CheckBox noiseReductionCheck;
    @FXML private Slider noiseStrengthSlider;
    @FXML private Label noiseStrengthLabel;

    @FXML private CheckBox normalizationCheck;
    @FXML private Slider targetDbSlider;
    @FXML private Label targetDbLabel;

    @FXML private CheckBox silenceTrimCheck;

    @FXML private CheckBox resampleCheck;
    @FXML private ComboBox<String> sampleRateCombo;

    private BatchProcessor batchProcessor;
    private File inputFolder;
    private File outputFolder;

    @FXML
    public void initialize() {
        batchProcessor = new BatchProcessor();
        cancelButton.setDisable(true);

        noiseStrengthSlider.valueProperty().addListener((obs, old, newVal) ->
            noiseStrengthLabel.setText(String.format("%.0f%%", newVal.doubleValue()))
        );

        targetDbSlider.valueProperty().addListener((obs, old, newVal) ->
            targetDbLabel.setText(String.format("%.0fdB", newVal.doubleValue()))
        );

        sampleRateCombo.getItems().addAll("8000 Hz", "16000 Hz", "22050 Hz", "44100 Hz", "48000 Hz");
        sampleRateCombo.setValue("16000 Hz");
    }

    @FXML
    private void handleSelectInputFolder() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Select Input Folder");

        inputFolder = chooser.showDialog(inputFolderField.getScene().getWindow());

        if (inputFolder != null) {
            inputFolderField.setText(inputFolder.getAbsolutePath());
            updateFileCount();
        }
    }

    @FXML
    private void handleSelectOutputFolder() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Select Output Folder");

        outputFolder = chooser.showDialog(outputFolderField.getScene().getWindow());

        if (outputFolder != null) {
            outputFolderField.setText(outputFolder.getAbsolutePath());
        }
    }

    @FXML
    private void handleStart() {
        if (inputFolder == null || outputFolder == null) {
            showError("Please select input and output folders");
            return;
        }

        ProcessingPipeline pipeline = buildProfileFromUI();

        startButton.setDisable(true);
        cancelButton.setDisable(false);

        new Thread(() -> {
            try {
                batchProcessor.processBatch(inputFolder, outputFolder, pipeline,
                    new BatchProcessor.ProgressListener() {

                        @Override
                        public void onProgress(int completed, int total, String currentFile) {
                            Platform.runLater(() -> {
                                double progress = (double) completed / total;
                                progressBar.setProgress(progress);
                                statusLabel.setText(String.format("Processing: %s (%d/%d)",
                                    currentFile, completed, total));
                            });
                        }

                        @Override
                        public void onError(String fileName, String error) {
                            Platform.runLater(() -> {
                                System.err.println("Error processing " + fileName + ": " + error);
                            });
                        }

                        @Override
                        public void onComplete() {
                            Platform.runLater(() -> {
                                statusLabel.setText("Batch processing complete");
                                startButton.setDisable(false);
                                cancelButton.setDisable(true);
                            });
                        }
                    });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    showError("Batch processing failed: " + e.getMessage());
                    startButton.setDisable(false);
                    cancelButton.setDisable(true);
                });
            }
        }).start();
    }

    @FXML
    private void handleCancel() {
        batchProcessor.cancel();
        statusLabel.setText("Cancelled");
        startButton.setDisable(false);
        cancelButton.setDisable(true);
    }

    private ProcessingPipeline buildProfileFromUI() {
        ProcessingPipeline pipeline = new ProcessingPipeline();

        if (noiseReductionCheck.isSelected()) {
            pipeline.addProcessor(new NoiseReducer(noiseStrengthSlider.getValue() / 100.0, 0.001));
        }

        if (normalizationCheck.isSelected()) {
            pipeline.addProcessor(new Normalizer(targetDbSlider.getValue(), NormalizationType.PEAK));
        }

        if (silenceTrimCheck.isSelected()) {
            pipeline.addProcessor(new SilenceTrimmer(-40, 100));
        }

        if (resampleCheck.isSelected()) {
            String rateText = sampleRateCombo.getValue();
            int sampleRate = Integer.parseInt(rateText.split(" ")[0]);
            pipeline.addProcessor(new Resampler(sampleRate));
        }

        return pipeline;
    }

    private void updateFileCount() {
        File[] files = inputFolder.listFiles((dir, name) ->
            name.toLowerCase().endsWith(".wav"));

        int count = (files != null) ? files.length : 0;
        fileCountLabel.setText("Files found: " + count);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
