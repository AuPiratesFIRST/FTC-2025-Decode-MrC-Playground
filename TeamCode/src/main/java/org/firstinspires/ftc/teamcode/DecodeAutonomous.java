package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * DECODE Autonomous OpMode
 * 
 * This OpMode provides autonomous functionality for the DECODE robot.
 * 
 * Autonomous Strategy:
 * 1. Move to artifact collection area
 * 2. Collect and classify artifacts
 * 3. Score artifacts in appropriate locations
 * 4. Navigate to scoring positions
 * 5. Execute scoring maneuvers
 * 
 * Features:
 * - Encoder-based movement
 * - Artifact detection and classification
 * - Automated scoring sequences
 * - Field navigation using IMU
 * - Multiple starting positions
 */
@Autonomous(name="DECODE Autonomous", group="DECODE")
public class DecodeAutonomous extends LinearOpMode {
    
    // Hardware
    private DecodeRobotHardware robot = new DecodeRobotHardware();
    
    // Movement constants
    private static final double DRIVE_SPEED = 0.6;
    private static final double TURN_SPEED = 0.5;
    private static final double STRAFE_SPEED = 0.4;
    
    // Timing constants
    private static final double INTAKE_TIME = 2.0; // seconds
    private static final double ELEVATOR_TIME = 1.5; // seconds
    private static final double LAUNCH_TIME = 1.0; // seconds
    
    // Distance constants (in inches)
    private static final double TILE_SIZE = 24.0;
    private static final double ROBOT_LENGTH = 18.0;
    private static final double ROBOT_WIDTH = 18.0;
    
    // Timer
    private ElapsedTime runtime = new ElapsedTime();
    
    // Starting position (set via driver station)
    private StartingPosition startingPosition = StartingPosition.BLUE_LEFT;
    
    public enum StartingPosition {
        BLUE_LEFT,
        BLUE_RIGHT,
        RED_LEFT,
        RED_RIGHT
    }
    
    @Override
    public void runOpMode() {
        // Initialize hardware
        robot.init(hardwareMap);
        
        // Wait for start
        telemetry.addData("Status", "Initialized");
        telemetry.addData("Starting Position", startingPosition);
        telemetry.addData("Instructions", "Press START to begin autonomous");
        telemetry.update();
        
        waitForStart();
        
        // Reset IMU heading
        robot.resetHeading();
        
        // Execute autonomous routine based on starting position
        switch (startingPosition) {
            case BLUE_LEFT:
                executeBlueLeftAutonomous();
                break;
            case BLUE_RIGHT:
                executeBlueRightAutonomous();
                break;
            case RED_LEFT:
                executeRedLeftAutonomous();
                break;
            case RED_RIGHT:
                executeRedRightAutonomous();
                break;
        }
        
        // Stop all motors
        robot.stopDriveMotors();
        robot.setIntakePower(0);
        robot.setElevatorPower(0);
        robot.setLauncherPower(0);
        
        telemetry.addData("Status", "Autonomous Complete");
        telemetry.update();
    }
    
    /**
     * Execute autonomous routine for blue left starting position
     */
    private void executeBlueLeftAutonomous() {
        telemetry.addData("Status", "Executing Blue Left Autonomous");
        telemetry.update();
        
        // 1. Move forward to artifact collection area
        moveForward(18.0); // Move to loading zone
        
        // 2. Collect first artifact
        collectArtifact();
        
        // 3. Move to classifier
        strafeRight(12.0);
        moveForward(6.0);
        
        // 4. Classify and score artifact (first position in MOTIF)
        classifyAndScoreArtifact(1); // Assuming first position is purple
        
        // 5. Return to collection area
        moveBackward(6.0);
        strafeLeft(12.0);
        
        // 6. Collect second artifact
        collectArtifact();
        
        // 7. Move to different scoring position
        strafeRight(24.0);
        moveForward(12.0);
        
        // 8. Classify and score second artifact (second position in MOTIF)
        classifyAndScoreArtifact(2); // Assuming second position is green
        
        // 9. Move to launch zone
        moveBackward(12.0);
        strafeLeft(12.0);
        moveForward(18.0);
        
        // 10. Execute leave maneuver
        executeLeaveManeuver();
    }
    
