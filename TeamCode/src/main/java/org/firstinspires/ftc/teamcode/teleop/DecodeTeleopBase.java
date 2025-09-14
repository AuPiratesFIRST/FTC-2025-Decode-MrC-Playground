package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subsystems.DecodeDriveSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DecodeManipulatorSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DecodeShooterSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DecodeSensorSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DecodeEndgameSubsystem;

/**
 * DECODE Teleop Base Class
 * 
 * Base class for all teleop OpModes providing common functionality
 */
public abstract class DecodeTeleopBase extends LinearOpMode {
    
    // Subsystems
    protected DecodeDriveSubsystem driveSubsystem;
    protected DecodeManipulatorSubsystem manipulatorSubsystem;
    protected DecodeShooterSubsystem shooterSubsystem;
    protected DecodeSensorSubsystem sensorSubsystem;
    protected DecodeEndgameSubsystem endgameSubsystem;
    
    // Timer
    protected ElapsedTime runtime;
    
    // Gamepad state tracking
    protected boolean lastA = false;
    protected boolean lastB = false;
    protected boolean lastX = false;
    protected boolean lastY = false;
    protected boolean lastLeftBumper = false;
    protected boolean lastRightBumper = false;
    
    /**
     * Initialize all subsystems
     */
    protected void initializeSubsystems() {
        // Initialize subsystems
        driveSubsystem = new DecodeDriveSubsystem();
        manipulatorSubsystem = new DecodeManipulatorSubsystem();
        shooterSubsystem = new DecodeShooterSubsystem();
        sensorSubsystem = new DecodeSensorSubsystem();
        endgameSubsystem = new DecodeEndgameSubsystem();
        
        driveSubsystem.init(hardwareMap);
        manipulatorSubsystem.init(hardwareMap);
        shooterSubsystem.init(hardwareMap);
        sensorSubsystem.init(hardwareMap);
        endgameSubsystem.init(hardwareMap, telemetry);
        
        // Initialize timer
        runtime = new ElapsedTime();
        
        telemetry.addData("Status", "Subsystems Initialized");
        telemetry.update();
    }
    
    /**
     * Handle drive control using Gamepad 1
     */
    protected void driveControl() {
        // Get gamepad inputs
        double forward = -gamepad1.left_stick_y;  // Forward/back
        double turn = gamepad1.right_stick_x;     // Turn
        double strafe = gamepad1.left_trigger - gamepad1.right_trigger; // Strafe
        
        // Drive using mecanum
        driveSubsystem.mecanumDrive(forward, strafe, turn);
    }
    
    /**
     * Handle artifact manipulation using Gamepad 1
     */
    protected void artifactManipulation() {
        // Intake control (A button)
        if (gamepad1.a && !lastA) {
            manipulatorSubsystem.startIntake();
        } else if (!gamepad1.a && lastA) {
            manipulatorSubsystem.stopIntake();
        }
        
        // Outtake control (B button)
        if (gamepad1.b && !lastB) {
            manipulatorSubsystem.startOuttake();
        } else if (!gamepad1.b && lastB) {
            manipulatorSubsystem.stopIntake();
        }
        
        // Gripper control
        if (gamepad1.x && !lastX) {
            manipulatorSubsystem.openGripper();
        }
        if (gamepad1.y && !lastY) {
            manipulatorSubsystem.closeGripper();
        }
    }
    
    /**
     * Handle elevator control using Gamepad 1 D-pad
     */
    protected void elevatorControl() {
        if (gamepad1.dpad_up) {
            manipulatorSubsystem.elevatorUp();
        } else if (gamepad1.dpad_down) {
            manipulatorSubsystem.elevatorDown();
        } else {
            manipulatorSubsystem.stopElevator();
        }
    }
    
    /**
     * Handle shooter control using Gamepad 1 bumpers
     */
    protected void shooterControl() {
        if (gamepad1.left_bumper && !lastLeftBumper) {
            shooterSubsystem.startShooter();
        } else if (!gamepad1.left_bumper && lastLeftBumper) {
            shooterSubsystem.stopShooter();
        }
        
        if (gamepad1.right_bumper && !lastRightBumper) {
            shooterSubsystem.reverseShooter();
        } else if (!gamepad1.right_bumper && lastRightBumper) {
            shooterSubsystem.stopShooter();
        }
    }
    
