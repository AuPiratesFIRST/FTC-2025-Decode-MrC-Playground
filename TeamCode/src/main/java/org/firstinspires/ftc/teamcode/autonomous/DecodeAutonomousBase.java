package org.firstinspires.ftc.teamcode.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subsystems.DecodeDriveSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DecodeManipulatorSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DecodeShooterSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DecodeSensorSubsystem;
import org.firstinspires.ftc.teamcode.DecodeAprilTagDetector;
import org.firstinspires.ftc.teamcode.DecodeShootingStrategy;

/**
 * DECODE Autonomous Base Class
 * 
 * Base class for all autonomous OpModes providing common functionality
 */
public abstract class DecodeAutonomousBase extends LinearOpMode {
    
    // Subsystems
    protected DecodeDriveSubsystem driveSubsystem;
    protected DecodeManipulatorSubsystem manipulatorSubsystem;
    protected DecodeShooterSubsystem shooterSubsystem;
    protected DecodeSensorSubsystem sensorSubsystem;
    
    // Vision and Strategy
    protected DecodeAprilTagDetector aprilTagDetector;
    protected DecodeShootingStrategy shootingStrategy;
    
    // Timer
    protected ElapsedTime runtime;
    
    // Starting position
    protected StartingPosition startingPosition;
    
    public enum StartingPosition {
        BLUE_LEFT,
        BLUE_RIGHT,
        RED_LEFT,
        RED_RIGHT
    }
    
    /**
     * Initialize all subsystems
     */
    protected void initializeSubsystems() {
        // Initialize subsystems
        driveSubsystem = new DecodeDriveSubsystem();
        manipulatorSubsystem = new DecodeManipulatorSubsystem();
        shooterSubsystem = new DecodeShooterSubsystem();
        sensorSubsystem = new DecodeSensorSubsystem();
        
        driveSubsystem.init(hardwareMap);
        manipulatorSubsystem.init(hardwareMap);
        shooterSubsystem.init(hardwareMap);
        sensorSubsystem.init(hardwareMap);
        
        // Initialize vision and strategy
        aprilTagDetector = new DecodeAprilTagDetector();
        shootingStrategy = new DecodeShootingStrategy();
        
        // Initialize timer
        runtime = new ElapsedTime();
        
        telemetry.addData("Status", "Subsystems Initialized");
        telemetry.update();
    }
    
    /**
     * Execute the autonomous routine
     */
    protected abstract void executeAutonomous();
    
    /**
     * Collect an artifact
     */
    protected void collectArtifact() {
        telemetry.addData("Status", "Collecting Artifact");
        telemetry.update();
        
        // Open gripper
        manipulatorSubsystem.openGripper();
        sleep(500);
        
        // Start intake
        manipulatorSubsystem.startIntake();
        
        // Wait for artifact collection
        runtime.reset();
        while (opModeIsActive() && runtime.seconds() < 3.0) {
            // Check if artifact is detected
            if (sensorSubsystem.detectArtifactColor() != 0) {
                break;
            }
        }
        
        // Close gripper
        manipulatorSubsystem.closeGripper();
        sleep(500);
        
        // Stop intake
        manipulatorSubsystem.stopIntake();
    }
    
    /**
     * Score an artifact
     */
    protected void scoreArtifact(int expectedColor) {
        telemetry.addData("Status", "Scoring Artifact");
        telemetry.update();
        
        // Detect artifact color
        int artifactColor = sensorSubsystem.detectArtifactColor();
        
        // Check if this is the correct color for the current position
        if (artifactColor == expectedColor) {
            telemetry.addData("Artifact", "Correct Color - Scoring");
            
            // Position robot for shooting
            positionForShooting();
            
            // Shoot artifact
            shootArtifact();
            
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
     * Position robot for shooting
     */
    protected void positionForShooting() {
        // Move to shooting position
        driveSubsystem.moveForward(12.0);
        
        // Set shooter angle based on distance to goal
        shooterSubsystem.setShooterAngleMedium();
    }
    
    /**
     * Shoot artifact
     */
    protected void shootArtifact() {
        // Start shooter
        shooterSubsystem.startShooter();
        sleep(1000);
        
        // Open gate to release artifact
        manipulatorSubsystem.openGate();
        sleep(500);
        
        // Close gate and stop shooter
        manipulatorSubsystem.closeGate();
        shooterSubsystem.stopShooter();
    }
    
    /**
     * Store artifact for later use
     */
    protected void storeArtifact(int color) {
        // Move artifact to storage position
        manipulatorSubsystem.elevatorUp();
        sleep(1000);
        manipulatorSubsystem.stopElevator();
        
        // Store in appropriate location based on color
        if (color == 1) { // Purple
            manipulatorSubsystem.setClassifierPurple();
        } else if (color == 2) { // Green
            manipulatorSubsystem.setClassifierGreen();
        }
        
        // Move to storage area
        driveSubsystem.strafeRight(6.0);
        
        // Release artifact
        manipulatorSubsystem.openGate();
        sleep(500);
        manipulatorSubsystem.closeGate();
        
        // Return to neutral position
        manipulatorSubsystem.resetClassifier();
        manipulatorSubsystem.elevatorDown();
        sleep(1000);
        manipulatorSubsystem.stopElevator();
    }
    
    /**
     * Execute leave maneuver
     */
    protected void executeLeaveManeuver() {
        telemetry.addData("Status", "Executing Leave Maneuver");
        telemetry.update();
        
        // Move backward to exit launch zone
        driveSubsystem.moveForward(-12.0);
        
        // Turn to face away from launch zone
        driveSubsystem.turnToAngle(180.0);
        
        // Move forward to ensure we're completely out of launch zone
        driveSubsystem.moveForward(6.0);
    }
    
    /**
     * Sleep for specified milliseconds
     */
    protected void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
