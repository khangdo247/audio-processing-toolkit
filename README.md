# Audio Preprocessing Toolkit

JavaFX desktop application for audio preprocessing with flexible processing pipelines.

## Features

- **Profile Management** - Save and reuse processing configurations
- **Batch Processing** - Process multiple files at once
- **Segment Processing** - Apply different profiles to different parts of one file
- **Real-time Visualization** - Waveform display with before/after comparison

## Processors

- Noise Reduction (Spectral Subtraction)
- Normalization (Peak/RMS)
- Silence Trimming
- Resampling (8kHz - 192kHz)

## Tech Stack

- Java 17
- JavaFX 21
- JTransforms 3.1 (FFT)
- Maven

## Build & Run

```bash
mvn clean compile
mvn javafx:run
```

## Architecture

MVC pattern with Strategy and Singleton design patterns for extensibility.
