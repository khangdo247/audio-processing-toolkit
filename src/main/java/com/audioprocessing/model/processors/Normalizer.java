package com.audioprocessing.model.processors;

import com.audioprocessing.model.AudioData;
import com.audioprocessing.model.AudioProcessor;

public class Normalizer implements AudioProcessor {
    private final double targetDB;
    private final NormalizationType type;

    public enum NormalizationType {
        PEAK,
        RMS
    }

    public Normalizer(double targetDB, NormalizationType type) {
        this.targetDB = targetDB;
        this.type = type;
    }

    @Override
    public AudioData process(AudioData input) {
        float[] samples = input.getSamples();
        float[] normalized = new float[samples.length];

        double currentLevel = (type == NormalizationType.PEAK)
            ? calculatePeakLevel(samples)
            : calculateRMSLevel(samples);

        if (currentLevel == 0) {
            return input;
        }

        double targetAmplitude = Math.pow(10, targetDB / 20.0);
        double scaleFactor = targetAmplitude / currentLevel;

        for (int i = 0; i < samples.length; i++) {
            normalized[i] = (float) (samples[i] * scaleFactor);
            normalized[i] = Math.max(-1.0f, Math.min(1.0f, normalized[i]));
        }

        AudioData result = input.clone();
        result.setSamples(normalized);
        return result;
    }

    private double calculatePeakLevel(float[] samples) {
        float peak = 0;
        for (float sample : samples) {
            peak = Math.max(peak, Math.abs(sample));
        }
        return peak;
    }

    private double calculateRMSLevel(float[] samples) {
        double sum = 0;
        for (float sample : samples) {
            sum += sample * sample;
        }
        return Math.sqrt(sum / samples.length);
    }

    @Override
    public String getName() {
        return "Normalization (" + type + ")";
    }
}
