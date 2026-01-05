package com.audioprocessing.model.processors;

import com.audioprocessing.model.AudioData;
import com.audioprocessing.model.AudioProcessor;
import org.jtransforms.fft.DoubleFFT_1D;

public class NoiseReducer implements AudioProcessor {

    private final double oversubtractionFactor;
    private final double spectralFloor;
    private final int frameSize;
    private final int hopSize;
    private final double smoothingFactor;

    public NoiseReducer(double strength, double noiseFloor) {
        this.oversubtractionFactor = 1.0 + (strength * 3.0);
        this.spectralFloor = Math.max(noiseFloor, 0.01);
        this.frameSize = 512;
        this.hopSize = frameSize / 4;
        this.smoothingFactor = 0.7;
    }

    @Override
    public AudioData process(AudioData input) {
        float[] samples = input.getSamples();
        int sampleRate = input.getSampleRate();

        double[][] frames = extractFrames(samples);
        double[] window = createHannWindow();
        double[] noisePowerSpectrum = estimateNoisePowerSpectrum(frames, window);

        DoubleFFT_1D fft = new DoubleFFT_1D(frameSize);
        double[] previousGain = null;

        for (int i = 0; i < frames.length; i++) {
            applyWindow(frames[i], window);

            double[] spectrum = computeFFT(frames[i], fft);
            double[] magnitude = extractMagnitude(spectrum);
            double[] phase = extractPhase(spectrum);

            double[] gain = computeGain(magnitude, noisePowerSpectrum);

            if (previousGain != null) {
                gain = smoothGain(gain, previousGain);
            }
            previousGain = gain.clone();

            double[] enhancedMagnitude = applyGain(magnitude, gain);

            double[] enhancedSpectrum = combineWithPhase(enhancedMagnitude, phase);
            frames[i] = computeIFFT(enhancedSpectrum, fft);

            applyWindow(frames[i], window);
        }

        float[] output = overlapAdd(frames);

        return new AudioData(output, sampleRate, input.getChannels());
    }

    private double[][] extractFrames(float[] samples) {
        int numFrames = (samples.length - frameSize) / hopSize + 1;
        double[][] frames = new double[numFrames][frameSize];

        for (int i = 0; i < numFrames; i++) {
            int startIndex = i * hopSize;
            for (int j = 0; j < frameSize; j++) {
                if (startIndex + j < samples.length) {
                    frames[i][j] = samples[startIndex + j];
                }
            }
        }

        return frames;
    }

    private double[] createHannWindow() {
        double[] window = new double[frameSize];
        for (int i = 0; i < frameSize; i++) {
            window[i] = 0.5 * (1.0 - Math.cos(2.0 * Math.PI * i / (frameSize - 1)));
        }
        return window;
    }

    private void applyWindow(double[] frame, double[] window) {
        for (int i = 0; i < frame.length; i++) {
            frame[i] *= window[i];
        }
    }

    private double[] estimateNoisePowerSpectrum(double[][] frames, double[] window) {
        int numNoiseFrames = Math.min(20, frames.length / 4);
        double[] noisePower = new double[frameSize / 2 + 1];
        DoubleFFT_1D fft = new DoubleFFT_1D(frameSize);

        for (int i = 0; i < numNoiseFrames; i++) {
            double[] frame = frames[i].clone();
            applyWindow(frame, window);

            double[] spectrum = computeFFT(frame, fft);
            double[] magnitude = extractMagnitude(spectrum);

            for (int k = 0; k < noisePower.length; k++) {
                noisePower[k] += magnitude[k] * magnitude[k];
            }
        }

        for (int k = 0; k < noisePower.length; k++) {
            noisePower[k] /= numNoiseFrames;
        }

        return noisePower;
    }

    private double[] computeFFT(double[] frame, DoubleFFT_1D fft) {
        double[] fftData = new double[frameSize * 2];
        System.arraycopy(frame, 0, fftData, 0, frameSize);
        fft.realForwardFull(fftData);
        return fftData;
    }

    private double[] extractMagnitude(double[] spectrum) {
        int numBins = frameSize / 2 + 1;
        double[] magnitude = new double[numBins];

        for (int k = 0; k < numBins; k++) {
            double real = spectrum[2 * k];
            double imag = spectrum[2 * k + 1];
            magnitude[k] = Math.sqrt(real * real + imag * imag);
        }

        return magnitude;
    }

    private double[] extractPhase(double[] spectrum) {
        int numBins = frameSize / 2 + 1;
        double[] phase = new double[numBins];

        for (int k = 0; k < numBins; k++) {
            double real = spectrum[2 * k];
            double imag = spectrum[2 * k + 1];
            phase[k] = Math.atan2(imag, real);
        }

        return phase;
    }

    private double[] computeGain(double[] magnitude, double[] noisePower) {
        double[] gain = new double[magnitude.length];

        for (int k = 0; k < magnitude.length; k++) {
            double noisyPower = magnitude[k] * magnitude[k];
            double estimatedCleanPower = noisyPower - oversubtractionFactor * noisePower[k];
            double minimumPower = spectralFloor * noisePower[k];

            double cleanPower = Math.max(estimatedCleanPower, minimumPower);
            gain[k] = Math.sqrt(cleanPower) / Math.max(magnitude[k], 1e-10);
        }

        return gain;
    }

    private double[] smoothGain(double[] currentGain, double[] previousGain) {
        double[] smoothed = new double[currentGain.length];

        for (int k = 0; k < currentGain.length; k++) {
            smoothed[k] = smoothingFactor * previousGain[k] + (1.0 - smoothingFactor) * currentGain[k];
        }

        return smoothed;
    }

    private double[] applyGain(double[] magnitude, double[] gain) {
        double[] enhanced = new double[magnitude.length];

        for (int k = 0; k < magnitude.length; k++) {
            enhanced[k] = magnitude[k] * gain[k];
        }

        return enhanced;
    }

    private double[] combineWithPhase(double[] magnitude, double[] phase) {
        double[] spectrum = new double[frameSize * 2];

        for (int k = 0; k < magnitude.length; k++) {
            spectrum[2 * k] = magnitude[k] * Math.cos(phase[k]);
            spectrum[2 * k + 1] = magnitude[k] * Math.sin(phase[k]);
        }

        return spectrum;
    }

    private double[] computeIFFT(double[] spectrum, DoubleFFT_1D fft) {
        double[] fftData = spectrum.clone();
        fft.complexInverse(fftData, true);

        double[] frame = new double[frameSize];
        for (int i = 0; i < frameSize; i++) {
            frame[i] = fftData[2 * i];
        }

        return frame;
    }

    private float[] overlapAdd(double[][] frames) {
        int outputLength = (frames.length - 1) * hopSize + frameSize;
        double[] output = new double[outputLength];

        for (int i = 0; i < frames.length; i++) {
            int startIndex = i * hopSize;
            for (int j = 0; j < frameSize; j++) {
                if (startIndex + j < output.length) {
                    output[startIndex + j] += frames[i][j];
                }
            }
        }

        float[] floatOutput = new float[output.length];
        for (int i = 0; i < output.length; i++) {
            floatOutput[i] = (float) Math.max(-1.0, Math.min(1.0, output[i]));
        }

        return floatOutput;
    }

    @Override
    public String getName() {
        return "Noise Reduction";
    }
}
