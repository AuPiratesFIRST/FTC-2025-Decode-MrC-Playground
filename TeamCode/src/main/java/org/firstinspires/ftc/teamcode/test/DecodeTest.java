package org.firstinspires.ftc.teamcode.test;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.subsystems.DecodeDriveSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DecodeManipulatorSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DecodeShooterSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DecodeSensorSubsystem;

/**
 * DECODE Test OpMode
 * 
 * This OpMode is used to test individual hardware components
 * and verify proper functionality before competition.
 */
@TeleOp(name="DECODE Test", group="DECODE")
public class DecodeTest extends org.firstinspires.ftc.robotcore.external.Telemetry {
    
    // Subsystems
    private DecodeDriveSubsystem driveSubsystem;
    private DecodeManipulatorSubsystem manipulatorSubsystem;
    private DecodeShooterSubsystem shooterSubsystem;
    private DecodeSensorSubsystem sensorSubsystem;
    
    // Timer
    private ElapsedTime runtime;
    
    @Override
    public void runOpMode() {
        // Initialize subsystems
        initializeSubsystems();
        
        // Wait for start
        telemetry.addData("Status", "Initialized");
        telemetry.addData("Instructions", "Press START to begin hardware test");
        telemetry.update();
        
        waitForStart();
        
        // Run hardware tests
        testDriveMotors();
        testManipulatorMotors();
        testServos();
        testSensors();
        
        // Test complete
        telemetry.addData("Status", "All tests completed");
        telemetry.update();
        
        // Keep running to display sensor data
        while (opModeIsActive()) {
            displaySensorData();
        }
    }
    
    /**
     * Initialize all subsystems
     */
    private void initializeSubsystems() {
        // Initialize subsystems
        driveSubsystem = new DecodeDriveSubsystem();
        manipulatorSubsystem = new DecodeManipulatorSubsystem();
        shooterSubsystem = new DecodeShooterSubsystem();
        sensorSubsystem = new DecodeSensorSubsystem();
        
        driveSubsystem.init(hardwareMap);
        manipulatorSubsystem.init(hardwareMap);
        shooterSubsystem.init(hardwareMap);
        sensorSubsystem.init(hardwareMap);
        
        // Initialize timer
        runtime = new ElapsedTime();
        
        telemetry.addData("Status", "Subsystems Initialized");
        telemetry.update();
    }
    
    /**
     * Test drive motors
     */
    private void testDriveMotors() {
        telemetry.addData("Test", "Drive Motors");
        telemetry.update();
        
        // Test each motor individually
        double testPower = 0.3;
        int testTime = 1000; // 1 second
        
        // Test mecanum drive
        telemetry.addData("Testing", "Mecanum Drive");
        telemetry.update();
        driveSubsystem.mecanumDrive(testPower, 0, 0); // Forward
        sleep(testTime);
        driveSubsystem.mecanumDrive(0, testPower, 0); // Strafe
        sleep(testTime);
        driveSubsystem.mecanumDrive(0, 0, testPower); // Turn
        sleep(testTime);
        driveSubsystem.stopDriveMotors();
        
        telemetry.addData("Drive Motors", "Test Complete");
        telemetry.update();
        sleep(1000);
    }
    
    /**
     * Test manipulator motors
     */
    private void testManipulatorMotors() {
        telemetry.addData("Test", "Manipulator Motors");
        telemetry.update();
        
        // Intake motor
        telemetry.addData("Testing", "Intake Motor");
        telemetry.update();
        manipulatorSubsystem.startIntake();
        sleep(1000);
        manipulatorSubsystem.stopIntake();
        
        // Elevator motor
        telemetry.addData("Testing", "Elevator Motor");
        telemetry.update();
        manipulatorSubsystem.elevatorUp();
        sleep(1000);
        manipulatorSubsystem.stopElevator();
        
        telemetry.addData("Manipulator Motors", "Test Complete");
        telemetry.update();
        sleep(1000);
    }
    
    /**
     * Test servos
     */
    private void testServos() {
        telemetry.addData("Test", "Servos");
        telemetry.update();
        
        // Test gripper
        telemetry.addData("Testing", "Gripper Servo");
        telemetry.update();
        manipulatorSubsystem.openGripper();
        sleep(1000);
        manipulatorSubsystem.closeGripper();
        sleep(1000);
        
        // Test gate
        telemetry.addData("Testing", "Gate Servo");
        telemetry.update();
        manipulatorSubsystem.openGate();
        sleep(1000);
        manipulatorSubsystem.closeGate();
        sleep(1000);
        
        // Test classifier
        telemetry.addData("Testing", "Classifier Servo");
        telemetry.update();
        manipulatorSubsystem.setClassifierPurple();
        sleep(1000);
        manipulatorSubsystem.setClassifierGreen();
        sleep(1000);
        manipulatorSubsystem.resetClassifier();
        sleep(1000);
        
        // Test shooter servos
        telemetry.addData("Testing", "Shooter Servos");
        telemetry.update();
        shooterSubsystem.setShooterAngleLow();
        shooterSubsystem.setShooterHeightLow();
        sleep(1000);
        shooterSubsystem.setShooterAngleHigh();
        shooterSubsystem.setShooterHeightHigh();
        sleep(1000);
        shooterSubsystem.resetShooter();
        
        telemetry.addData("Servos", "Test Complete");
        telemetry.update();
        sleep(1000);
    }
    
    /**
     * Test sensors
     */
    private void testSensors() {
        telemetry.addData("Test", "Sensors");
        telemetry.update();
        
        // Test color sensor
        telemetry.addData("Testing", "Color Sensor");
        telemetry.update();
        int color = sensorSubsystem.detectArtifactColor();
        telemetry.addData("Color Detection", color == 1 ? "Purple" : color == 2 ? "Green" : "Unknown");
        telemetry.update();
        sleep(2000);
        
        // Test distance sensors
        telemetry.addData("Testing", "Distance Sensors");
        telemetry.update();
        telemetry.addData("Front Distance", "%.1f in", sensorSubsystem.getFrontDistance());
        telemetry.addData("Back Distance", "%.1f in", sensorSubsystem.getBackDistance());
        telemetry.addData("Left Distance", "%.1f in", sensorSubsystem.getLeftDistance());
        telemetry.addData("Right Distance", "%.1f in", sensorSubsystem.getRightDistance());
        telemetry.update();
        sleep(2000);
        
        telemetry.addData("Sensors", "Test Complete");
        telemetry.update();
        sleep(1000);
    }
    
    /**
     * Display real-time sensor data
     */
    private void displaySensorData() {
        telemetry.clear();
        telemetry.addData("Status", "Real-time Sensor Data");
        telemetry.addData("Runtime", "%.1f s", runtime.seconds());
        
        // IMU data
        telemetry.addData("Heading", "%.1f°", driveSubsystem.getHeading());
        
        // Color sensor data
        int color = sensorSubsystem.detectArtifactColor();
        String colorString = "Unknown";
        if (color == 1) colorString = "Purple";
        else if (color == 2) colorString = "Green";
        telemetry.addData("Artifact Color", colorString);
        
        // Distance sensor data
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
        
        telemetry.update();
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
}
