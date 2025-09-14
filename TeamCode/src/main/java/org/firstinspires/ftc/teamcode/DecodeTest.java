package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * DECODE Test OpMode
 * 
 * This OpMode is used to test individual hardware components
 * and verify proper functionality before competition.
 * 
 * Test Sequence:
 * 1. Drive motors test
 * 2. Manipulator motors test
 * 3. Servo position test
 * 4. Sensor reading test
 * 5. IMU calibration test
 */
@TeleOp(name="DECODE Test", group="DECODE")
public class DecodeTest extends LinearOpMode {
    
    // Hardware
    private DecodeRobotHardware robot = new DecodeRobotHardware();
    
    // Timer
    private ElapsedTime runtime = new ElapsedTime();
    
    @Override
    public void runOpMode() {
        // Initialize hardware
        robot.init(hardwareMap);
        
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
        testIMU();
        
        // Test complete
        telemetry.addData("Status", "All tests completed");
        telemetry.update();
        
        // Keep running to display sensor data
        while (opModeIsActive()) {
            displaySensorData();
        }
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
        
        // Left front
        telemetry.addData("Testing", "Left Front Motor");
        telemetry.update();
        robot.leftFrontDrive.setPower(testPower);
        sleep(testTime);
        robot.leftFrontDrive.setPower(0);
        
        // Left back
        telemetry.addData("Testing", "Left Back Motor");
        telemetry.update();
        robot.leftBackDrive.setPower(testPower);
        sleep(testTime);
        robot.leftBackDrive.setPower(0);
        
        // Right front
        telemetry.addData("Testing", "Right Front Motor");
        telemetry.update();
        robot.rightFrontDrive.setPower(testPower);
        sleep(testTime);
        robot.rightFrontDrive.setPower(0);
        
        // Right back
        telemetry.addData("Testing", "Right Back Motor");
        telemetry.update();
        robot.rightBackDrive.setPower(testPower);
        sleep(testTime);
        robot.rightBackDrive.setPower(0);
        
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
        
        double testPower = 0.5;
        int testTime = 1000;
        
        // Intake motor
        telemetry.addData("Testing", "Intake Motor");
        telemetry.update();
        robot.setIntakePower(testPower);
        sleep(testTime);
        robot.setIntakePower(0);
        
        // Elevator motor
        telemetry.addData("Testing", "Elevator Motor");
        telemetry.update();
        robot.setElevatorPower(testPower);
        sleep(testTime);
        robot.setElevatorPower(0);
        
        // Launcher motor
        telemetry.addData("Testing", "Launcher Motor");
        telemetry.update();
        robot.setLauncherPower(testPower);
        sleep(testTime);
        robot.setLauncherPower(0);
        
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
        robot.openGripper();
        sleep(1000);
        robot.closeGripper();
        sleep(1000);
        
        // Test gate
        telemetry.addData("Testing", "Gate Servo");
        telemetry.update();
        robot.openGate();
        sleep(1000);
        robot.closeGate();
        sleep(1000);
        
        // Test classifier
        telemetry.addData("Testing", "Classifier Servo");
        telemetry.update();
        robot.setClassifierPurple();
        sleep(1000);
        robot.setClassifierGreen();
        sleep(1000);
        robot.resetClassifier();
        sleep(1000);
        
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
        int color = robot.detectArtifactColor();
        telemetry.addData("Color Detection", color == 1 ? "Purple" : color == 2 ? "Green" : "Unknown");
        telemetry.update();
        sleep(2000);
        
        // Test distance sensors
        telemetry.addData("Testing", "Distance Sensors");
        telemetry.update();
        telemetry.addData("Front Distance", "%.1f in", robot.getFrontDistance());
        telemetry.addData("Back Distance", "%.1f in", robot.getBackDistance());
        telemetry.addData("Left Distance", "%.1f in", robot.getLeftDistance());
        telemetry.addData("Right Distance", "%.1f in", robot.getRightDistance());
        telemetry.update();
        sleep(2000);
        
        telemetry.addData("Sensors", "Test Complete");
        telemetry.update();
        sleep(1000);
    }
    
    /**
     * Test IMU
     */
    private void testIMU() {
        telemetry.addData("Test", "IMU");
        telemetry.update();
        
        // Reset IMU
        robot.resetHeading();
        sleep(1000);
        
        // Test heading
        telemetry.addData("Testing", "IMU Heading");
        telemetry.update();
        double heading = robot.getHeading();
        telemetry.addData("Current Heading", "%.1f°", heading);
        telemetry.update();
        sleep(2000);
        
        telemetry.addData("IMU", "Test Complete");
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
        telemetry.addData("Heading", "%.1f°", robot.getHeading());
        
        // Color sensor data
        int color = robot.detectArtifactColor();
        String colorString = "Unknown";
        if (color == 1) colorString = "Purple";
        else if (color == 2) colorString = "Green";
        telemetry.addData("Artifact Color", colorString);
        telemetry.addData("Color RGB", "R:%d G:%d B:%d", 
                         robot.artifactColorSensor.red(),
                         robot.artifactColorSensor.green(),
                         robot.artifactColorSensor.blue());
        
        // Distance sensor data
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
        telemetry.addData("Launcher Power", "%.2f", robot.artifactLauncher.getPower());
        
        // Drive motor powers
        telemetry.addData("LF Power", "%.2f", robot.leftFrontDrive.getPower());
        telemetry.addData("LB Power", "%.2f", robot.leftBackDrive.getPower());
        telemetry.addData("RF Power", "%.2f", robot.rightFrontDrive.getPower());
        telemetry.addData("RB Power", "%.2f", robot.rightBackDrive.getPower());
        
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
