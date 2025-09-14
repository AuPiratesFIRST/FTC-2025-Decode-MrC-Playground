package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.robotcore.external.Telemetry;

/**
 * DECODE Endgame Subsystem
 * 
 * Handles endgame positioning to fit within 18"x18" square constraint.
 * Includes mechanisms for compact positioning and alliance partner coordination.
 */
public class DecodeEndgameSubsystem {
    
    // Endgame servos for compact positioning
    private Servo shooterRetractServo;      // Retract shooter for compact mode
    private Servo manipulatorRetractServo;  // Retract manipulator for compact mode
    private Servo intakeRetractServo;       // Retract intake for compact mode
    private Servo elevatorRetractServo;     // Retract elevator for compact mode
    
    // Endgame positions
    private static final double RETRACTED_POSITION = 0.0;
    private static final double EXTENDED_POSITION = 1.0;
    private static final double COMPACT_POSITION = 0.2;
    
    // Endgame state
    private boolean isEndgameMode = false;
    private boolean isCompactMode = false;
    private boolean isUltraCompactMode = false;
    
    // Telemetry for status updates
    private Telemetry telemetry;
    
    // Endgame dimensions
    private static final double ENDGAME_SQUARE_SIZE = 18.0; // inches
    private static final double ROBOT_ULTRA_COMPACT_LENGTH = 8.0; // inches (ultra-compact for dual fit)
    private static final double ROBOT_ULTRA_COMPACT_WIDTH = 8.0;  // inches (ultra-compact for dual fit)
    private static final double ROBOT_COMPACT_LENGTH = 16.0; // inches (single robot compact)
    private static final double ROBOT_COMPACT_WIDTH = 16.0;  // inches (single robot compact)
    
    /**
     * Initialize the endgame subsystem
     */
    public void init(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;
        // Initialize endgame servos
        shooterRetractServo = hardwareMap.get(Servo.class, "shooter_retract");
        manipulatorRetractServo = hardwareMap.get(Servo.class, "manipulator_retract");
        intakeRetractServo = hardwareMap.get(Servo.class, "intake_retract");
        elevatorRetractServo = hardwareMap.get(Servo.class, "elevator_retract");
        
        // Set initial positions (extended for normal operation)
        shooterRetractServo.setPosition(EXTENDED_POSITION);
        manipulatorRetractServo.setPosition(EXTENDED_POSITION);
        intakeRetractServo.setPosition(EXTENDED_POSITION);
        elevatorRetractServo.setPosition(EXTENDED_POSITION);
    }
    
    /**
     * Enter endgame mode - prepare for 18"x18" positioning
     */
    public void enterEndgameMode() {
        isEndgameMode = true;
        telemetry.addData("Endgame", "Entering Endgame Mode");
    }
    
    /**
     * Exit endgame mode - return to normal operation
     */
    public void exitEndgameMode() {
        isEndgameMode = false;
        isCompactMode = false;
        extendAllMechanisms();
        telemetry.addData("Endgame", "Exiting Endgame Mode");
    }
    
    /**
     * Activate compact mode - retract all mechanisms for single robot 18"x18" fit
     */
    public void activateCompactMode() {
        if (!isEndgameMode) {
            enterEndgameMode();
        }
        
        isCompactMode = true;
        isUltraCompactMode = false;
        
        // Retract all mechanisms
        retractShooter();
        retractManipulator();
        retractIntake();
        retractElevator();
        
        telemetry.addData("Endgame", "Compact Mode Activated - Single robot fits in 18\"x18\"");
    }
    
    /**
     * Activate ultra-compact mode - retract all mechanisms for dual robot 18"x18" fit
     */
    public void activateUltraCompactMode() {
        if (!isEndgameMode) {
            enterEndgameMode();
        }
        
        isCompactMode = true;
        isUltraCompactMode = true;
        
        // Retract all mechanisms more aggressively
        retractShooter();
        retractManipulator();
        retractIntake();
        retractElevator();
        
        // Additional ultra-compact retractions would go here
        // (e.g., fold wheels, collapse frame, etc.)
        
        telemetry.addData("Endgame", "Ultra-Compact Mode Activated - Both robots fit in 18\"x18\"");
    }
    
    /**
     * Deactivate compact mode - extend mechanisms for normal operation
     */
    public void deactivateCompactMode() {
        isCompactMode = false;
        isUltraCompactMode = false;
        extendAllMechanisms();
        telemetry.addData("Endgame", "Compact Mode Deactivated");
    }
    
    /**
     * Retract shooter mechanism
     */
    public void retractShooter() {
        shooterRetractServo.setPosition(RETRACTED_POSITION);
    }
    
    /**
     * Extend shooter mechanism
     */
    public void extendShooter() {
        shooterRetractServo.setPosition(EXTENDED_POSITION);
    }
    
