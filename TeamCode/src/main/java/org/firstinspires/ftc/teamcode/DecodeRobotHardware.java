package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AxesOrder;
import org.firstinspires.ftc.robotcore.external.navigation.AxesReference;
import org.firstinspires.ftc.robotcore.external.navigation.Orientation;

/**
 * DECODE Robot Hardware Configuration
 * 
 * This class contains all the hardware definitions for the DECODE robot.
 * It includes drive motors, manipulator motors/servos, sensors, and IMU.
 * 
 * Key Features for DECODE:
 * - Mecanum drive system for omnidirectional movement
 * - Artifact manipulator system
 * - Color sensors for artifact detection
 * - Distance sensors for navigation
 * - IMU for field orientation
 */
public class DecodeRobotHardware {
    
    // Drive Motors (Mecanum Drive)
    public DcMotorEx leftFrontDrive = null;
    public DcMotorEx leftBackDrive = null;
    public DcMotorEx rightFrontDrive = null;
    public DcMotorEx rightBackDrive = null;
    
    // Manipulator Motors
    public DcMotorEx artifactIntake = null;
    public DcMotorEx artifactElevator = null;
    public DcMotorEx artifactShooter = null;
    
    // Manipulator Servos
    public Servo artifactGripper = null;
    public Servo artifactGate = null;
    public Servo artifactClassifier = null;
    public Servo shooterAngle = null;
    public Servo shooterHeight = null;
    
    // Sensors
    public ColorSensor artifactColorSensor = null;
    public DistanceSensor frontDistanceSensor = null;
    public DistanceSensor backDistanceSensor = null;
    public DistanceSensor leftDistanceSensor = null;
    public DistanceSensor rightDistanceSensor = null;
    
    // IMU
    public IMU imu = null;
    
    // AprilTag Detection
    public com.qualcomm.robotcore.hardware.HardwareMap hardwareMap;
    
    // Constants
    public static final double WHEEL_DIAMETER_INCHES = 4.0;
    public static final double COUNTS_PER_MOTOR_REV = 28.0; // GoBILDA 5202 motor
    public static final double DRIVE_GEAR_REDUCTION = 20.0; // 20:1 gear ratio
    public static final double COUNTS_PER_INCH = (COUNTS_PER_MOTOR_REV * DRIVE_GEAR_REDUCTION) / (WHEEL_DIAMETER_INCHES * Math.PI);
    
    // Servo positions
    public static final double GRIPPER_OPEN = 0.0;
    public static final double GRIPPER_CLOSED = 1.0;
    public static final double GATE_OPEN = 0.0;
    public static final double GATE_CLOSED = 1.0;
    public static final double CLASSIFIER_NEUTRAL = 0.5;
    public static final double CLASSIFIER_PURPLE = 0.0;
    public static final double CLASSIFIER_GREEN = 1.0;
    
    // Shooter positions
    public static final double SHOOTER_ANGLE_LOW = 0.2;
    public static final double SHOOTER_ANGLE_MEDIUM = 0.5;
    public static final double SHOOTER_ANGLE_HIGH = 0.8;
    
    // Shooter height positions
    public static final double SHOOTER_HEIGHT_LOW = 0.1;
    public static final double SHOOTER_HEIGHT_MEDIUM = 0.5;
    public static final double SHOOTER_HEIGHT_HIGH = 0.9;
    
    // Storage positions (3 artifacts)
    public static final double STORAGE_POSITION_1 = 0.2;
    public static final double STORAGE_POSITION_2 = 0.5;
    public static final double STORAGE_POSITION_3 = 0.8;
    
    // Artifact colors (RGB values)
    public static final int PURPLE_RED_THRESHOLD = 100;
    public static final int PURPLE_BLUE_THRESHOLD = 150;
    public static final int GREEN_RED_THRESHOLD = 50;
    public static final int GREEN_BLUE_THRESHOLD = 100;
    
    // Hardware map
    private HardwareMap hwMap = null;
    private ElapsedTime period = new ElapsedTime();
    
