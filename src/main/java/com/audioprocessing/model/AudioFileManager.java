package com.audioprocessing.model;

import javax.sound.sampled.*;
import java.io.*;

public class AudioFileManager {

    public AudioData loadAudioFile(File file) throws IOException, UnsupportedAudioFileException {
        String fileName = file.getName().toLowerCase();

        if (fileName.endsWith(".wav")) {
            return loadWAV(file);
        } else {
            throw new UnsupportedAudioFileException("Only WAV files are supported");
        }
    }

    private AudioData loadWAV(File file) throws IOException, UnsupportedAudioFileException {
        try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(file)) {
            AudioFormat format = audioStream.getFormat();

            AudioFormat decodedFormat = new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                format.getSampleRate(),
                16,
                format.getChannels(),
                format.getChannels() * 2,
                format.getSampleRate(),
                false
            );

            try (AudioInputStream decodedStream = AudioSystem.getAudioInputStream(decodedFormat, audioStream)) {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                byte[] data = new byte[4096];
                int bytesRead;

                while ((bytesRead = decodedStream.read(data)) != -1) {
                    buffer.write(data, 0, bytesRead);
                }

                byte[] audioBytes = buffer.toByteArray();
                float[] samples = bytesToFloatArray(audioBytes, decodedFormat);

                return new AudioData(samples, (int) decodedFormat.getSampleRate(), decodedFormat.getChannels());
            }
        }
    }

    public void saveAudioFile(AudioData audioData, File file) throws IOException {
        AudioFormat format = new AudioFormat(
            audioData.getSampleRate(),
            16,
            audioData.getChannels(),
            true,
            false
        );

        byte[] audioBytes = floatArrayToBytes(audioData.getSamples(), format);

        try (ByteArrayInputStream bais = new ByteArrayInputStream(audioBytes);
             AudioInputStream audioStream = new AudioInputStream(bais, format, audioBytes.length / format.getFrameSize())) {

            AudioSystem.write(audioStream, AudioFileFormat.Type.WAVE, file);
        }
    }

    private float[] bytesToFloatArray(byte[] audioBytes, AudioFormat format) {
        int bytesPerSample = format.getSampleSizeInBits() / 8;
        int numSamples = audioBytes.length / bytesPerSample;
        float[] samples = new float[numSamples];

        for (int i = 0; i < numSamples; i++) {
            int sample = 0;
            sample = (audioBytes[i * 2] & 0xff) | (audioBytes[i * 2 + 1] << 8);
            samples[i] = sample / 32768.0f;
        }

        return samples;
    }

    private byte[] floatArrayToBytes(float[] samples, AudioFormat format) {
        int bytesPerSample = format.getSampleSizeInBits() / 8;
        byte[] audioBytes = new byte[samples.length * bytesPerSample];

        for (int i = 0; i < samples.length; i++) {
            int sample = (int) (samples[i] * 32767);
            sample = Math.max(-32768, Math.min(32767, sample));

            audioBytes[i * 2] = (byte) (sample & 0xff);
            audioBytes[i * 2 + 1] = (byte) ((sample >> 8) & 0xff);
        }

        return audioBytes;
    }
}