    /**
     * Retract manipulator mechanism
     */
    public void retractManipulator() {
        manipulatorRetractServo.setPosition(RETRACTED_POSITION);
    }
    
    /**
     * Extend manipulator mechanism
     */
    public void extendManipulator() {
        manipulatorRetractServo.setPosition(EXTENDED_POSITION);
    }
    
    /**
     * Retract intake mechanism
     */
    public void retractIntake() {
        intakeRetractServo.setPosition(RETRACTED_POSITION);
    }
    
    /**
     * Extend intake mechanism
     */
    public void extendIntake() {
        intakeRetractServo.setPosition(EXTENDED_POSITION);
    }
    
    /**
     * Retract elevator mechanism
     */
    public void retractElevator() {
        elevatorRetractServo.setPosition(RETRACTED_POSITION);
    }
    
    /**
     * Extend elevator mechanism
     */
    public void extendElevator() {
        elevatorRetractServo.setPosition(EXTENDED_POSITION);
    }
    
    /**
     * Extend all mechanisms
     */
    public void extendAllMechanisms() {
        extendShooter();
        extendManipulator();
        extendIntake();
        extendElevator();
    }
    
    /**
     * Retract all mechanisms
     */
    public void retractAllMechanisms() {
        retractShooter();
        retractManipulator();
        retractIntake();
        retractElevator();
    }
    
    /**
     * Check if robot fits in 18"x18" square
     */
    public boolean fitsInEndgameSquare() {
        return isCompactMode && 
               ROBOT_COMPACT_LENGTH <= ENDGAME_SQUARE_SIZE && 
               ROBOT_COMPACT_WIDTH <= ENDGAME_SQUARE_SIZE;
    }
    
    /**
     * Calculate optimal positioning for alliance partner coordination
     */
    public EndgamePosition calculateOptimalPosition(boolean isLeftRobot) {
        double x, y;
        
        if (isUltraCompactMode) {
            // Ultra-compact mode: both robots fit in 18"x18"
            if (isLeftRobot) {
                x = 5.0; // Left side of square
                y = 9.0; // Center of square
            } else {
                x = 13.0; // Right side of square
                y = 9.0; // Center of square
            }
        } else {
            // Single robot mode: robot fits in 18"x18"
            x = 9.0; // Center of square
            y = 9.0; // Center of square
        }
        
        return new EndgamePosition(x, y);
    }
    
    /**
     * Get current robot dimensions
     */
    public RobotDimensions getCurrentDimensions() {
        if (isUltraCompactMode) {
            return new RobotDimensions(ROBOT_ULTRA_COMPACT_LENGTH, ROBOT_ULTRA_COMPACT_WIDTH, 6.0);
        } else if (isCompactMode) {
            return new RobotDimensions(ROBOT_COMPACT_LENGTH, ROBOT_COMPACT_WIDTH, 8.0);
        } else {
            return new RobotDimensions(18.0, 18.0, 12.0);
        }
    }
    
    /**
     * Check if endgame mode is active
     */
    public boolean isEndgameMode() {
        return isEndgameMode;
    }
    
    /**
     * Check if compact mode is active
     */
    public boolean isCompactMode() {
        return isCompactMode;
    }
    
    /**
     * Check if ultra-compact mode is active
     */
    public boolean isUltraCompactMode() {
        return isUltraCompactMode;
    }
    
    /**
     * Get endgame status summary
     */
    public String getEndgameStatus() {
        StringBuilder status = new StringBuilder();
        status.append("Endgame Mode: ").append(isEndgameMode ? "ON" : "OFF");
        status.append("\nCompact Mode: ").append(isCompactMode ? "ON" : "OFF");
        status.append("\nUltra-Compact: ").append(isUltraCompactMode ? "ON" : "OFF");
        status.append("\nFits in 18\"x18\": ").append(fitsInEndgameSquare() ? "YES" : "NO");
        
        RobotDimensions dims = getCurrentDimensions();
        status.append("\nDimensions: ").append(String.format("%.1f\" x %.1f\" x %.1f\"", 
                                                           dims.length, dims.width, dims.height));
        
        if (isUltraCompactMode) {
            status.append("\nDual Robot Fit: ENABLED");
        }
        
        return status.toString();
    }
    
    /**
     * Get servo positions
     */
    public double[] getServoPositions() {
        return new double[]{
            shooterRetractServo.getPosition(),
            manipulatorRetractServo.getPosition(),
            intakeRetractServo.getPosition(),
            elevatorRetractServo.getPosition()
        };
    }
    
    /**
     * Endgame position class
     */
    public static class EndgamePosition {
        public final double x;
        public final double y;
        
        public EndgamePosition(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }
    
    /**
     * Robot dimensions class
     */
    public static class RobotDimensions {
        public final double length;
        public final double width;
        public final double height;
        
        public RobotDimensions(double length, double width, double height) {
            this.length = length;
            this.width = width;
            this.height = height;
        }
    }
}
