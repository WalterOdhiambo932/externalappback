//package com.idcn.Postscapture.VideoCompressor;
//
//import java.nio.file.Path;
//
//public class VideoCompressor {
//    private String resolution;    // e.g., "1920x1080"
//    private int frameRate;       // e.g., 30
//    private String codec;        // e.g., "libx264"
//    private String complexity;   // e.g., "medium", "ultrafast"
//
//    public VideoCompressor(String resolution, int frameRate, String codec, String complexity) {
//        this.resolution = resolution;
//        this.frameRate = frameRate;
//        this.codec = codec;
//        this.complexity = complexity;
//    }
//
//    // Logic to perform the actual compression
//    public void compress(Path source, Path target) {
//        // In a real scenario, you would call an external process like FFmpeg here:
//        // ffmpeg -i source -vcodec codec -s resolution -r frameRate target
//        System.out.println("Compressing " + source + " to " + target +
//                " using " + codec + " at " + resolution);
//    }
//
//    // Getters and Setters...
//
//
//    public String getResolution() {
//        return resolution;
//    }
//
//    public void setResolution(String resolution) {
//        this.resolution = resolution;
//    }
//
//    public int getFrameRate() {
//        return frameRate;
//    }
//
//    public void setFrameRate(int frameRate) {
//        this.frameRate = frameRate;
//    }
//
//    public String getCodec() {
//        return codec;
//    }
//
//    public void setCodec(String codec) {
//        this.codec = codec;
//    }
//
//    public String getComplexity() {
//        return complexity;
//    }
//
//    public void setComplexity(String complexity) {
//        this.complexity = complexity;
//    }
//
//
//
//    public void compressSocialReady(Path input, Path output) {
//        // Basic FFmpeg command for social media optimization:
//        // -vf scale=-2:720 -> Scales to 720p height, maintains aspect ratio (must be divisible by 2)
//        // -vcodec libx264 -> Standard for mobile
//        // -crf 23 -> High quality, low size (Social Media standard)
//        // -preset fast -> Balance of speed/compression
//        // -pix_fmt yuv420p -> Required for compatibility with older iPhones/Androids
//
//        String command = String.format(
//                "ffmpeg -i %s -vcodec libx264 -crf 23 -preset fast -vf scale='lowres=0,scale=-2:720' -pix_fmt yuv420p -acodec aac -b:a 128k %s",
//                input.toString(), output.toString()
//        );
//
//        try {
//            Process process = Runtime.getRuntime().exec(new String[]{"bash", "-c", command});
//            int exitCode = process.waitFor();
//            if (exitCode != 0) {
//                throw new RuntimeException("FFmpeg failed with exit code " + exitCode);
//            }
//        } catch (Exception e) {
//            throw new RuntimeException("Video compression error", e);
//        }
//    }
//}


package com.idcn.Postscapture.VideoCompressor;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.file.Path;

/**
 * Utility class to handle video compression using FFmpeg.
 * Optimized for Social Media (TikTok/Instagram/Facebook) standards.
 */
public class VideoCompressor {
    private String resolution;    // e.g., "-2:720" (maintains aspect ratio, height 720)
    private int frameRate;       // e.g., 30
    private String codec;        // e.g., "libx264"
    private String complexity;   // e.g., "fast", "medium"

    // Default Constructor: Pre-configured for Social Media (720p, 30fps)
    public VideoCompressor() {
        this.resolution = "-2:720";
        this.frameRate = 30;
        this.codec = "libx264";
        this.complexity = "fast";
    }

    // Custom Constructor: Allows full control over compression parameters
    public VideoCompressor(String resolution, int frameRate, String codec, String complexity) {
        this.resolution = resolution;
        this.frameRate = frameRate;
        this.codec = codec;
        this.complexity = complexity;
    }

    /**
     * Executes FFmpeg compression.
     * Use CRF 23 for the best balance of quality and file size.
     */
    public void compressSocialReady(Path input, Path output) {
        // -y: Overwrite output file if it exists
        // -crf 23: Constant Rate Factor (standard for high quality mobile video)
        // -pix_fmt yuv420p: Ensures compatibility with most mobile video players
        // -acodec aac -b:a 128k: Compresses audio to a high-quality standard

//        String command = String.format(
//                "ffmpeg -y -i \"%s\" -vcodec %s -crf 23 -preset %s -vf \"scale=%s\" -pix_fmt yuv420p -r %d -acodec aac -b:a 128k \"%s\"",
//                input.toAbsolutePath(),
//                this.codec,
//                this.complexity,
//                this.resolution,
//                this.frameRate,
//                output.toAbsolutePath()
//        );


        String command = String.format(
                "/opt/homebrew/bin/ffmpeg -y -i \"%s\" -vcodec %s -crf 23 -preset %s -vf \"scale=%s\" -pix_fmt yuv420p -r %d -acodec aac -b:a 128k \"%s\"",
                input.toAbsolutePath(),
                this.codec,
                this.complexity,
                this.resolution,
                this.frameRate,
                output.toAbsolutePath()
        );

        runCommand(command);
    }

    private void runCommand(String command) {
        try {
            // ProcessBuilder handles the environment and command execution
            ProcessBuilder pb = new ProcessBuilder("bash", "-c", command);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            // Capturing FFmpeg output helps in debugging if the process hangs or fails
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    // Logging the output line-by-line (useful for progress tracking)
                    System.out.println("[FFmpeg Log]: " + line);
                }
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new RuntimeException("FFmpeg failed to compress video. Exit code: " + exitCode);
            }
        } catch (Exception e) {
            throw new RuntimeException("Video compression execution error: " + e.getMessage(), e);
        }
    }

    // --- Getters and Setters ---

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