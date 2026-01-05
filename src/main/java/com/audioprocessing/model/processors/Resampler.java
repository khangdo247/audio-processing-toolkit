package com.audioprocessing.model.processors;

import com.audioprocessing.model.AudioData;
import com.audioprocessing.model.AudioProcessor;

public class Resampler implements AudioProcessor {
    
    private final int targetSampleRate;
    private static final int FILTER_LENGTH = 65;
    private static final double TRANSITION_BAND = 0.9;

    public Resampler(int targetSampleRate) {
        this.targetSampleRate = targetSampleRate;
    }

    @Override
    public AudioData process(AudioData input) {
        if (input.getSampleRate() == targetSampleRate) {
            return input;
        }

        float[] samples = input.getSamples();
        double ratio = (double) targetSampleRate / input.getSampleRate();
        
        if (ratio < 1.0) {
            double cutoffFreq = (targetSampleRate / 2.0) * TRANSITION_BAND;
            samples = applyLowPassFilter(samples, cutoffFreq, input.getSampleRate());
        }

        int newLength = (int) Math.ceil(samples.length * ratio);
        float[] resampled = new float[newLength];

        for (int i = 0; i < newLength; i++) {
            double srcIndex = i / ratio;
            resampled[i] = cubicInterpolate(samples, srcIndex);
        }

        return new AudioData(resampled, targetSampleRate, input.getChannels());
    }

    private float cubicInterpolate(float[] samples, double index) {
        int i = (int) Math.floor(index);
        double fraction = index - i;
        
        float p0 = getSample(samples, i - 1);
        float p1 = getSample(samples, i);
        float p2 = getSample(samples, i + 1);
        float p3 = getSample(samples, i + 2);
        
        double t = fraction;
        double t2 = t * t;
        double t3 = t2 * t;
        
        double result = 0.5 * (
            (2.0 * p1) +
            (-p0 + p2) * t +
            (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * t2 +
            (-p0 + 3.0 * p1 - 3.0 * p2 + p3) * t3
        );
        
        return (float) result;
    }

    private float getSample(float[] samples, int index) {
        if (index < 0) {
            return samples[0];
        } else if (index >= samples.length) {
            return samples[samples.length - 1];
        } else {
            return samples[index];
        }
    }

    private float[] applyLowPassFilter(float[] samples, double cutoffFreq, int sampleRate) {
        int halfLength = FILTER_LENGTH / 2;
        double[] filter = new double[FILTER_LENGTH];
        double sum = 0;
        
        for (int i = 0; i < FILTER_LENGTH; i++) {
            int n = i - halfLength;
            
            if (n == 0) {
                filter[i] = 2.0 * cutoffFreq / sampleRate;
            } else {
                double x = 2.0 * Math.PI * cutoffFreq * n / sampleRate;
                filter[i] = Math.sin(x) / x;
            }
            
            double window = 0.54 - 0.46 * Math.cos(2.0 * Math.PI * i / (FILTER_LENGTH - 1));
            filter[i] *= window;
            sum += filter[i];
        }
        
        for (int i = 0; i < FILTER_LENGTH; i++) {
            filter[i] /= sum;
        }
        
        return convolve(samples, filter);
    }

    private float[] convolve(float[] samples, double[] filter) {
        int halfLength = filter.length / 2;
        float[] filtered = new float[samples.length];
        
        for (int i = 0; i < samples.length; i++) {
            double output = 0;
            
            for (int j = 0; j < filter.length; j++) {
                int sampleIndex = i - halfLength + j;
                
                if (sampleIndex < 0) {
                    sampleIndex = 0;
                } else if (sampleIndex >= samples.length) {
                    sampleIndex = samples.length - 1;
                }
                
                output += samples[sampleIndex] * filter[j];
            }
            
            filtered[i] = (float) output;
        }
        
        return filtered;
    }

    @Override
    public String getName() {
        return "Resampler (" + targetSampleRate + " Hz)";
    }
}