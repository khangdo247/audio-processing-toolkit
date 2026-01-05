package com.audioprocessing.view;

import com.audioprocessing.controller.ProfileController;
import com.audioprocessing.model.AudioProcessor;
import com.audioprocessing.model.ProcessingPipeline;
import com.audioprocessing.model.processors.NoiseReducer;
import com.audioprocessing.model.processors.Normalizer;
import com.audioprocessing.model.processors.Resampler;
import com.audioprocessing.model.processors.SilenceTrimmer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class ProfileRow extends VBox {
    private String profileName;
    private ProcessingPipeline pipeline;
    private ProfileController controller;

    public ProfileRow(String name, ProcessingPipeline pipeline, ProfileController controller) {
        this.profileName = name;
        this.pipeline = pipeline;
        this.controller = controller;

        setupView();
    }

    private void setupView() {
        setSpacing(0);
        setPadding(new Insets(0));
        setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #E0E0E0;" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 4, 0, 0, 2);"
        );
        setMaxWidth(Double.MAX_VALUE);

        VBox headerBox = new VBox();
        headerBox.setPadding(new Insets(15, 15, 10, 15));
        headerBox.setStyle("-fx-background-color: #F5F5F5; -fx-background-radius: 8 8 0 0;");

        Label nameLabel = new Label(profileName);
        nameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333333;");

        headerBox.getChildren().add(nameLabel);

        Separator separator1 = new Separator();
        separator1.setStyle("-fx-background-color: #E0E0E0;");

        VBox processorsBox = new VBox(8);
        processorsBox.setPadding(new Insets(15));

        boolean hasNoiseReduction = false;
        boolean hasNormalization = false;
        boolean hasSilenceTrim = false;
        boolean hasResampling = false;
        String resamplerInfo = "";
        String normalizerInfo = "";

        for (AudioProcessor processor : pipeline.getProcessors()) {
            if (processor instanceof NoiseReducer) {
                hasNoiseReduction = true;
            } else if (processor instanceof Normalizer) {
                hasNormalization = true;
                normalizerInfo = processor.getName();
            } else if (processor instanceof SilenceTrimmer) {
                hasSilenceTrim = true;
            } else if (processor instanceof Resampler) {
                hasResampling = true;
                resamplerInfo = processor.getName();
            }
        }

        processorsBox.getChildren().add(createProcessorRow("Noise Reduction", hasNoiseReduction, ""));
        processorsBox.getChildren().add(createProcessorRow("Normalization", hasNormalization, normalizerInfo));
        processorsBox.getChildren().add(createProcessorRow("Silence Trimming", hasSilenceTrim, ""));
        processorsBox.getChildren().add(createProcessorRow("Resampling", hasResampling, resamplerInfo));

        Separator separator2 = new Separator();
        separator2.setStyle("-fx-background-color: #E0E0E0;");

        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10, 15, 15, 15));
        buttonBox.setAlignment(Pos.CENTER);

        Button editButton = new Button("Edit");
        editButton.setStyle(
            "-fx-background-color: #2196F3;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 8 20;" +
            "-fx-background-radius: 4;" +
            "-fx-cursor: hand;"
        );
        editButton.setOnMouseEntered(e -> editButton.setStyle(
            "-fx-background-color: #1976D2;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 8 20;" +
            "-fx-background-radius: 4;" +
            "-fx-cursor: hand;"
        ));
        editButton.setOnMouseExited(e -> editButton.setStyle(
            "-fx-background-color: #2196F3;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 8 20;" +
            "-fx-background-radius: 4;" +
            "-fx-cursor: hand;"
        ));
        editButton.setOnAction(e -> controller.loadProfileForEdit(profileName, pipeline));

        Button deleteButton = new Button("Delete");
        deleteButton.setStyle(
            "-fx-background-color: #f44336;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 8 20;" +
            "-fx-background-radius: 4;" +
            "-fx-cursor: hand;"
        );
        deleteButton.setOnMouseEntered(e -> deleteButton.setStyle(
            "-fx-background-color: #d32f2f;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 8 20;" +
            "-fx-background-radius: 4;" +
            "-fx-cursor: hand;"
        ));
        deleteButton.setOnMouseExited(e -> deleteButton.setStyle(
            "-fx-background-color: #f44336;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 8 20;" +
            "-fx-background-radius: 4;" +
            "-fx-cursor: hand;"
        ));
        deleteButton.setOnAction(e -> controller.deleteProfile(profileName));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        buttonBox.getChildren().addAll(spacer, editButton, deleteButton);

        getChildren().addAll(headerBox, separator1, processorsBox, separator2, buttonBox);
    }

    private HBox createProcessorRow(String processorName, boolean enabled, String details) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label statusLabel = new Label(enabled ? "✓" : "✗");
        statusLabel.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            (enabled ? "-fx-text-fill: #4CAF50;" : "-fx-text-fill: #CCCCCC;")
        );
        statusLabel.setMinWidth(20);

        Label nameLabel = new Label(processorName);
        nameLabel.setStyle(
            "-fx-font-size: 14px;" +
            (enabled ? "-fx-text-fill: #333333;" : "-fx-text-fill: #999999;")
        );

        row.getChildren().addAll(statusLabel, nameLabel);

        if (enabled && details != null && !details.isEmpty() && !details.equals(processorName)) {
            Label detailsLabel = new Label(details);
            detailsLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666666; -fx-font-style: italic;");
            row.getChildren().add(detailsLabel);
        }

        return row;
    }

    public String getProfileName() {
        return profileName;
    }

    public ProcessingPipeline getPipeline() {
        return pipeline;
    }
}
