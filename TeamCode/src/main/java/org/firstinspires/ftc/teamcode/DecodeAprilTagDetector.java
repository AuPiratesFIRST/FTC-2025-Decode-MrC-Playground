package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AxesOrder;
import org.firstinspires.ftc.robotcore.external.navigation.AxesReference;
import org.firstinspires.ftc.robotcore.external.navigation.Orientation;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

/**
 * DECODE AprilTag Detector
 * 
 * This class handles AprilTag detection and MOTIF pattern recognition
 * for the DECODE game. It identifies the scoring pattern that must be
 * followed to score artifacts in the correct order.
 */
public class DecodeAprilTagDetector {
    
    // AprilTag Processor
    private AprilTagProcessor aprilTag;
    
    // Vision Portal
    private VisionPortal visionPortal;
    
    // MOTIF Pattern (2 purple + 1 green in specific order)
    private int[] motifPattern = new int[3]; // 1 = purple, 2 = green
    private boolean motifDetected = false;
    
    // AprilTag IDs for DECODE game (these would need to be updated based on actual game manual)
    private static final int MOTIF_TAG_1 = 1; // First position in pattern
    private static final int MOTIF_TAG_2 = 2; // Second position in pattern  
    private static final int MOTIF_TAG_3 = 3; // Third position in pattern
    
    // Color constants
    private static final int PURPLE = 1;
    private static final int GREEN = 2;
    
    /**
     * Initialize AprilTag detection
     */
    public void init(WebcamName webcamName) {
        // Create AprilTag processor
        aprilTag = AprilTagProcessor.easyCreateWithDefaults();
        
        // Create vision portal
        visionPortal = VisionPortal.easyCreateWithDefaults(webcamName, aprilTag);
    }
    
    /**
     * Get current AprilTag detections
     */
    public List<AprilTagDetection> getDetections() {
        return aprilTag.getDetections();
    }
    
    /**
     * Detect MOTIF pattern from AprilTags
     */
    public boolean detectMotifPattern() {
        List<AprilTagDetection> detections = getDetections();
        
        if (detections.size() >= 3) {
            // Look for the three MOTIF tags
            for (AprilTagDetection detection : detections) {
                switch (detection.id) {
                    case MOTIF_TAG_1:
                        motifPattern[0] = getColorFromTag(detection);
                        break;
                    case MOTIF_TAG_2:
                        motifPattern[1] = getColorFromTag(detection);
                        break;
                    case MOTIF_TAG_3:
                        motifPattern[2] = getColorFromTag(detection);
                        break;
                }
            }
            
            // Check if we have a complete pattern
            if (motifPattern[0] != 0 && motifPattern[1] != 0 && motifPattern[2] != 0) {
                motifDetected = true;
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Get color from AprilTag (this would need to be implemented based on actual game rules)
     */
    private int getColorFromTag(AprilTagDetection detection) {
        // This is a placeholder - the actual implementation would depend on
        // how the game indicates colors on the AprilTags
        // For now, we'll use a simple mapping based on tag ID
        switch (detection.id) {
            case 1:
            case 4:
            case 7:
                return PURPLE;
            case 2:
            case 5:
            case 8:
                return GREEN;
            default:
                return 0; // Unknown
        }
    }
    
    /**
     * Get the MOTIF pattern
     */
    public int[] getMotifPattern() {
        return motifPattern.clone();
    }
    
    /**
     * Check if MOTIF pattern has been detected
     */
    public boolean isMotifDetected() {
        return motifDetected;
    }
    
    /**
     * Get the next color that should be scored
     */
    public int getNextScoringColor(int currentPosition) {
        if (currentPosition < motifPattern.length) {
            return motifPattern[currentPosition];
        }
        return 0; // Pattern complete
    }
    
    /**
     * Check if a color matches the expected pattern at a given position
     */
    public boolean isCorrectColor(int color, int position) {
        if (position < motifPattern.length) {
            return motifPattern[position] == color;
        }
        return false;
    }
    
    /**
     * Get the complete MOTIF pattern as a string
     */
    public String getMotifPatternString() {
        StringBuilder pattern = new StringBuilder();
        for (int color : motifPattern) {
            switch (color) {
                case PURPLE:
                    pattern.append("P");
                    break;
                case GREEN:
                    pattern.append("G");
                    break;
                default:
                    pattern.append("?");
                    break;
            }
        }
        return pattern.toString();
    }
    
    /**
     * Get AprilTag detection information
     */
    public String getDetectionInfo() {
        List<AprilTagDetection> detections = getDetections();
        StringBuilder info = new StringBuilder();
        
        info.append("Detections: ").append(detections.size()).append("\n");
        
        for (AprilTagDetection detection : detections) {
            info.append("Tag ").append(detection.id)
                .append(": Range=").append(String.format("%.1f", detection.ftcPose.range))
                .append("ft, Bearing=").append(String.format("%.1f", detection.ftcPose.bearing))
                .append("°, Elevation=").append(String.format("%.1f", detection.ftcPose.elevation))
                .append("°\n");
        }
        
        return info.toString();
    }
    
    /**
     * Get the closest AprilTag detection
     */
    public AprilTagDetection getClosestDetection() {
        List<AprilTagDetection> detections = getDetections();
        AprilTagDetection closest = null;
        double minDistance = Double.MAX_VALUE;
        
        for (AprilTagDetection detection : detections) {
            if (detection.ftcPose.range < minDistance) {
                minDistance = detection.ftcPose.range;
                closest = detection;
            }
        }
        
        return closest;
    }
    
    /**
     * Get AprilTag detection by ID
     */
    public AprilTagDetection getDetectionById(int id) {
        List<AprilTagDetection> detections = getDetections();
        
        for (AprilTagDetection detection : detections) {
            if (detection.id == id) {
                return detection;
            }
        }
        
        return null;
    }
    
    /**
     * Check if a specific AprilTag is detected
     */
    public boolean isTagDetected(int id) {
        return getDetectionById(id) != null;
    }
    
    /**
     * Get robot position relative to AprilTag
     */
    public double[] getRobotPosition(AprilTagDetection detection) {
        if (detection != null) {
            return new double[]{
                detection.ftcPose.x,
                detection.ftcPose.y,
                detection.ftcPose.z
            };
        }
        return new double[]{0, 0, 0};
    }
    
    /**
     * Get robot orientation relative to AprilTag
     */
    public double getRobotOrientation(AprilTagDetection detection) {
        if (detection != null) {
            return detection.ftcPose.bearing;
        }
        return 0;
    }
    
    /**
     * Close the vision portal
     */
    public void close() {
        if (visionPortal != null) {
            visionPortal.close();
        }
    }
    
    /**
     * Reset MOTIF pattern detection
     */
    public void resetMotifDetection() {
        motifPattern = new int[3];
        motifDetected = false;
    }
    
    /**
     * Get the number of artifacts that have been scored correctly
     */
    public int getCorrectlyScoredCount(int[] scoredArtifacts) {
        int count = 0;
        for (int i = 0; i < Math.min(scoredArtifacts.length, motifPattern.length); i++) {
            if (scoredArtifacts[i] == motifPattern[i]) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Check if the scoring pattern is complete
     */
    public boolean isPatternComplete(int[] scoredArtifacts) {
        return getCorrectlyScoredCount(scoredArtifacts) == motifPattern.length;
    }
}
