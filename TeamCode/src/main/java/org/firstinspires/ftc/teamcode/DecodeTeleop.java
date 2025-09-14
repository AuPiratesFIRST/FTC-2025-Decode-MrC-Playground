package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.Range;

/**
 * DECODE Teleop OpMode
 * 
 * This OpMode provides teleoperated control of the DECODE robot.
 * 
 * Controls:
 * - Gamepad 1: Drive control (left stick: forward/back, right stick: turn, left trigger: strafe left, right trigger: strafe right)
 * - Gamepad 1: Artifact manipulation (A: intake, B: outtake, X: open gripper, Y: close gripper)
 * - Gamepad 1: Elevator control (D-pad up: up, D-pad down: down)
 * - Gamepad 1: Shooter control (left bumper: shoot, right bumper: reverse shooter)
 * - Gamepad 2: Advanced controls (classifier, gate, fine elevator control, shooter angle)
 * 
 * Features:
 * - Mecanum drive with field-relative orientation
 * - Artifact color detection and classification
 * - Intake and outtake systems
 * - Elevator control for artifact placement
 * - Launcher system for scoring
 */
@TeleOp(name="DECODE Teleop", group="DECODE")
public class DecodeTeleop extends LinearOpMode {
    
    // Hardware
    private DecodeRobotHardware robot = new DecodeRobotHardware();
    
    // Drive constants
    private static final double DRIVE_SPEED = 0.7;
    private static final double TURN_SPEED = 0.5;
    private static final double STRAFE_SPEED = 0.6;
    
    // Manipulator constants
    private static final double INTAKE_POWER = 0.8;
    private static final double OUTTAKE_POWER = -0.6;
    private static final double ELEVATOR_POWER = 0.5;
    private static final double SHOOTER_POWER = 0.8;
    
    // Gamepad state tracking
    private boolean lastA = false;
    private boolean lastB = false;
    private boolean lastX = false;
    private boolean lastY = false;
    private boolean lastLeftBumper = false;
    private boolean lastRightBumper = false;
    
    @Override
    public void runOpMode() {
        // Initialize hardware
        robot.init(hardwareMap);
        
        // Wait for start
        telemetry.addData("Status", "Initialized");
        telemetry.addData("Instructions", "Press START to begin teleop");
        telemetry.update();
        
        waitForStart();
        
        // Reset IMU heading
        robot.resetHeading();
        
        // Main loop
        while (opModeIsActive()) {
            // Drive control
            driveControl();
            
            // Artifact manipulation
            artifactManipulation();
            
            // Elevator control
            elevatorControl();
            
            // Launcher control
            launcherControl();
            
            // Advanced controls (Gamepad 2)
            advancedControls();
            
            // Telemetry
            updateTelemetry();
            
            // Update gamepad states
            updateGamepadStates();
        }
    }
    
    /**
     * Handle drive control using Gamepad 1
     */
    private void driveControl() {
        // Get gamepad inputs
        double forward = -gamepad1.left_stick_y;  // Forward/back
        double turn = gamepad1.right_stick_x;     // Turn
        double strafe = gamepad1.left_trigger - gamepad1.right_trigger; // Strafe
        
        // Apply speed limits
        forward = Range.clip(forward, -DRIVE_SPEED, DRIVE_SPEED);
        turn = Range.clip(turn, -TURN_SPEED, TURN_SPEED);
        strafe = Range.clip(strafe, -STRAFE_SPEED, STRAFE_SPEED);
        
        // Calculate mecanum wheel powers
        double leftFront = forward + turn + strafe;
        double leftBack = forward + turn - strafe;
        double rightFront = forward - turn - strafe;
        double rightBack = forward - turn + strafe;
        
        // Normalize powers to prevent exceeding 1.0
        double maxPower = Math.max(Math.max(Math.abs(leftFront), Math.abs(leftBack)), 
                                 Math.max(Math.abs(rightFront), Math.abs(rightBack)));
        if (maxPower > 1.0) {
            leftFront /= maxPower;
            leftBack /= maxPower;
            rightFront /= maxPower;
            rightBack /= maxPower;
        }
        
        // Set motor powers
        robot.setDriveMotorPowers(leftFront, leftBack, rightFront, rightBack);
    }
    
