package com.audioprocessing.view;

import com.audioprocessing.model.AudioData;
import javax.sound.sampled.*;

public class AudioPlayer {
    private SourceDataLine audioLine;
    private volatile boolean playing = false;
    private Thread playbackThread;

    public void play(AudioData audioData) {
        stop();

        playbackThread = new Thread(() -> {
            try {
                AudioFormat format = new AudioFormat(
                    audioData.getSampleRate(),
                    16,
                    audioData.getChannels(),
                    true,
                    false
                );

                DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
                audioLine = (SourceDataLine) AudioSystem.getLine(info);
                audioLine.open(format);
                audioLine.start();

                playing = true;
                float[] samples = audioData.getSamples();
                byte[] buffer = new byte[4096];
                int bufferIndex = 0;

                for (int i = 0; i < samples.length && playing; i++) {
                    int sample = (int) (samples[i] * 32767);
                    sample = Math.max(-32768, Math.min(32767, sample));

                    buffer[bufferIndex++] = (byte) (sample & 0xff);
                    buffer[bufferIndex++] = (byte) ((sample >> 8) & 0xff);

                    if (bufferIndex >= buffer.length) {
                        audioLine.write(buffer, 0, bufferIndex);
                        bufferIndex = 0;
                    }
                }

                if (bufferIndex > 0) {
                    audioLine.write(buffer, 0, bufferIndex);
                }

                audioLine.drain();
                audioLine.stop();
                audioLine.close();

            } catch (LineUnavailableException e) {
                e.printStackTrace();
            } finally {
                playing = false;
            }
        });

        playbackThread.start();
    }

    public void stop() {
        playing = false;
        if (audioLine != null && audioLine.isOpen()) {
            audioLine.stop();
            audioLine.close();
        }
        if (playbackThread != null && playbackThread.isAlive()) {
            try {
                playbackThread.join(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public boolean isPlaying() {
        return playing;
    }
}
