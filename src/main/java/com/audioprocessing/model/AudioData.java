package com.audioprocessing.model;

public class AudioData {
    private float[] samples;
    private final int sampleRate;
    private final int channels;
    private final double durationSeconds;

    public AudioData(float[] samples, int sampleRate, int channels) {
        this.samples = samples.clone();
        this.sampleRate = sampleRate;
        this.channels = channels;
        this.durationSeconds = (double) samples.length / sampleRate;
    }

    public float[] getSamples() {
        return samples.clone();
    }

    public void setSamples(float[] samples) {
        this.samples = samples.clone();
    }

    public int getSampleRate() {
        return sampleRate;
    }

    public int getChannels() {
        return channels;
    }

    public double getDurationSeconds() {
        return durationSeconds;
    }

    public int getTotalSamples() {
        return samples.length;
    }

    public AudioData extractSegment(double startSeconds, double endSeconds) {
        int startSample = (int) (startSeconds * sampleRate);
        int endSample = (int) (endSeconds * sampleRate);

        startSample = Math.max(0, startSample);
        endSample = Math.min(samples.length, endSample);

        int segmentLength = endSample - startSample;
        float[] segmentSamples = new float[segmentLength];
        System.arraycopy(samples, startSample, segmentSamples, 0, segmentLength);

        return new AudioData(segmentSamples, sampleRate, channels);
    }

    public AudioData clone() {
        return new AudioData(this.samples, this.sampleRate, this.channels);
    }
}
