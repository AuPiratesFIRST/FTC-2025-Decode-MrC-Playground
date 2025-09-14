package org.firstinspires.ftc.teamcode;

/**
 * DECODE Robot Configuration
 * 
 * This class contains all the configuration constants and settings
 * for the DECODE robot. Update these values to match your hardware setup.
 */
public class DecodeConfig {
    
    // ============================================================================
    // HARDWARE MAPPING NAMES
    // ============================================================================
    // Update these names to match your robot's hardware configuration
    
    // Drive Motors
    public static final String LEFT_FRONT_DRIVE = "left_front_drive";
    public static final String LEFT_BACK_DRIVE = "left_back_drive";
    public static final String RIGHT_FRONT_DRIVE = "right_front_drive";
    public static final String RIGHT_BACK_DRIVE = "right_back_drive";
    
    // Manipulator Motors
    public static final String ARTIFACT_INTAKE = "artifact_intake";
    public static final String ARTIFACT_ELEVATOR = "artifact_elevator";
    public static final String ARTIFACT_SHOOTER = "artifact_shooter";
    
    // Servos
    public static final String ARTIFACT_GRIPPER = "artifact_gripper";
    public static final String ARTIFACT_GATE = "artifact_gate";
    public static final String ARTIFACT_CLASSIFIER = "artifact_classifier";
    public static final String SHOOTER_ANGLE = "shooter_angle";
    public static final String SHOOTER_HEIGHT = "shooter_height";
    
    // Endgame Servos
    public static final String SHOOTER_RETRACT = "shooter_retract";
    public static final String MANIPULATOR_RETRACT = "manipulator_retract";
    public static final String INTAKE_RETRACT = "intake_retract";
    public static final String ELEVATOR_RETRACT = "elevator_retract";
    
    // Sensors
    public static final String ARTIFACT_COLOR_SENSOR = "artifact_color_sensor";
    public static final String FRONT_DISTANCE_SENSOR = "front_distance_sensor";
    public static final String BACK_DISTANCE_SENSOR = "back_distance_sensor";
    public static final String LEFT_DISTANCE_SENSOR = "left_distance_sensor";
    public static final String RIGHT_DISTANCE_SENSOR = "right_distance_sensor";
    
    // IMU
    public static final String IMU = "imu";
    
    // ============================================================================
    // DRIVE SYSTEM CONSTANTS
    // ============================================================================
    
    // Wheel specifications
    public static final double WHEEL_DIAMETER_INCHES = 4.0;
    public static final double WHEEL_CIRCUMFERENCE_INCHES = WHEEL_DIAMETER_INCHES * Math.PI;
    
    // Motor specifications (GoBILDA 5202 motor)
    public static final double COUNTS_PER_MOTOR_REV = 28.0;
    public static final double DRIVE_GEAR_REDUCTION = 20.0; // 20:1 gear ratio
    public static final double COUNTS_PER_INCH = (COUNTS_PER_MOTOR_REV * DRIVE_GEAR_REDUCTION) / WHEEL_CIRCUMFERENCE_INCHES;
    
    // Robot dimensions
    public static final double ROBOT_LENGTH_INCHES = 18.0;
    public static final double ROBOT_WIDTH_INCHES = 18.0;
    public static final double ROBOT_HEIGHT_INCHES = 12.0;
    
    // Endgame dimensions
    public static final double ENDGAME_SQUARE_SIZE = 18.0; // inches
    public static final double ROBOT_COMPACT_LENGTH = 16.0; // inches (with retracted mechanisms)
    public static final double ROBOT_COMPACT_WIDTH = 16.0;  // inches (with retracted mechanisms)
    public static final double ROBOT_COMPACT_HEIGHT = 8.0;  // inches (with retracted mechanisms)
    
    // ============================================================================
    // SERVO POSITIONS
    // ============================================================================
    
    // Gripper positions
    public static final double GRIPPER_OPEN = 0.0;
    public static final double GRIPPER_CLOSED = 1.0;
    
    // Gate positions
    public static final double GATE_OPEN = 0.0;
    public static final double GATE_CLOSED = 1.0;
    
    // Classifier positions
    public static final double CLASSIFIER_NEUTRAL = 0.5;
    public static final double CLASSIFIER_PURPLE = 0.0;
    public static final double CLASSIFIER_GREEN = 1.0;
    
    // Shooter positions
    public static final double SHOOTER_ANGLE_LOW = 0.2;
    public static final double SHOOTER_ANGLE_MEDIUM = 0.5;
    public static final double SHOOTER_ANGLE_HIGH = 0.8;
    
    // ============================================================================
    // MOTOR POWERS
    // ============================================================================
    
    // Drive powers
    public static final double DRIVE_SPEED = 0.7;
    public static final double TURN_SPEED = 0.5;
    public static final double STRAFE_SPEED = 0.6;
    public static final double PRECISION_SPEED = 0.3;
    