    /**
     * Initialize all hardware devices
     */
    public void init(HardwareMap ahwMap) {
        hwMap = ahwMap;
        
        // Initialize drive motors
        leftFrontDrive = hwMap.get(DcMotorEx.class, "left_front_drive");
        leftBackDrive = hwMap.get(DcMotorEx.class, "left_back_drive");
        rightFrontDrive = hwMap.get(DcMotorEx.class, "right_front_drive");
        rightBackDrive = hwMap.get(DcMotorEx.class, "right_back_drive");
        
        // Set motor directions
        leftFrontDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        leftBackDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        rightFrontDrive.setDirection(DcMotorSimple.Direction.FORWARD);
        rightBackDrive.setDirection(DcMotorSimple.Direction.FORWARD);
        
        // Set motor modes
        setDriveMotorModes(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        setDriveMotorModes(DcMotor.RunMode.RUN_USING_ENCODER);
        
        // Set motor zero power behavior
        setDriveMotorZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        
        // Initialize manipulator motors
        artifactIntake = hwMap.get(DcMotorEx.class, "artifact_intake");
        artifactElevator = hwMap.get(DcMotorEx.class, "artifact_elevator");
        artifactShooter = hwMap.get(DcMotorEx.class, "artifact_shooter");
        
        // Set manipulator motor directions
        artifactIntake.setDirection(DcMotorSimple.Direction.FORWARD);
        artifactElevator.setDirection(DcMotorSimple.Direction.FORWARD);
        artifactShooter.setDirection(DcMotorSimple.Direction.FORWARD);
        
        // Set manipulator motor modes
        artifactIntake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        artifactElevator.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        artifactShooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        
        // Initialize servos
        artifactGripper = hwMap.get(Servo.class, "artifact_gripper");
        artifactGate = hwMap.get(Servo.class, "artifact_gate");
        artifactClassifier = hwMap.get(Servo.class, "artifact_classifier");
        shooterAngle = hwMap.get(Servo.class, "shooter_angle");
        shooterHeight = hwMap.get(Servo.class, "shooter_height");
        
        // Set initial servo positions
        artifactGripper.setPosition(GRIPPER_OPEN);
        artifactGate.setPosition(GATE_CLOSED);
        artifactClassifier.setPosition(CLASSIFIER_NEUTRAL);
        shooterAngle.setPosition(SHOOTER_ANGLE_MEDIUM);
        shooterHeight.setPosition(SHOOTER_HEIGHT_MEDIUM);
        
        // Initialize sensors
        artifactColorSensor = hwMap.get(ColorSensor.class, "artifact_color_sensor");
        frontDistanceSensor = hwMap.get(DistanceSensor.class, "front_distance_sensor");
        backDistanceSensor = hwMap.get(DistanceSensor.class, "back_distance_sensor");
        leftDistanceSensor = hwMap.get(DistanceSensor.class, "left_distance_sensor");
        rightDistanceSensor = hwMap.get(DistanceSensor.class, "right_distance_sensor");
        
        // Initialize IMU
        imu = hwMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot.LogoFacingDirection logoDirection = RevHubOrientationOnRobot.LogoFacingDirection.UP;
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection = RevHubOrientationOnRobot.UsbFacingDirection.FORWARD;
        RevHubOrientationOnRobot orientationOnRobot = new RevHubOrientationOnRobot(logoDirection, usbDirection);
        imu.initialize(new com.qualcomm.robotcore.hardware.IMU.Parameters(orientationOnRobot));
    }
    
    /**
     * Set all drive motors to the same mode
     */
    public void setDriveMotorModes(DcMotor.RunMode mode) {
        leftFrontDrive.setMode(mode);
        leftBackDrive.setMode(mode);
        rightFrontDrive.setMode(mode);
        rightBackDrive.setMode(mode);
    }
    
    /**
     * Set all drive motors to the same zero power behavior
     */
    public void setDriveMotorZeroPowerBehavior(DcMotor.ZeroPowerBehavior behavior) {
        leftFrontDrive.setZeroPowerBehavior(behavior);
        leftBackDrive.setZeroPowerBehavior(behavior);
        rightFrontDrive.setZeroPowerBehavior(behavior);
        rightBackDrive.setZeroPowerBehavior(behavior);
    }
    
    /**
     * Set all drive motor powers
     */
    public void setDriveMotorPowers(double leftFront, double leftBack, double rightFront, double rightBack) {
        leftFrontDrive.setPower(leftFront);
        leftBackDrive.setPower(leftBack);
        rightFrontDrive.setPower(rightFront);
        rightBackDrive.setPower(rightBack);
    }
    
    /**
     * Stop all drive motors
     */
    public void stopDriveMotors() {
        setDriveMotorPowers(0, 0, 0, 0);
    }
    
    /**
     * Get current robot heading from IMU
     */
    public double getHeading() {
        Orientation orientation = imu.getRobotOrientation(AxesReference.INTRINSIC, AxesOrder.ZYX, AngleUnit.DEGREES);
        return orientation.firstAngle;
    }
    
    /**
     * Reset IMU heading
     */
    public void resetHeading() {
        imu.resetYaw();
    }
    
    /**
     * Detect artifact color
     * @return 1 for purple, 2 for green, 0 for unknown
     */
    public int detectArtifactColor() {
        int red = artifactColorSensor.red();
        int green = artifactColorSensor.green();
        int blue = artifactColorSensor.blue();
        
        // Purple detection: high red and blue, low green
        if (red > PURPLE_RED_THRESHOLD && blue > PURPLE_BLUE_THRESHOLD && green < red && green < blue) {
            return 1; // Purple
        }
        // Green detection: high green, low red and blue
        else if (green > red && green > blue && red < GREEN_RED_THRESHOLD && blue < GREEN_BLUE_THRESHOLD) {
            return 2; // Green
        }
        
        return 0; // Unknown
    }
    
    /**
     * Get distance from front sensor
     */
    public double getFrontDistance() {
        return frontDistanceSensor.getDistance(com.qualcomm.robotcore.hardware.DistanceUnit.INCH);
    }
    
    /**
     * Get distance from back sensor
     */
    public double getBackDistance() {
        return backDistanceSensor.getDistance(com.qualcomm.robotcore.hardware.DistanceUnit.INCH);
    }
    
    /**
     * Get distance from left sensor
     */
    public double getLeftDistance() {
        return leftDistanceSensor.getDistance(com.qualcomm.robotcore.hardware.DistanceUnit.INCH);
    }
    
    /**
     * Get distance from right sensor
     */
    public double getRightDistance() {
        return rightDistanceSensor.getDistance(com.qualcomm.robotcore.hardware.DistanceUnit.INCH);
    }
    
    /**
     * Control artifact intake
     */
    public void setIntakePower(double power) {
        artifactIntake.setPower(power);
    }
    
    /**
     * Control artifact elevator
     */
    public void setElevatorPower(double power) {
        artifactElevator.setPower(power);
    }
    
    /**
     * Control artifact launcher
     */
    public void setLauncherPower(double power) {
        artifactLauncher.setPower(power);
    }
    
    /**
     * Control artifact gripper
     */
    public void setGripperPosition(double position) {
        artifactGripper.setPosition(position);
    }
    
    /**
     * Control artifact gate
     */
    public void setGatePosition(double position) {
        artifactGate.setPosition(position);
    }
    
    /**
     * Control artifact classifier
     */
    public void setClassifierPosition(double position) {
        artifactClassifier.setPosition(position);
    }
    
    /**
     * Open gripper
     */
    public void openGripper() {
        setGripperPosition(GRIPPER_OPEN);
    }
    
    /**
     * Close gripper
     */
    public void closeGripper() {
        setGripperPosition(GRIPPER_CLOSED);
    }
    
    /**
     * Open gate
     */
    public void openGate() {
        setGatePosition(GATE_OPEN);
    }
    
    /**
     * Close gate
     */
    public void closeGate() {
        setGatePosition(GATE_CLOSED);
    }
    
    /**
     * Set classifier for purple artifacts
     */
    public void setClassifierPurple() {
        setClassifierPosition(CLASSIFIER_PURPLE);
    }
    
    /**
     * Set classifier for green artifacts
     */
    public void setClassifierGreen() {
        setClassifierPosition(CLASSIFIER_GREEN);
    }
    
    /**
     * Reset classifier to neutral
     */
    public void resetClassifier() {
        setClassifierPosition(CLASSIFIER_NEUTRAL);
    }
    
    /**
     * Control artifact shooter
     */
    public void setShooterPower(double power) {
        artifactShooter.setPower(power);
    }
    
    /**
     * Control shooter angle
     */
    public void setShooterAngle(double position) {
        shooterAngle.setPosition(position);
    }
    
    /**
     * Set shooter to low angle
     */
    public void setShooterLow() {
        setShooterAngle(SHOOTER_ANGLE_LOW);
    }
    
    /**
     * Set shooter to medium angle
     */
    public void setShooterMedium() {
        setShooterAngle(SHOOTER_ANGLE_MEDIUM);
    }
    
    /**
     * Set shooter to high angle
     */
    public void setShooterHigh() {
        setShooterAngle(SHOOTER_ANGLE_HIGH);
    }
    
    /**
     * Control shooter height
     */
    public void setShooterHeight(double position) {
        shooterHeight.setPosition(position);
    }
    
    /**
     * Set shooter to low height
     */
    public void setShooterHeightLow() {
        setShooterHeight(SHOOTER_HEIGHT_LOW);
    }
    
    /**
     * Set shooter to medium height
     */
    public void setShooterHeightMedium() {
        setShooterHeight(SHOOTER_HEIGHT_MEDIUM);
    }
    
    /**
     * Set shooter to high height
     */
    public void setShooterHeightHigh() {
        setShooterHeight(SHOOTER_HEIGHT_HIGH);
    }
    
    /**
     * Configure shooter for field position
     */
    public void configureShooterForPosition(double distance, double height) {
        // Calculate optimal angle and height based on distance and field position
        if (distance < 24) { // Close range
            setShooterAngle(SHOOTER_ANGLE_LOW);
            setShooterHeight(SHOOTER_HEIGHT_LOW);
        } else if (distance < 48) { // Medium range
            setShooterAngle(SHOOTER_ANGLE_MEDIUM);
            setShooterHeight(SHOOTER_HEIGHT_MEDIUM);
        } else { // Long range
            setShooterAngle(SHOOTER_ANGLE_HIGH);
            setShooterHeight(SHOOTER_HEIGHT_HIGH);
        }
    }
    
    /**
     * Shoot artifact into goal
     */
    public void shootArtifact(double power) {
        setShooterPower(power);
        // Wait for shooter to reach speed
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // Open gate to release artifact
        openGate();
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // Close gate and stop shooter
        closeGate();
        setShooterPower(0);
    }
}