    /**
     * Handle advanced controls using Gamepad 2
     */
    protected void advancedControls() {
        // Classifier control
        if (gamepad2.a) {
            manipulatorSubsystem.setClassifierPurple();
        } else if (gamepad2.b) {
            manipulatorSubsystem.setClassifierGreen();
        } else if (gamepad2.x) {
            manipulatorSubsystem.resetClassifier();
        }
        
        // Gate control
        if (gamepad2.y) {
            manipulatorSubsystem.openGate();
        } else if (gamepad2.left_bumper) {
            manipulatorSubsystem.closeGate();
        }
        
        // Fine elevator control
        if (gamepad2.dpad_up) {
            manipulatorSubsystem.elevatorUp();
        } else if (gamepad2.dpad_down) {
            manipulatorSubsystem.elevatorDown();
        }
        
        // Intake control
        if (gamepad2.right_trigger > 0.1) {
            manipulatorSubsystem.setIntakePower(0.8 * gamepad2.right_trigger);
        } else if (gamepad2.left_trigger > 0.1) {
            manipulatorSubsystem.setIntakePower(-0.6 * gamepad2.left_trigger);
        }
        
        // Shooter angle control
        if (gamepad2.dpad_left) {
            shooterSubsystem.setShooterAngleLow();
        } else if (gamepad2.dpad_right) {
            shooterSubsystem.setShooterAngleHigh();
        }
        
        // Endgame controls
        if (gamepad2.start) {
            endgameSubsystem.activateUltraCompactMode(); // Ultra-compact for dual robot fit
        } else if (gamepad2.back) {
            endgameSubsystem.deactivateCompactMode();
        }
    }
    
    /**
     * Update telemetry display
     */
    protected void updateTelemetry() {
        telemetry.addData("Status", "Running");
        telemetry.addData("Runtime", "%.1f s", runtime.seconds());
        telemetry.addData("Heading", "%.1f°", driveSubsystem.getHeading());
        
        // Artifact color detection
        int artifactColor = sensorSubsystem.detectArtifactColor();
        String colorString = "Unknown";
        if (artifactColor == 1) colorString = "Purple";
        else if (artifactColor == 2) colorString = "Green";
        telemetry.addData("Artifact Color", colorString);
        
        // Distance sensors
        telemetry.addData("Front Distance", "%.1f in", sensorSubsystem.getFrontDistance());
        telemetry.addData("Back Distance", "%.1f in", sensorSubsystem.getBackDistance());
        telemetry.addData("Left Distance", "%.1f in", sensorSubsystem.getLeftDistance());
        telemetry.addData("Right Distance", "%.1f in", sensorSubsystem.getRightDistance());
        
        // Servo positions
        double[] servoPositions = manipulatorSubsystem.getServoPositions();
        telemetry.addData("Gripper Position", "%.2f", servoPositions[0]);
        telemetry.addData("Gate Position", "%.2f", servoPositions[1]);
        telemetry.addData("Classifier Position", "%.2f", servoPositions[2]);
        
        // Motor powers
        double[] motorPowers = manipulatorSubsystem.getMotorPowers();
        telemetry.addData("Intake Power", "%.2f", motorPowers[0]);
        telemetry.addData("Elevator Power", "%.2f", motorPowers[1]);
        
        // Shooter configuration
        double[] shooterConfig = shooterSubsystem.getShooterConfiguration();
        telemetry.addData("Shooter Angle", "%.2f", shooterConfig[0]);
        telemetry.addData("Shooter Height", "%.2f", shooterConfig[1]);
        telemetry.addData("Shooter Power", "%.2f", shooterConfig[2]);
        
        // Storage information
        telemetry.addData("Storage", manipulatorSubsystem.getStorageSummary());
        
        // Endgame information
        telemetry.addData("Endgame", endgameSubsystem.getEndgameStatus());
        
        telemetry.update();
    }
    
    /**
     * Update gamepad button states for edge detection
     */
    protected void updateGamepadStates() {
        lastA = gamepad1.a;
        lastB = gamepad1.b;
        lastX = gamepad1.x;
        lastY = gamepad1.y;
        lastLeftBumper = gamepad1.left_bumper;
        lastRightBumper = gamepad1.right_bumper;
    }
}
