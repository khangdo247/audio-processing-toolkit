package com.audioprocessing.model;

public interface AudioProcessor {
    AudioData process(AudioData input);
    String getName();
}
