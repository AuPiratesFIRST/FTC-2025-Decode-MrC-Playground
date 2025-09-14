package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * DECODE Robot Utilities
 * 
 * This class provides utility methods for common robot operations
 * including movement, artifact handling, and sensor readings.
 */
public class DecodeRobotUtils {
    
    private DecodeRobotHardware robot;
    private ElapsedTime runtime;
    
    // Movement constants
    private static final double DRIVE_SPEED = 0.6;
    private static final double TURN_SPEED = 0.5;
    private static final double STRAFE_SPEED = 0.4;
    private static final double PRECISION_SPEED = 0.3;
    
    // Timing constants
    private static final double MOVEMENT_TIMEOUT = 5.0; // seconds
    private static final double TURN_TIMEOUT = 3.0; // seconds
    
    // Tolerance constants
    private static final double POSITION_TOLERANCE = 50; // encoder counts
    private static final double HEADING_TOLERANCE = 5.0; // degrees
    
    public DecodeRobotUtils(DecodeRobotHardware robot) {
        this.robot = robot;
        this.runtime = new ElapsedTime();
    }
    
    /**
     * Move robot forward by specified distance with timeout
     */
    public boolean moveForward(double distance, double timeout) {
        int targetPosition = (int) (distance * DecodeRobotHardware.COUNTS_PER_INCH);
        
        robot.setDriveMotorModes(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        robot.setDriveMotorModes(DcMotor.RunMode.RUN_TO_POSITION);
        
        robot.leftFrontDrive.setTargetPosition(targetPosition);
        robot.leftBackDrive.setTargetPosition(targetPosition);
        robot.rightFrontDrive.setTargetPosition(targetPosition);
        robot.rightBackDrive.setTargetPosition(targetPosition);
        
        robot.setDriveMotorPowers(DRIVE_SPEED, DRIVE_SPEED, DRIVE_SPEED, DRIVE_SPEED);
        
        runtime.reset();
        while (robot.leftFrontDrive.isBusy() && runtime.seconds() < timeout) {
            // Check if we're close enough to target
            if (Math.abs(robot.leftFrontDrive.getCurrentPosition() - targetPosition) < POSITION_TOLERANCE) {
                break;
            }
        }
        
        robot.stopDriveMotors();
        robot.setDriveMotorModes(DcMotor.RunMode.RUN_USING_ENCODER);
        
        return runtime.seconds() < timeout;
    }
    
    /**
     * Move robot forward by specified distance with default timeout
     */
    public boolean moveForward(double distance) {
        return moveForward(distance, MOVEMENT_TIMEOUT);
    }
    
    /**
     * Move robot backward by specified distance
     */
    public boolean moveBackward(double distance) {
        return moveForward(-distance);
    }
    
    /**
     * Strafe robot left by specified distance
     */
    public boolean strafeLeft(double distance, double timeout) {
        int targetPosition = (int) (distance * DecodeRobotHardware.COUNTS_PER_INCH);
        
        robot.setDriveMotorModes(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        robot.setDriveMotorModes(DcMotor.RunMode.RUN_TO_POSITION);
        
        robot.leftFrontDrive.setTargetPosition(-targetPosition);
        robot.leftBackDrive.setTargetPosition(targetPosition);
        robot.rightFrontDrive.setTargetPosition(targetPosition);
        robot.rightBackDrive.setTargetPosition(-targetPosition);
        
        robot.setDriveMotorPowers(STRAFE_SPEED, STRAFE_SPEED, STRAFE_SPEED, STRAFE_SPEED);
        
        runtime.reset();
        while (robot.leftFrontDrive.isBusy() && runtime.seconds() < timeout) {
            if (Math.abs(robot.leftFrontDrive.getCurrentPosition() - (-targetPosition)) < POSITION_TOLERANCE) {
                break;
            }
        }
        
        robot.stopDriveMotors();
        robot.setDriveMotorModes(DcMotor.RunMode.RUN_USING_ENCODER);
        
        return runtime.seconds() < timeout;
    }
    
    /**
     * Strafe robot left by specified distance with default timeout
     */
    public boolean strafeLeft(double distance) {
        return strafeLeft(distance, MOVEMENT_TIMEOUT);
    }
    
    /**
     * Strafe robot right by specified distance
     */
    public boolean strafeRight(double distance) {
        return strafeLeft(-distance);
    }
    
    /**
     * Turn robot by specified angle
     */
    public boolean turn(double angle, double timeout) {
        double targetHeading = robot.getHeading() + angle;
        
        // Normalize angle to -180 to 180 range
        while (targetHeading > 180) targetHeading -= 360;
        while (targetHeading < -180) targetHeading += 360;
        
        if (angle > 0) {
            // Turn right
            robot.setDriveMotorPowers(TURN_SPEED, TURN_SPEED, -TURN_SPEED, -TURN_SPEED);
        } else {
            // Turn left
            robot.setDriveMotorPowers(-TURN_SPEED, -TURN_SPEED, TURN_SPEED, TURN_SPEED);
        }
        
        runtime.reset();
        while (runtime.seconds() < timeout) {
            double currentHeading = robot.getHeading();
            double headingDiff = Math.abs(currentHeading - targetHeading);
            
            // Check if we've reached the target heading
            if (headingDiff < HEADING_TOLERANCE || headingDiff > (360 - HEADING_TOLERANCE)) {
                break;
            }
        }
        
        robot.stopDriveMotors();
        return runtime.seconds() < timeout;
    }
    
    /**
     * Turn robot by specified angle with default timeout
     */
    public boolean turn(double angle) {
        return turn(angle, TURN_TIMEOUT);
    }
    
    /**
     * Move to specific field position using coordinates
     */
    public boolean moveToPosition(double x, double y, double heading) {
        // This is a simplified version - in a real implementation,
        // you would use odometry or vision to determine current position
        
        // For now, just move forward to the target
        double distance = Math.sqrt(x * x + y * y);
        boolean success = moveForward(distance);
        
        if (success) {
            success = turn(heading);
        }
        
        return success;
    }
    
    /**
     * Follow a path defined by waypoints
     */
    public boolean followPath(double[][] waypoints) {
        for (double[] waypoint : waypoints) {
            if (waypoint.length >= 2) {
                double x = waypoint[0];
                double y = waypoint[1];
                double heading = waypoint.length > 2 ? waypoint[2] : 0;
                
                if (!moveToPosition(x, y, heading)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    /**
     * Collect artifact with color detection
     */
    public boolean collectArtifact(double timeout) {
        // Open gripper
        robot.openGripper();
        sleep(500);
        
        // Start intake
        robot.setIntakePower(DecodeRobotHardware.INTAKE_POWER);
        
        // Wait for artifact collection
        runtime.reset();
        while (runtime.seconds() < timeout) {
            // Check if artifact is detected
            if (robot.detectArtifactColor() != 0) {
                break;
            }
        }
        
        // Close gripper
        robot.closeGripper();
        sleep(500);
        
        // Stop intake
        robot.setIntakePower(0);
        
        return runtime.seconds() < timeout;
    }
    
    /**
     * Collect artifact with default timeout
     */
    public boolean collectArtifact() {
        return collectArtifact(3.0);
    }
    
    /**
     * Classify artifact based on color and set classifier position
     */
    public int classifyArtifact() {
        int artifactColor = robot.detectArtifactColor();
        
        switch (artifactColor) {
            case 1: // Purple
                robot.setClassifierPurple();
                break;
            case 2: // Green
                robot.setClassifierGreen();
                break;
            default: // Unknown
                robot.resetClassifier();
                break;
        }
        
        return artifactColor;
    }
    
    /**
     * Score artifact by moving it to appropriate location
     */
    public boolean scoreArtifact(int artifactColor) {
        // Move elevator up
        robot.setElevatorPower(DecodeRobotHardware.ELEVATOR_POWER);
        sleep(1500);
        robot.setElevatorPower(0);
        
        // Open gate to release artifact
        robot.openGate();
        sleep(1000);
        
        // Close gate
        robot.closeGate();
        
        // Move elevator down
        robot.setElevatorPower(-DecodeRobotHardware.ELEVATOR_POWER);
        sleep(1500);
        robot.setElevatorPower(0);
        
        // Reset classifier
        robot.resetClassifier();
        
        return true;
    }
    
    /**
     * Launch artifact using launcher system
     */
    public boolean launchArtifact() {
        // Start launcher
        robot.setLauncherPower(DecodeRobotHardware.LAUNCHER_POWER);
        
        // Wait for launcher to reach speed
        sleep(1000);
        
        // Open gate to release artifact
        robot.openGate();
        
        // Wait for launch
        sleep(1000);
        
        // Close gate and stop launcher
        robot.closeGate();
        robot.setLauncherPower(0);
        
        return true;
    }
    
    /**
     * Navigate to launch zone and execute leave maneuver
     */
    public boolean executeLeaveManeuver() {
        // Move to launch zone
        if (!moveForward(18.0)) return false;
        
        // Turn to face away from launch zone
        if (!turn(180.0)) return false;
        
        // Move forward to ensure we're completely out of launch zone
        if (!moveForward(6.0)) return false;
        
        return true;
    }
    
    /**
     * Check if robot is in launch zone
     */
    public boolean isInLaunchZone() {
        // This would need to be implemented based on field layout
        // For now, return false
        return false;
    }
    
    /**
     * Get distance to nearest obstacle
     */
    public double getNearestObstacleDistance() {
        double front = robot.getFrontDistance();
        double back = robot.getBackDistance();
        double left = robot.getLeftDistance();
        double right = robot.getRightDistance();
        
        return Math.min(Math.min(front, back), Math.min(left, right));
    }
    
    /**
     * Avoid obstacles by turning away from nearest obstacle
     */
    public boolean avoidObstacle() {
        double front = robot.getFrontDistance();
        double back = robot.getBackDistance();
        double left = robot.getLeftDistance();
        double right = robot.getRightDistance();
        
        double minDistance = Math.min(Math.min(front, back), Math.min(left, right));
        
        if (minDistance < 12.0) { // 12 inch threshold
            if (minDistance == front) {
                // Obstacle in front, turn left or right
                return turn(90.0);
            } else if (minDistance == back) {
                // Obstacle behind, turn left or right
                return turn(-90.0);
            } else if (minDistance == left) {
                // Obstacle on left, turn right
                return turn(90.0);
            } else if (minDistance == right) {
                // Obstacle on right, turn left
                return turn(-90.0);
            }
        }
        
        return true;
    }
    
    /**
     * Sleep for specified milliseconds
     */
    private void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Get current robot position (simplified)
     */
    public double[] getCurrentPosition() {
        // This is a simplified version - in a real implementation,
        // you would use odometry or vision to determine current position
        return new double[]{0, 0, robot.getHeading()};
    }
    
    /**
     * Calculate distance to target position
     */
    public double getDistanceToTarget(double targetX, double targetY) {
        double[] currentPos = getCurrentPosition();
        double dx = targetX - currentPos[0];
        double dy = targetY - currentPos[1];
        return Math.sqrt(dx * dx + dy * dy);
    }
    
    /**
     * Calculate angle to target position
     */
    public double getAngleToTarget(double targetX, double targetY) {
        double[] currentPos = getCurrentPosition();
        double dx = targetX - currentPos[0];
        double dy = targetY - currentPos[1];
        return Math.toDegrees(Math.atan2(dy, dx));
    }
}
