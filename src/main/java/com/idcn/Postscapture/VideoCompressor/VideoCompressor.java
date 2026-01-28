package com.idcn.Postscapture.VideoCompressor;

import java.nio.file.Path;

public class VideoCompressor {
    private String resolution;    // e.g., "1920x1080"
    private int frameRate;       // e.g., 30
    private String codec;        // e.g., "libx264"
    private String complexity;   // e.g., "medium", "ultrafast"

    public VideoCompressor(String resolution, int frameRate, String codec, String complexity) {
        this.resolution = resolution;
        this.frameRate = frameRate;
        this.codec = codec;
        this.complexity = complexity;
    }

    // Logic to perform the actual compression
    public void compress(Path source, Path target) {
        // In a real scenario, you would call an external process like FFmpeg here:
        // ffmpeg -i source -vcodec codec -s resolution -r frameRate target
        System.out.println("Compressing " + source + " to " + target +
                " using " + codec + " at " + resolution);
    }

    // Getters and Setters...


    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public int getFrameRate() {
        return frameRate;
    }

    public void setFrameRate(int frameRate) {
        this.frameRate = frameRate;
    }

    public String getCodec() {
        return codec;
    }

    public void setCodec(String codec) {
        this.codec = codec;
    }

    public String getComplexity() {
        return complexity;
    }

    public void setComplexity(String complexity) {
        this.complexity = complexity;
    }




}
