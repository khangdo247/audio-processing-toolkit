package com.audioprocessing.controller;

import java.util.List;
import java.util.Map;

import com.audioprocessing.model.InitializingProfile;
import com.audioprocessing.model.ProcessingPipeline;
import com.audioprocessing.model.processors.NoiseReducer;
import com.audioprocessing.model.processors.Normalizer;
import com.audioprocessing.model.processors.Resampler;
import com.audioprocessing.model.processors.SilenceTrimmer;
import com.audioprocessing.model.processors.Normalizer.NormalizationType;
import com.audioprocessing.model.AudioProcessor;
import com.audioprocessing.view.ProfileRow;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;


public class ProfileController {

    @FXML private VBox vBox;

    @FXML private TextField profileName;

    @FXML private CheckBox noiseReductionCheck;
    @FXML private Slider noiseStrengthSlider;
    @FXML private Label noiseStrengthLabel;

    @FXML private CheckBox normalizationCheck;
    @FXML private Slider targetDbSlider;
    @FXML private Label targetDbLabel;

    @FXML private CheckBox silenceTrimCheck;

    @FXML private CheckBox resampleCheck;
    @FXML private ComboBox<String> sampleRateCombo;

    @FXML private javafx.scene.control.Button createButton;
    @FXML private javafx.scene.control.Button cancelButton;

    private InitializingProfile profileManager;
    private boolean isEditMode = false;
    private String editingProfileName;

    public ProfileController() {
        profileManager = InitializingProfile.getInstance();
    }

    @FXML
    public void initialize() {
        sampleRateCombo.getItems().addAll("8000 Hz", "16000 Hz", "22050 Hz", "44100 Hz", "48000 Hz");
        sampleRateCombo.setValue("16000 Hz");

        noiseStrengthSlider.valueProperty().addListener((obs, old, val) ->
            noiseStrengthLabel.setText(String.format("%.0f%%", val.doubleValue()))
        );

        targetDbSlider.valueProperty().addListener((obs, old, val) ->
            targetDbLabel.setText(String.format("%.1f dB", val.doubleValue()))
        );

        drawProfileView();
    }

    @FXML
    private void handleCreateProfile() {
        String name = isEditMode ? editingProfileName : profileName.getText();

        ProcessingPipeline pipeline = new ProcessingPipeline();

        if(noiseReductionCheck.isSelected()) {
            pipeline.addProcessor(new NoiseReducer(noiseStrengthSlider.getValue() / 100.0, 0.001));
        }

        if(silenceTrimCheck.isSelected()) {
            pipeline.addProcessor(new SilenceTrimmer(-40,100));
        }

        if(normalizationCheck.isSelected()) {
            pipeline.addProcessor(new Normalizer(targetDbSlider.getValue(), NormalizationType.RMS));
        }

        if(resampleCheck.isSelected()) {
            String rateText = sampleRateCombo.getValue();
            int sampleRate = Integer.parseInt(rateText.split(" ")[0]);
            pipeline.addProcessor(new Resampler(sampleRate));
        }

        try{
            profileManager.setProfile(name, pipeline, isEditMode);
            drawProfileView();
            switchToCreateMode();
        }
        catch( Exception e) {
            System.err.println(String.format("Error while creating profile: %s", e));
        }
    }

    public void loadProfileForEdit(String name, ProcessingPipeline pipeline) {
        this.profileName.setText(name);

        List<AudioProcessor> processors = pipeline.getProcessors();

        noiseReductionCheck.setSelected(false);
        normalizationCheck.setSelected(false);
        silenceTrimCheck.setSelected(false);
        resampleCheck.setSelected(false);

        for (AudioProcessor processor : processors) {
            if (processor instanceof NoiseReducer) {
                noiseReductionCheck.setSelected(true);
            } else if (processor instanceof Normalizer) {
                normalizationCheck.setSelected(true);
            } else if (processor instanceof SilenceTrimmer) {
                silenceTrimCheck.setSelected(true);
            } else if (processor instanceof Resampler) {
                resampleCheck.setSelected(true);
                String rateName = processor.getName();
                String rate = rateName.substring(rateName.indexOf("(") + 1, rateName.indexOf(" Hz"));
                sampleRateCombo.setValue(rate + " Hz");
            }
        }

        switchToEditMode(name);
    }

    private void switchToEditMode(String name) {
        isEditMode = true;
        editingProfileName = name;
        createButton.setText("Update Profile");
        cancelButton.setVisible(true);
        cancelButton.setManaged(true);
    }

    private void switchToCreateMode() {
        isEditMode = false;
        editingProfileName = null;
        createButton.setText("Create Profile");
        cancelButton.setVisible(false);
        cancelButton.setManaged(false);
        clearForm();
    }

    @FXML
    private void handleCancelEdit() {
        switchToCreateMode();
    }

    private void clearForm() {
        profileName.clear();
        noiseReductionCheck.setSelected(false);
        normalizationCheck.setSelected(false);
        silenceTrimCheck.setSelected(false);
        resampleCheck.setSelected(false);
        noiseStrengthSlider.setValue(50);
        targetDbSlider.setValue(-20);
        sampleRateCombo.setValue("16000 Hz");
    }

    public void deleteProfile(String profileName) {
        profileManager.deleteProfile(profileName);
        drawProfileView();
    } 

    private void drawProfileView() {
        vBox.getChildren().clear();
        vBox.setSpacing(15);

        Map<String, ProcessingPipeline> profiles = profileManager.getAllProfiles();

        for (Map.Entry<String, ProcessingPipeline> entry : profiles.entrySet()) {
            ProfileRow row = new ProfileRow(entry.getKey(), entry.getValue(), this);
            vBox.getChildren().add(row);
        }
    }
}