    // Manipulator powers
    public static final double INTAKE_POWER = 0.8;
    public static final double OUTTAKE_POWER = -0.6;
    public static final double ELEVATOR_POWER = 0.5;
    public static final double SHOOTER_POWER = 0.8;
    
    // ============================================================================
    // COLOR DETECTION THRESHOLDS
    // ============================================================================
    
    // Purple detection thresholds
    public static final int PURPLE_RED_THRESHOLD = 100;
    public static final int PURPLE_BLUE_THRESHOLD = 150;
    public static final int PURPLE_GREEN_THRESHOLD = 50;
    
    // Green detection thresholds
    public static final int GREEN_RED_THRESHOLD = 50;
    public static final int GREEN_BLUE_THRESHOLD = 100;
    public static final int GREEN_GREEN_THRESHOLD = 150;
    
    // ============================================================================
    // TIMING CONSTANTS
    // ============================================================================
    
    // Movement timeouts
    public static final double MOVEMENT_TIMEOUT = 5.0; // seconds
    public static final double TURN_TIMEOUT = 3.0; // seconds
    
    // Operation timings
    public static final double INTAKE_TIME = 2.0; // seconds
    public static final double ELEVATOR_TIME = 1.5; // seconds
    public static final double LAUNCH_TIME = 1.0; // seconds
    public static final double GRIPPER_TIME = 0.5; // seconds
    
    // ============================================================================
    // FIELD DIMENSIONS
    // ============================================================================
    
    // Field layout
    public static final double TILE_SIZE_INCHES = 24.0;
    public static final double FIELD_LENGTH_INCHES = 144.0; // 6 tiles
    public static final double FIELD_WIDTH_INCHES = 144.0; // 6 tiles
    
    // Key field positions
    public static final double LAUNCH_ZONE_LENGTH = 24.0;
    public static final double LOADING_ZONE_SIZE = 23.0;
    public static final double SECRET_TUNNEL_WIDTH = 6.125;
    
    // ============================================================================
    // TOLERANCE VALUES
    // ============================================================================
    
    // Position tolerances
    public static final double POSITION_TOLERANCE_COUNTS = 50;
    public static final double POSITION_TOLERANCE_INCHES = 1.0;
    
    // Heading tolerances
    public static final double HEADING_TOLERANCE_DEGREES = 5.0;
    
    // Distance tolerances
    public static final double DISTANCE_TOLERANCE_INCHES = 2.0;
    
    // ============================================================================
    // AUTONOMOUS CONFIGURATION
    // ============================================================================
    
    // Starting positions
    public enum StartingPosition {
        BLUE_LEFT,
        BLUE_RIGHT,
        RED_LEFT,
        RED_RIGHT
    }
    
    // Autonomous strategies
    public enum AutonomousStrategy {
        CONSERVATIVE,    // Focus on reliable scoring
        AGGRESSIVE,      // Attempt maximum scoring
        DEFENSIVE,       // Focus on blocking opponents
        CUSTOM          // Custom strategy
    }
    
    // ============================================================================
    // DEBUGGING AND TESTING
    // ============================================================================
    
    // Debug flags
    public static final boolean DEBUG_MODE = true;
    public static final boolean VERBOSE_TELEMETRY = true;
    public static final boolean ENABLE_LOGGING = true;
    
    // Test modes
    public static final boolean TEST_MODE = false;
    public static final boolean CALIBRATION_MODE = false;
    
    // ============================================================================
    // UTILITY METHODS
    // ============================================================================
    
    /**
     * Convert inches to encoder counts
     */
    public static int inchesToCounts(double inches) {
        return (int) (inches * COUNTS_PER_INCH);
    }
    
    /**
     * Convert encoder counts to inches
     */
    public static double countsToInches(int counts) {
        return counts / COUNTS_PER_INCH;
    }
    
    /**
     * Normalize angle to -180 to 180 range
     */
    public static double normalizeAngle(double angle) {
        while (angle > 180) angle -= 360;
        while (angle < -180) angle += 360;
        return angle;
    }
    
    /**
     * Calculate distance between two points
     */
    public static double calculateDistance(double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        return Math.sqrt(dx * dx + dy * dy);
    }
    
    /**
     * Calculate angle between two points
     */
    public static double calculateAngle(double x1, double y1, double x2, double y2) {
        return Math.toDegrees(Math.atan2(y2 - y1, x2 - x1));
    }
    
    /**
     * Check if value is within tolerance
     */
    public static boolean isWithinTolerance(double value, double target, double tolerance) {
        return Math.abs(value - target) <= tolerance;
    }
    
    /**
     * Get team number (update this for your team)
     */
    public static int getTeamNumber() {
        return 12345; // Update with your team number
    }
    
    /**
     * Get robot name
     */
    public static String getRobotName() {
        return "DECODE Robot";
    }
    
    /**
     * Get software version
     */
    public static String getSoftwareVersion() {
        return "1.0.0";
    }
}
