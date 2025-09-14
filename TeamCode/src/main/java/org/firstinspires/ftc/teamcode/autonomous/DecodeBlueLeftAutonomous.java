package org.firstinspires.ftc.teamcode.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

/**
 * DECODE Blue Left Autonomous
 * 
 * Autonomous routine for blue alliance left starting position
 */
@Autonomous(name="DECODE Blue Left", group="DECODE")
public class DecodeBlueLeftAutonomous extends DecodeAutonomousBase {
    
    @Override
    public void runOpMode() {
        // Initialize subsystems
        initializeSubsystems();
        
        // Set starting position
        startingPosition = StartingPosition.BLUE_LEFT;
        
        // Wait for start
        telemetry.addData("Status", "Initialized");
        telemetry.addData("Starting Position", startingPosition);
        telemetry.addData("Instructions", "Press START to begin autonomous");
        telemetry.update();
        
        waitForStart();
        
        // Reset IMU heading
        driveSubsystem.resetHeading();
        
        // Execute autonomous routine
        executeAutonomous();
        
        // Stop all motors
        driveSubsystem.stopDriveMotors();
        manipulatorSubsystem.stopIntake();
        manipulatorSubsystem.stopElevator();
        shooterSubsystem.stopShooter();
        
        telemetry.addData("Status", "Autonomous Complete");
        telemetry.update();
    }
    
    @Override
    protected void executeAutonomous() {
        telemetry.addData("Status", "Executing Blue Left Autonomous");
        telemetry.update();
        
        // 1. Move forward to artifact collection area
        driveSubsystem.moveForward(18.0); // Move to loading zone
        
        // 2. Collect first artifact
        collectArtifact();
        
        // 3. Move to classifier
        driveSubsystem.strafeRight(12.0);
        driveSubsystem.moveForward(6.0);
        
        // 4. Classify and score artifact (first position in MOTIF)
        scoreArtifact(1); // Assuming first position is purple
        
        // 5. Return to collection area
        driveSubsystem.moveForward(-6.0);
        driveSubsystem.strafeLeft(12.0);
        
        // 6. Collect second artifact
        collectArtifact();
        
        // 7. Move to different scoring position
        driveSubsystem.strafeRight(24.0);
        driveSubsystem.moveForward(12.0);
        
        // 8. Classify and score second artifact (second position in MOTIF)
        scoreArtifact(2); // Assuming second position is green
        
        // 9. Move to launch zone
        driveSubsystem.moveForward(-12.0);
        driveSubsystem.strafeLeft(12.0);
        driveSubsystem.moveForward(18.0);
        
        // 10. Execute leave maneuver
        executeLeaveManeuver();
    }
}
