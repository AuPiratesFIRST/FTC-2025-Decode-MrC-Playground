package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * DECODE Sensor Subsystem
 * 
 * Handles all sensor functionality including:
 * - Color detection
 * - Distance sensing
 * - Sensor data processing
 * - Artifact classification
 */
public class DecodeSensorSubsystem {
    
    // Sensors
    private ColorSensor artifactColorSensor;
    private DistanceSensor frontDistanceSensor;
    private DistanceSensor backDistanceSensor;
    private DistanceSensor leftDistanceSensor;
    private DistanceSensor rightDistanceSensor;
    
    // Color detection thresholds
    private static final int PURPLE_RED_THRESHOLD = 100;
    private static final int PURPLE_BLUE_THRESHOLD = 150;
    private static final int PURPLE_GREEN_THRESHOLD = 50;
    private static final int GREEN_RED_THRESHOLD = 50;
    private static final int GREEN_BLUE_THRESHOLD = 100;
    private static final int GREEN_GREEN_THRESHOLD = 150;
    
    // Color constants
    private static final int PURPLE = 1;
    private static final int GREEN = 2;
    private static final int UNKNOWN = 0;
    
    /**
     * Initialize the sensor subsystem
     */
    public void init(HardwareMap hardwareMap) {
        // Initialize sensors
        artifactColorSensor = hardwareMap.get(ColorSensor.class, "artifact_color_sensor");
        frontDistanceSensor = hardwareMap.get(DistanceSensor.class, "front_distance_sensor");
        backDistanceSensor = hardwareMap.get(DistanceSensor.class, "back_distance_sensor");
        leftDistanceSensor = hardwareMap.get(DistanceSensor.class, "left_distance_sensor");
        rightDistanceSensor = hardwareMap.get(DistanceSensor.class, "right_distance_sensor");
    }
    
    /**
     * Detect artifact color
     * @return 1 for purple, 2 for green, 0 for unknown
     */
    public int detectArtifactColor() {
        int red = artifactColorSensor.red();
        int green = artifactColorSensor.green();
        int blue = artifactColorSensor.blue();
        
        // Purple detection: high red and blue, low green
        if (red > PURPLE_RED_THRESHOLD && blue > PURPLE_BLUE_THRESHOLD && green < red && green < blue) {
            return PURPLE;
        }
        // Green detection: high green, low red and blue
        else if (green > red && green > blue && red < GREEN_RED_THRESHOLD && blue < GREEN_BLUE_THRESHOLD) {
            return GREEN;
        }
        
        return UNKNOWN;
    }
    
    /**
     * Get raw color sensor values
     */
    public ColorValues getColorValues() {
        return new ColorValues(
            artifactColorSensor.red(),
            artifactColorSensor.green(),
            artifactColorSensor.blue()
        );
    }
    
    /**
     * Get distance from front sensor
     */
    public double getFrontDistance() {
        return frontDistanceSensor.getDistance(com.qualcomm.robotcore.hardware.DistanceUnit.INCH);
    }
    
    /**
     * Get distance from back sensor
     */
    public double getBackDistance() {
        return backDistanceSensor.getDistance(com.qualcomm.robotcore.hardware.DistanceUnit.INCH);
    }
    
    /**
     * Get distance from left sensor
     */
    public double getLeftDistance() {
        return leftDistanceSensor.getDistance(com.qualcomm.robotcore.hardware.DistanceUnit.INCH);
    }
    
    /**
     * Get distance from right sensor
     */
    public double getRightDistance() {
        return rightDistanceSensor.getDistance(com.qualcomm.robotcore.hardware.DistanceUnit.INCH);
    }
    
    /**
     * Get all distance readings
     */
    public DistanceReadings getAllDistances() {
        return new DistanceReadings(
            getFrontDistance(),
            getBackDistance(),
            getLeftDistance(),
            getRightDistance()
        );
    }
    
