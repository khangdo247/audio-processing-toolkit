package com.audioprocessing.model;

public class AudioSegment {
    private Double startTime;
    private Double endTime;
    private ProcessingPipeline pipeline;


    public AudioSegment(Double startTime, Double endTime, ProcessingPipeline pipeline) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.pipeline = pipeline;
    }

    public Double getStart() {
        return startTime;
    }

    public void setStart(Double time) {
        startTime = time;
    }

    public Double getEnd() {
        return endTime;
    }

    public void setEnd(Double time) {
        endTime = time;
    }

    public ProcessingPipeline getPipeline() {
        return pipeline;
    }

    public void setpipeline(ProcessingPipeline pipeline) {
        this.pipeline = pipeline;
    }
}
