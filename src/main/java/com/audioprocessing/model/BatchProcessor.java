package com.audioprocessing.model;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class BatchProcessor {
    private final AudioFileManager fileManager;
    private boolean cancelled;

    public BatchProcessor() {
        this.fileManager = new AudioFileManager();
        this.cancelled = false;
    }

    public void processBatch(File inputFolder, File outputFolder, ProcessingPipeline pipeline, ProgressListener listener) throws Exception {
        cancelled = false;

        List<File> audioFiles = findWavFiles(inputFolder);
        int total = audioFiles.size();

        for (int i = 0; i < audioFiles.size(); i++) {
            if (cancelled) {
                break;
            }

            File inputFile = audioFiles.get(i);

            try {
                AudioData audio = fileManager.loadAudioFile(inputFile);
                AudioData processed = pipeline.execute(audio);

                File outputFile = new File(outputFolder, inputFile.getName());
                fileManager.saveAudioFile(processed, outputFile);

                listener.onProgress(i + 1, total, inputFile.getName());

            } catch (Exception e) {
                listener.onError(inputFile.getName(), e.getMessage());
            }
        }

        listener.onComplete();
    }

    public void cancel() {
        this.cancelled = true;
    }

    private List<File> findWavFiles(File folder) {
        List<File> wavFiles = new ArrayList<>();
        File[] files = folder.listFiles();

        if (files != null) {
            for (File file : files) {
                if (file.isFile() && file.getName().toLowerCase().endsWith(".wav")) {
                    wavFiles.add(file);
                }
            }
        }

        return wavFiles;
    }

    public interface ProgressListener {
        void onProgress(int completed, int total, String currentFile);
        void onError(String fileName, String error);
        void onComplete();
    }
}