    /**
     * Get distance to nearest obstacle
     */
    public double getNearestObstacleDistance() {
        DistanceReadings distances = getAllDistances();
        return Math.min(Math.min(distances.front, distances.back), 
                       Math.min(distances.left, distances.right));
    }
    
    /**
     * Get direction of nearest obstacle
     */
    public ObstacleDirection getNearestObstacleDirection() {
        DistanceReadings distances = getAllDistances();
        double minDistance = getNearestObstacleDistance();
        
        if (minDistance == distances.front) return ObstacleDirection.FRONT;
        if (minDistance == distances.back) return ObstacleDirection.BACK;
        if (minDistance == distances.left) return ObstacleDirection.LEFT;
        if (minDistance == distances.right) return ObstacleDirection.RIGHT;
        
        return ObstacleDirection.NONE;
    }
    
    /**
     * Check if obstacle is detected within threshold
     */
    public boolean isObstacleDetected(double threshold) {
        return getNearestObstacleDistance() < threshold;
    }
    
    /**
     * Get obstacle avoidance recommendation
     */
    public ObstacleAvoidance getObstacleAvoidance() {
        ObstacleDirection direction = getNearestObstacleDirection();
        double distance = getNearestObstacleDistance();
        
        if (distance < 6.0) { // Very close
            switch (direction) {
                case FRONT: return ObstacleAvoidance.BACK_UP;
                case BACK: return ObstacleAvoidance.MOVE_FORWARD;
                case LEFT: return ObstacleAvoidance.TURN_RIGHT;
                case RIGHT: return ObstacleAvoidance.TURN_LEFT;
                default: return ObstacleAvoidance.NONE;
            }
        } else if (distance < 12.0) { // Close
            switch (direction) {
                case FRONT: return ObstacleAvoidance.SLOW_DOWN;
                case BACK: return ObstacleAvoidance.SLOW_DOWN;
                case LEFT: return ObstacleAvoidance.STRAFE_RIGHT;
                case RIGHT: return ObstacleAvoidance.STRAFE_LEFT;
                default: return ObstacleAvoidance.NONE;
            }
        }
        
        return ObstacleAvoidance.NONE;
    }
    
    /**
     * Get sensor status summary
     */
    public String getSensorStatus() {
        ColorValues color = getColorValues();
        DistanceReadings distances = getAllDistances();
        int artifactColor = detectArtifactColor();
        
        StringBuilder status = new StringBuilder();
        status.append("Color: ").append(artifactColor == PURPLE ? "Purple" : 
                                       artifactColor == GREEN ? "Green" : "Unknown");
        status.append(" (R:").append(color.red).append(" G:").append(color.green).append(" B:").append(color.blue).append(")");
        status.append("\nDistances: F:").append(String.format("%.1f", distances.front))
              .append(" B:").append(String.format("%.1f", distances.back))
              .append(" L:").append(String.format("%.1f", distances.left))
              .append(" R:").append(String.format("%.1f", distances.right));
        
        return status.toString();
    }
    
    /**
     * Color values class
     */
    public static class ColorValues {
        public final int red;
        public final int green;
        public final int blue;
        
        public ColorValues(int red, int green, int blue) {
            this.red = red;
            this.green = green;
            this.blue = blue;
        }
    }
    
    /**
     * Distance readings class
     */
    public static class DistanceReadings {
        public final double front;
        public final double back;
        public final double left;
        public final double right;
        
        public DistanceReadings(double front, double back, double left, double right) {
            this.front = front;
            this.back = back;
            this.left = left;
            this.right = right;
        }
    }
    
    /**
     * Obstacle direction enum
     */
    public enum ObstacleDirection {
        FRONT, BACK, LEFT, RIGHT, NONE
    }
    
    /**
     * Obstacle avoidance enum
     */
    public enum ObstacleAvoidance {
        NONE, SLOW_DOWN, BACK_UP, MOVE_FORWARD, TURN_LEFT, TURN_RIGHT, STRAFE_LEFT, STRAFE_RIGHT
    }
}
