package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * DECODE Teleop OpMode
 * 
 * Main teleoperated control for the DECODE robot
 */
@TeleOp(name="DECODE Teleop", group="DECODE")
public class DecodeTeleop extends DecodeTeleopBase {
    
    @Override
    public void runOpMode() {
        // Initialize subsystems
        initializeSubsystems();
        
        // Wait for start
        telemetry.addData("Status", "Initialized");
        telemetry.addData("Instructions", "Press START to begin teleop");
        telemetry.update();
        
        waitForStart();
        
        // Reset IMU heading
        driveSubsystem.resetHeading();
        
        // Main loop
        while (opModeIsActive()) {
            // Drive control
            driveControl();
            
            // Artifact manipulation
            artifactManipulation();
            
            // Elevator control
            elevatorControl();
            
            // Shooter control
            shooterControl();
            
            // Advanced controls (Gamepad 2)
            advancedControls();
            
            // Telemetry
            updateTelemetry();
            
            // Update gamepad states
            updateGamepadStates();
        }
    }
}