    /**
     * Execute autonomous routine for blue right starting position
     */
    private void executeBlueRightAutonomous() {
        telemetry.addData("Status", "Executing Blue Right Autonomous");
        telemetry.update();
        
        // Similar to blue left but mirrored
        moveForward(18.0);
        collectArtifact();
        strafeLeft(12.0);
        moveForward(6.0);
        classifyAndScoreArtifact();
        moveBackward(6.0);
        strafeRight(12.0);
        collectArtifact();
        strafeLeft(24.0);
        moveForward(12.0);
        classifyAndScoreArtifact();
        moveBackward(12.0);
        strafeRight(12.0);
        moveForward(18.0);
        executeLeaveManeuver();
    }
    
    /**
     * Execute autonomous routine for red left starting position
     */
    private void executeRedLeftAutonomous() {
        telemetry.addData("Status", "Executing Red Left Autonomous");
        telemetry.update();
        
        // Similar to blue left but for red alliance
        moveForward(18.0);
        collectArtifact();
        strafeRight(12.0);
        moveForward(6.0);
        classifyAndScoreArtifact();
        moveBackward(6.0);
        strafeLeft(12.0);
        collectArtifact();
        strafeRight(24.0);
        moveForward(12.0);
        classifyAndScoreArtifact();
        moveBackward(12.0);
        strafeLeft(12.0);
        moveForward(18.0);
        executeLeaveManeuver();
    }
    
    /**
     * Execute autonomous routine for red right starting position
     */
    private void executeRedRightAutonomous() {
        telemetry.addData("Status", "Executing Red Right Autonomous");
        telemetry.update();
        
        // Similar to blue right but for red alliance
        moveForward(18.0);
        collectArtifact();
        strafeLeft(12.0);
        moveForward(6.0);
        classifyAndScoreArtifact();
        moveBackward(6.0);
        strafeRight(12.0);
        collectArtifact();
        strafeLeft(24.0);
        moveForward(12.0);
        classifyAndScoreArtifact();
        moveBackward(12.0);
        strafeRight(12.0);
        moveForward(18.0);
        executeLeaveManeuver();
    }
    
