package com.audioprocessing.model.processors;

import com.audioprocessing.model.AudioData;
import com.audioprocessing.model.AudioProcessor;

public class SilenceTrimmer implements AudioProcessor {
    private final double thresholdDB;
    private final int minSilenceDurationMs;

    public SilenceTrimmer(double thresholdDB, int minSilenceDurationMs) {
        this.thresholdDB = thresholdDB;
        this.minSilenceDurationMs = minSilenceDurationMs;
    }

    @Override
    public AudioData process(AudioData input) {
        float[] samples = input.getSamples();
        float threshold = (float) Math.pow(10, thresholdDB / 20.0);
        int minSilenceSamples = (input.getSampleRate() * minSilenceDurationMs) / 1000;

        int start = findFirstNonSilent(samples, threshold, minSilenceSamples);
        int end = findLastNonSilent(samples, threshold, minSilenceSamples);

        if (start >= end) {
            return input;
        }

        int trimmedLength = end - start + 1;
        float[] trimmed = new float[trimmedLength];
        System.arraycopy(samples, start, trimmed, 0, trimmedLength);

        AudioData result = input.clone();
        result.setSamples(trimmed);
        return result;
    }

    private int findFirstNonSilent(float[] samples, float threshold, int minSamples) {
        for (int i = 0; i < samples.length; i++) {
            if (Math.abs(samples[i]) > threshold) {
                return Math.max(0, i - minSamples);
            }
        }
        return 0;
    }

    private int findLastNonSilent(float[] samples, float threshold, int minSamples) {
        for (int i = samples.length - 1; i >= 0; i--) {
            if (Math.abs(samples[i]) > threshold) {
                return Math.min(samples.length - 1, i + minSamples);
            }
        }
        return samples.length - 1;
    }

    @Override
    public String getName() {
        return "Silence Trimmer";
    }
}
