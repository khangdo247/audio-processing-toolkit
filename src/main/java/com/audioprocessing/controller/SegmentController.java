package com.audioprocessing.controller;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import com.audioprocessing.model.AudioData;
import com.audioprocessing.model.AudioFileManager;
import com.audioprocessing.model.AudioSegment;
import com.audioprocessing.model.InitializingProfile;
import com.audioprocessing.view.SegmentPanel;
import com.audioprocessing.view.WaveformCanvas;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

public class SegmentController {

    @FXML private Label fileInfo;
    @FXML private WaveformCanvas originalAudio;
    @FXML private VBox segmentContainer;
    @FXML private WaveformCanvas processedAudio;

    private SegmentPanel segmentPanel;

    private AudioData audioData;
    private AudioFileManager fileManager;
    private List<AudioSegment> segmentList;
    private InitializingProfile profileManager;
    private File currentFile;

    public SegmentController() {
        fileManager = new AudioFileManager();
        segmentList = new ArrayList<AudioSegment>();
        profileManager = InitializingProfile.getInstance();
    }

    @FXML
    private void handleBrowseFile() {
        FileChooser fileChooser = new FileChooser();

        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("AudioFile", "*.wav")
        );
        
        File file = fileChooser.showOpenDialog(fileInfo.getScene().getWindow());

        if(file != null) {
            currentFile = file;
            new Thread(() -> {
                try {
                    audioData = fileManager.loadAudioFile(file);

                    Platform.runLater(() -> {
                        String info = String.format("%s | %.1fs | %d Hz | %d ch | %.2f MB",
                            file.getName(),
                            audioData.getDurationSeconds(),
                            audioData.getSampleRate(),
                            audioData.getChannels(),
                            file.length() / (1024.0 * 1024.0)
                        );

                        originalAudio.setSamples(audioData.getSamples());

                        List<String> profileNames = new ArrayList<>(profileManager.getAllProfiles().keySet());
                        segmentPanel = new SegmentPanel(audioData.getDurationSeconds(), profileNames);

                        segmentContainer.getChildren().clear();
                        segmentContainer.getChildren().add(segmentPanel);

                        fileInfo.setText(info);
                    });
                }
                catch(Exception e) {
                    System.err.println(String.format("Error while loading Audio File: %s", e));
                }
            }).start();
        }
    }

    @FXML
    private void handleAddSegment() {
        if(segmentPanel != null) {
            segmentPanel.addSegment();
        }
    }

    @FXML
    private void handleApply() {
        segmentList.clear();

        List<SegmentPanel.SegmentConfig> configList = segmentPanel.getConfig();

        for(SegmentPanel.SegmentConfig config : configList) {
            segmentList.add(new AudioSegment(
                config.startTime,
                config.endTime,
                profileManager.getPipeline(config.profileName)
            ));
        }

        segmentList.sort((a, b) -> Double.compare(a.getStart(), b.getStart()));

        List<Float> resultSamples = new ArrayList<>();
        double lastProcessedTime = 0.0;

        for(AudioSegment segment : segmentList) {
            if(segment.getStart() > lastProcessedTime) {
                AudioData unprocessed = audioData.extractSegment(lastProcessedTime, segment.getStart());
                for(float sample : unprocessed.getSamples()) {
                    resultSamples.add(sample);
                }
            }

            AudioData segmentData = audioData.extractSegment(segment.getStart(), segment.getEnd());
            AudioData processed = segment.getPipeline().execute(segmentData);

            for(float sample : processed.getSamples()) {
                resultSamples.add(sample);
            }

            lastProcessedTime = segment.getEnd();
        }

        if(lastProcessedTime < audioData.getDurationSeconds()) {
            AudioData remaining = audioData.extractSegment(lastProcessedTime, audioData.getDurationSeconds());
            for(float sample : remaining.getSamples()) {
                resultSamples.add(sample);
            }
        }

        float[] finalSamples = new float[resultSamples.size()];
        for(int i = 0; i < resultSamples.size(); i++) {
            finalSamples[i] = resultSamples.get(i);
        }

        AudioData processedAudio = new AudioData(
            finalSamples,
            audioData.getSampleRate(),
            audioData.getChannels()
        );

        Platform.runLater(() -> {
            this.processedAudio.setSamples(finalSamples);
            this.processedAudio.setWaveColor(Color.web("#2196F3"));
        });

        String outputPath = currentFile.getParent() + File.separator +
                            currentFile.getName().replace(".wav", "_processed.wav");

        try {
            fileManager.saveAudioFile(processedAudio, new File(outputPath));
            System.out.println("Saved to: " + outputPath);
        } catch(Exception e) {
            System.err.println("Error saving file: " + e);
        }
    }

}