    /**
     * Handle artifact manipulation using Gamepad 1
     */
    private void artifactManipulation() {
        // Intake control (A button)
        if (gamepad1.a && !lastA) {
            robot.setIntakePower(INTAKE_POWER);
        } else if (!gamepad1.a && lastA) {
            robot.setIntakePower(0);
        }
        
        // Outtake control (B button)
        if (gamepad1.b && !lastB) {
            robot.setIntakePower(OUTTAKE_POWER);
        } else if (!gamepad1.b && lastB) {
            robot.setIntakePower(0);
        }
        
        // Gripper control
        if (gamepad1.x && !lastX) {
            robot.openGripper();
        }
        if (gamepad1.y && !lastY) {
            robot.closeGripper();
        }
    }
    
    /**
     * Handle elevator control using Gamepad 1 D-pad
     */
    private void elevatorControl() {
        if (gamepad1.dpad_up) {
            robot.setElevatorPower(ELEVATOR_POWER);
        } else if (gamepad1.dpad_down) {
            robot.setElevatorPower(-ELEVATOR_POWER);
        } else {
            robot.setElevatorPower(0);
        }
    }
    
    /**
     * Handle shooter control using Gamepad 1 bumpers
     */
    private void launcherControl() {
        if (gamepad1.left_bumper && !lastLeftBumper) {
            robot.setShooterPower(SHOOTER_POWER);
        } else if (!gamepad1.left_bumper && lastLeftBumper) {
            robot.setShooterPower(0);
        }
        
        if (gamepad1.right_bumper && !lastRightBumper) {
            robot.setShooterPower(-SHOOTER_POWER);
        } else if (!gamepad1.right_bumper && lastRightBumper) {
            robot.setShooterPower(0);
        }
    }
    
    /**
     * Handle advanced controls using Gamepad 2
     */
    private void advancedControls() {
        // Classifier control
        if (gamepad2.a) {
            robot.setClassifierPurple();
        } else if (gamepad2.b) {
            robot.setClassifierGreen();
        } else if (gamepad2.x) {
            robot.resetClassifier();
        }
        
        // Gate control
        if (gamepad2.y) {
            robot.openGate();
        } else if (gamepad2.left_bumper) {
            robot.closeGate();
        }
        
        // Fine elevator control
        if (gamepad2.dpad_up) {
            robot.setElevatorPower(ELEVATOR_POWER * 0.3);
        } else if (gamepad2.dpad_down) {
            robot.setElevatorPower(-ELEVATOR_POWER * 0.3);
        }
        
        // Intake control
        if (gamepad2.right_trigger > 0.1) {
            robot.setIntakePower(INTAKE_POWER * gamepad2.right_trigger);
        } else if (gamepad2.left_trigger > 0.1) {
            robot.setIntakePower(-OUTTAKE_POWER * gamepad2.left_trigger);
        }
        
        // Shooter angle control
        if (gamepad2.dpad_left) {
            robot.setShooterLow();
        } else if (gamepad2.dpad_right) {
            robot.setShooterHigh();
        }
    }
    
    /**
     * Update telemetry display
     */
    private void updateTelemetry() {
        telemetry.addData("Status", "Running");
        telemetry.addData("Heading", "%.1f°", robot.getHeading());
        
        // Artifact color detection
        int artifactColor = robot.detectArtifactColor();
        String colorString = "Unknown";
        if (artifactColor == 1) colorString = "Purple";
        else if (artifactColor == 2) colorString = "Green";
        telemetry.addData("Artifact Color", colorString);
        
        // Distance sensors
        telemetry.addData("Front Distance", "%.1f in", robot.getFrontDistance());
        telemetry.addData("Back Distance", "%.1f in", robot.getBackDistance());
        telemetry.addData("Left Distance", "%.1f in", robot.getLeftDistance());
        telemetry.addData("Right Distance", "%.1f in", robot.getRightDistance());
        
        // Servo positions
        telemetry.addData("Gripper Position", "%.2f", robot.artifactGripper.getPosition());
        telemetry.addData("Gate Position", "%.2f", robot.artifactGate.getPosition());
        telemetry.addData("Classifier Position", "%.2f", robot.artifactClassifier.getPosition());
        
        // Motor powers
        telemetry.addData("Intake Power", "%.2f", robot.artifactIntake.getPower());
        telemetry.addData("Elevator Power", "%.2f", robot.artifactElevator.getPower());
        telemetry.addData("Shooter Power", "%.2f", robot.artifactShooter.getPower());
        
        telemetry.update();
    }
    
    /**
     * Update gamepad button states for edge detection
     */
    private void updateGamepadStates() {
        lastA = gamepad1.a;
        lastB = gamepad1.b;
        lastX = gamepad1.x;
        lastY = gamepad1.y;
        lastLeftBumper = gamepad1.left_bumper;
        lastRightBumper = gamepad1.right_bumper;
    }
}