    /**
     * Move robot forward by specified distance
     */
    private void moveForward(double distance) {
        int targetPosition = (int) (distance * DecodeRobotHardware.COUNTS_PER_INCH);
        
        robot.setDriveMotorModes(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        robot.setDriveMotorModes(DcMotor.RunMode.RUN_TO_POSITION);
        
        robot.leftFrontDrive.setTargetPosition(targetPosition);
        robot.leftBackDrive.setTargetPosition(targetPosition);
        robot.rightFrontDrive.setTargetPosition(targetPosition);
        robot.rightBackDrive.setTargetPosition(targetPosition);
        
        robot.setDriveMotorPowers(DRIVE_SPEED, DRIVE_SPEED, DRIVE_SPEED, DRIVE_SPEED);
        
        while (opModeIsActive() && robot.leftFrontDrive.isBusy()) {
            telemetry.addData("Moving Forward", "%.1f in", distance);
            telemetry.update();
        }
        
        robot.stopDriveMotors();
        robot.setDriveMotorModes(DcMotor.RunMode.RUN_USING_ENCODER);
    }
    
    /**
     * Move robot backward by specified distance
     */
    private void moveBackward(double distance) {
        moveForward(-distance);
    }
    
    /**
     * Strafe robot left by specified distance
     */
    private void strafeLeft(double distance) {
        int targetPosition = (int) (distance * DecodeRobotHardware.COUNTS_PER_INCH);
        
        robot.setDriveMotorModes(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        robot.setDriveMotorModes(DcMotor.RunMode.RUN_TO_POSITION);
        
        robot.leftFrontDrive.setTargetPosition(-targetPosition);
        robot.leftBackDrive.setTargetPosition(targetPosition);
        robot.rightFrontDrive.setTargetPosition(targetPosition);
        robot.rightBackDrive.setTargetPosition(-targetPosition);
        
        robot.setDriveMotorPowers(STRAFE_SPEED, STRAFE_SPEED, STRAFE_SPEED, STRAFE_SPEED);
        
        while (opModeIsActive() && robot.leftFrontDrive.isBusy()) {
            telemetry.addData("Strafing Left", "%.1f in", distance);
            telemetry.update();
        }
        
        robot.stopDriveMotors();
        robot.setDriveMotorModes(DcMotor.RunMode.RUN_USING_ENCODER);
    }
    
    /**
     * Strafe robot right by specified distance
     */
    private void strafeRight(double distance) {
        strafeLeft(-distance);
    }
    
    /**
     * Turn robot by specified angle
     */
    private void turn(double angle) {
        double targetHeading = robot.getHeading() + angle;
        
        if (angle > 0) {
            // Turn right
            robot.setDriveMotorPowers(TURN_SPEED, TURN_SPEED, -TURN_SPEED, -TURN_SPEED);
        } else {
            // Turn left
            robot.setDriveMotorPowers(-TURN_SPEED, -TURN_SPEED, TURN_SPEED, TURN_SPEED);
        }
        
        while (opModeIsActive() && Math.abs(robot.getHeading() - targetHeading) > 5.0) {
            telemetry.addData("Turning", "%.1f°", angle);
            telemetry.addData("Current Heading", "%.1f°", robot.getHeading());
            telemetry.addData("Target Heading", "%.1f°", targetHeading);
            telemetry.update();
        }
        
        robot.stopDriveMotors();
    }
    
    /**
     * Collect an artifact using intake system
     */
    private void collectArtifact() {
        telemetry.addData("Status", "Collecting Artifact");
        telemetry.update();
        
        // Open gripper
        robot.openGripper();
        sleep(500);
        
        // Start intake
        robot.setIntakePower(DecodeRobotHardware.INTAKE_POWER);
        
        // Wait for artifact collection
        runtime.reset();
        while (opModeIsActive() && runtime.seconds() < INTAKE_TIME) {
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
    }
    
    /**
     * Classify and score an artifact by shooting into goal
     */
    private void classifyAndScoreArtifact(int expectedColor) {
        telemetry.addData("Status", "Classifying and Scoring Artifact");
        telemetry.update();
        
        // Detect artifact color
        int artifactColor = robot.detectArtifactColor();
        
        // Check if this is the correct color for the current position
        if (artifactColor == expectedColor) {
            telemetry.addData("Artifact", "Correct Color - Scoring");
            
            // Position robot for shooting
            positionForShooting();
            
            // Shoot artifact into goal
            robot.shootArtifact(DecodeRobotHardware.SHOOTER_POWER);
            
            telemetry.addData("Status", "Artifact Scored Successfully");
        } else {
            telemetry.addData("Artifact", "Wrong Color - Storing for Later");
            
            // Store artifact for later use
            storeArtifact(artifactColor);
        }
        
        telemetry.update();
        sleep(1000);
    }
    
    /**
     * Position robot for shooting into goal
     */
    private void positionForShooting() {
        // Move to shooting position
        // This would need to be calibrated based on field layout
        moveForward(12.0); // Move closer to goal
        
        // Set shooter angle based on distance to goal
        robot.setShooterMedium(); // Adjust angle as needed
        
        // Fine-tune position for accurate shooting
        // Could use AprilTag detection for precise positioning
    }
    
    /**
     * Store artifact for later use
     */
    private void storeArtifact(int color) {
        // Move artifact to storage position
        robot.setElevatorPower(DecodeRobotHardware.ELEVATOR_POWER);
        sleep(1000);
        robot.setElevatorPower(0);
        
        // Store in appropriate location based on color
        if (color == 1) { // Purple
            robot.setClassifierPurple();
        } else if (color == 2) { // Green
            robot.setClassifierGreen();
        }
        
        // Move to storage area
        strafeRight(6.0);
        
        // Release artifact
        robot.openGate();
        sleep(500);
        robot.closeGate();
        
        // Return to neutral position
        robot.resetClassifier();
        robot.setElevatorPower(-DecodeRobotHardware.ELEVATOR_POWER);
        sleep(1000);
        robot.setElevatorPower(0);
    }
    
    /**
     * Execute leave maneuver to exit launch zone
     */
    private void executeLeaveManeuver() {
        telemetry.addData("Status", "Executing Leave Maneuver");
        telemetry.update();
        
        // Move backward to exit launch zone
        moveBackward(12.0);
        
        // Turn to face away from launch zone
        turn(180.0);
        
        // Move forward to ensure we're completely out of launch zone
        moveForward(6.0);
    }
    
    /**
     * Launch artifact using launcher system
     */
    private void launchArtifact() {
        telemetry.addData("Status", "Launching Artifact");
        telemetry.update();
        
        // Start launcher
        robot.setLauncherPower(DecodeRobotHardware.LAUNCHER_POWER);
        
        // Wait for launcher to reach speed
        sleep(1000);
        
        // Open gate to release artifact
        robot.openGate();
        
        // Wait for launch
        sleep((long) (LAUNCH_TIME * 1000));
        
        // Close gate and stop launcher
        robot.closeGate();
        robot.setLauncherPower(0);
    }
}
