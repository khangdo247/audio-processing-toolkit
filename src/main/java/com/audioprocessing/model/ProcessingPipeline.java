package com.audioprocessing.model;

import java.util.ArrayList;
import java.util.List;

public class ProcessingPipeline {
    private final List<AudioProcessor> processors;

    public ProcessingPipeline() {
        this.processors = new ArrayList<>();
    }

    public void addProcessor(AudioProcessor processor) {
        processors.add(processor);
    }

    public void removeProcessor(AudioProcessor processor) {
        processors.remove(processor);
    }

    public void clearProcessors() {
        processors.clear();
    }

    public AudioData execute(AudioData input) {
        AudioData result = input;
        for (AudioProcessor processor : processors) {
            result = processor.process(result);
        }
        return result;
    }

    public List<AudioProcessor> getProcessors() {
        return new ArrayList<>(processors);
    }

    public int getProcessorCount() {
        return processors.size();
    }

    public boolean isEmpty() {
        return processors.isEmpty();
    }
}
