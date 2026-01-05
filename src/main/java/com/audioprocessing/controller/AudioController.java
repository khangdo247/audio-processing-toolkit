package com.audioprocessing.controller;

import com.audioprocessing.model.*;
import com.audioprocessing.model.processors.*;
import com.audioprocessing.view.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.application.Platform;

import java.io.File;

public class AudioController {

    @FXML private WaveformCanvas originalWaveform;
    @FXML private WaveformCanvas processedWaveform;
    @FXML private TimelineSelector timelineSelector;

    @FXML private Label fileInfoLabel;
    @FXML private Label statusLabel;

    @FXML private CheckBox noiseReductionCheck;
    @FXML private Slider noiseStrengthSlider;
    @FXML private Label noiseStrengthLabel;

    @FXML private CheckBox normalizationCheck;
    @FXML private Slider targetDbSlider;
    @FXML private Label targetDbLabel;

    @FXML private CheckBox silenceTrimCheck;

    @FXML private CheckBox resampleCheck;
    @FXML private ComboBox<String> sampleRateCombo;

    private AudioData originalAudio;
    private AudioData processedAudio;
    private final AudioFileManager fileManager;
    private final AudioPlayer originalPlayer;
    private final AudioPlayer processedPlayer;

    public AudioController() {
        this.fileManager = new AudioFileManager();
        this.originalPlayer = new AudioPlayer();
        this.processedPlayer = new AudioPlayer();
    }

    @FXML
    public void initialize() {
        setupSliderListeners();

        sampleRateCombo.getItems().addAll("8000 Hz", "16000 Hz", "22050 Hz", "44100 Hz", "48000 Hz");
        sampleRateCombo.setValue("16000 Hz");

        processedWaveform.setWaveColor(Color.web("#2196F3"));
    }

    private void setupSliderListeners() {
        noiseStrengthSlider.valueProperty().addListener((obs, old, newVal) ->
            noiseStrengthLabel.setText(String.format("%.0f%%", newVal.doubleValue()))
        );

        targetDbSlider.valueProperty().addListener((obs, old, newVal) ->
            targetDbLabel.setText(String.format("%.0fdB", newVal.doubleValue()))
        );
    }

    @FXML
    private void handleLoadAudio() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Audio File");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Audio Files", "*.wav", "*.mp3"),
            new FileChooser.ExtensionFilter("WAV Files", "*.wav"),
            new FileChooser.ExtensionFilter("MP3 Files", "*.mp3")
        );

        File file = fileChooser.showOpenDialog(fileInfoLabel.getScene().getWindow());
        if (file != null) {
            loadAudioFile(file);
        }
    }

    private void loadAudioFile(File file) {
        new Thread(() -> {
            try {
                updateStatus("Loading audio file...");
                AudioData audio = fileManager.loadAudioFile(file);

                Platform.runLater(() -> {
                    originalAudio = audio;
                    processedAudio = null;

                    originalWaveform.setSamples(originalAudio.getSamples());
                    
                    processedWaveform.clear();

                    timelineSelector.setDuration(originalAudio.getDurationSeconds());

                    String info = String.format("%s | %.1fs | %d Hz | %d ch | %.2f MB",
                        file.getName(),
                        audio.getDurationSeconds(),
                        audio.getSampleRate(),
                        audio.getChannels(),
                        file.length() / (1024.0 * 1024.0)
                    );
                    fileInfoLabel.setText(info);

                    updateStatus("Ready");
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    updateStatus("Error loading file");
                    showError("Load Error", "Failed to load audio file", e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void handleSaveAudio() {
        if (processedAudio == null) {
            showError("Save Error", "No processed audio", "Please load and process audio first");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Processed Audio");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("WAV Files", "*.wav")
        );
        fileChooser.setInitialFileName("processed_audio.wav");

        File file = fileChooser.showSaveDialog(fileInfoLabel.getScene().getWindow());
        if (file != null) {
            saveAudioFile(file);
        }
    }

    private void saveAudioFile(File file) {
        new Thread(() -> {
            try {
                updateStatus("Saving audio file...");
                fileManager.saveAudioFile(processedAudio, file);
                Platform.runLater(() -> updateStatus("Audio saved successfully"));
            } catch (Exception e) {
                Platform.runLater(() -> {
                    updateStatus("Error saving file");
                    showError("Save Error", "Failed to save audio file", e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void handleReset() {
        if (originalAudio != null) {
            processedAudio = null;
            processedWaveform.clear();
            
            noiseReductionCheck.setSelected(false);
            normalizationCheck.setSelected(false);
            silenceTrimCheck.setSelected(false);
            resampleCheck.setSelected(false);
            sampleRateCombo.setValue("16000 Hz");
            
            timelineSelector.reset();
            
            updateStatus("Reset to original");
        }
    }

    @FXML
    private void handleApplyProcessing() {
        if (originalAudio == null) {
            showError("Processing Error", "No audio loaded", "Please load an audio file first");
            return;
        }

        new Thread(() -> {
            try {
                updateStatus("Processing audio...");

                ProcessingPipeline pipeline = new ProcessingPipeline();
                
                // Extract the selected segment from timeline
                AudioData inputAudio = originalAudio.extractSegment(
                    timelineSelector.getStartPosition(),
                    timelineSelector.getEndPosition()
                );

                if (noiseReductionCheck.isSelected()) {
                    double strength = noiseStrengthSlider.getValue() / 100.0;
                    pipeline.addProcessor(new NoiseReducer(strength, 0.001));
                }

                if (normalizationCheck.isSelected()) {
                    double targetDb = targetDbSlider.getValue();
                    pipeline.addProcessor(new Normalizer(targetDb, Normalizer.NormalizationType.RMS));
                }

                if (silenceTrimCheck.isSelected()) {
                    pipeline.addProcessor(new SilenceTrimmer(-40, 100));
                }

                if (resampleCheck.isSelected()) {
                    String rateText = sampleRateCombo.getValue();
                    int sampleRate = Integer.parseInt(rateText.split(" ")[0]);
                    pipeline.addProcessor(new Resampler(sampleRate));
                }

                AudioData result = pipeline.execute(inputAudio);

                Platform.runLater(() -> {
                    processedAudio = result;

                    processedWaveform.setSamples(processedAudio.getSamples());
                    updateStatus(String.format("Processing complete (%d processors applied)",
                        pipeline.getProcessorCount()));
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    updateStatus("Processing error");
                    showError("Processing Error", "Failed to process audio", e.getMessage());
                    e.printStackTrace();
                });
            }
        }).start();
    }

    @FXML
    private void handlePlayOriginal() {
        if (originalAudio != null) {
            AudioData segment = originalAudio.extractSegment(
                timelineSelector.getStartPosition(),
                timelineSelector.getEndPosition()
            );
            originalPlayer.play(segment);
            updateStatus("Playing original audio...");
        }
    }

    @FXML
    private void handleStopOriginal() {
        originalPlayer.stop();
        updateStatus("Playback stopped");
    }

    @FXML
    private void handlePlayProcessed() {
        if (processedAudio != null) {
            processedPlayer.play(processedAudio);
            updateStatus("Playing processed audio...");
        } else {
            showError("Playback Error", "No processed audio", "Please apply processing first");
        }
    }

    @FXML
    private void handleStopProcessed() {
        processedPlayer.stop();
        updateStatus("Playback stopped");
    }

    private void updateStatus(String message) {
        Platform.runLater(() -> statusLabel.setText(message));
    }

    private void showError(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
