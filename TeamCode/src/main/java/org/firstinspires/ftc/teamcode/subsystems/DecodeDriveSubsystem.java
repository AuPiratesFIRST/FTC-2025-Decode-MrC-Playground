package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.Range;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AxesOrder;
import org.firstinspires.ftc.robotcore.external.navigation.AxesReference;
import org.firstinspires.ftc.robotcore.external.navigation.Orientation;

/**
 * DECODE Drive Subsystem
 * 
 * Handles all mecanum drive functionality including:
 * - Omnidirectional movement
 * - Field-relative driving
 * - Encoder-based movement
 * - IMU integration
 */
public class DecodeDriveSubsystem {
    
    // Drive Motors
    private DcMotorEx leftFrontDrive;
    private DcMotorEx leftBackDrive;
    private DcMotorEx rightFrontDrive;
    private DcMotorEx rightBackDrive;
    
    // IMU
    private IMU imu;
    
    // Constants
    private static final double WHEEL_DIAMETER_INCHES = 4.0;
    private static final double COUNTS_PER_MOTOR_REV = 28.0; // GoBILDA 5202 motor
    private static final double DRIVE_GEAR_REDUCTION = 20.0; // 20:1 gear ratio
    private static final double COUNTS_PER_INCH = (COUNTS_PER_MOTOR_REV * DRIVE_GEAR_REDUCTION) / (WHEEL_DIAMETER_INCHES * Math.PI);
    
    // Drive constants
    private static final double DRIVE_SPEED = 0.7;
    private static final double TURN_SPEED = 0.5;
    private static final double STRAFE_SPEED = 0.6;
    private static final double PRECISION_SPEED = 0.3;
    
    /**
     * Initialize the drive subsystem
     */
    public void init(HardwareMap hardwareMap) {
        // Initialize drive motors
        leftFrontDrive = hardwareMap.get(DcMotorEx.class, "left_front_drive");
        leftBackDrive = hardwareMap.get(DcMotorEx.class, "left_back_drive");
        rightFrontDrive = hardwareMap.get(DcMotorEx.class, "right_front_drive");
        rightBackDrive = hardwareMap.get(DcMotorEx.class, "right_back_drive");
        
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
        
        // Initialize IMU
        imu = hardwareMap.get(IMU.class, "imu");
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
     * Drive using mecanum wheels
     */
    public void mecanumDrive(double forward, double strafe, double turn) {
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
        setDriveMotorPowers(leftFront, leftBack, rightFront, rightBack);
    }
    
    /**
     * Drive forward/backward
     */
    public void driveForward(double power) {
        mecanumDrive(power, 0, 0);
    }
    
    /**
     * Strafe left/right
     */
    public void strafe(double power) {
        mecanumDrive(0, power, 0);
    }
    
    /**
     * Turn left/right
     */
    public void turn(double power) {
        mecanumDrive(0, 0, power);
    }
    
    /**
     * Move forward by specified distance using encoders
     */
    public void moveForward(double distance) {
        int targetPosition = (int) (distance * COUNTS_PER_INCH);
        
        setDriveMotorModes(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        setDriveMotorModes(DcMotor.RunMode.RUN_TO_POSITION);
        
        leftFrontDrive.setTargetPosition(targetPosition);
        leftBackDrive.setTargetPosition(targetPosition);
        rightFrontDrive.setTargetPosition(targetPosition);
        rightBackDrive.setTargetPosition(targetPosition);
        
        setDriveMotorPowers(DRIVE_SPEED, DRIVE_SPEED, DRIVE_SPEED, DRIVE_SPEED);
        
        // Wait for movement to complete
        while (leftFrontDrive.isBusy()) {
            // Continue until movement is complete
        }
        
        stopDriveMotors();
        setDriveMotorModes(DcMotor.RunMode.RUN_USING_ENCODER);
    }
    
    /**
     * Strafe left by specified distance using encoders
     */
    public void strafeLeft(double distance) {
        int targetPosition = (int) (distance * COUNTS_PER_INCH);
        
        setDriveMotorModes(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        setDriveMotorModes(DcMotor.RunMode.RUN_TO_POSITION);
        
        leftFrontDrive.setTargetPosition(-targetPosition);
        leftBackDrive.setTargetPosition(targetPosition);
        rightFrontDrive.setTargetPosition(targetPosition);
        rightBackDrive.setTargetPosition(-targetPosition);
        
        setDriveMotorPowers(STRAFE_SPEED, STRAFE_SPEED, STRAFE_SPEED, STRAFE_SPEED);
        
        // Wait for movement to complete
        while (leftFrontDrive.isBusy()) {
            // Continue until movement is complete
        }
        
        stopDriveMotors();
        setDriveMotorModes(DcMotor.RunMode.RUN_USING_ENCODER);
    }
    
    /**
     * Strafe right by specified distance using encoders
     */
    public void strafeRight(double distance) {
        strafeLeft(-distance);
    }
    
    /**
     * Turn by specified angle using IMU
     */
    public void turnToAngle(double targetAngle) {
        double currentAngle = getHeading();
        double angleDifference = targetAngle - currentAngle;
        
        // Normalize angle difference
        while (angleDifference > 180) angleDifference -= 360;
        while (angleDifference < -180) angleDifference += 360;
        
        if (angleDifference > 0) {
            // Turn right
            setDriveMotorPowers(TURN_SPEED, TURN_SPEED, -TURN_SPEED, -TURN_SPEED);
        } else {
            // Turn left
            setDriveMotorPowers(-TURN_SPEED, -TURN_SPEED, TURN_SPEED, TURN_SPEED);
        }
        
        // Wait for turn to complete
        while (Math.abs(getHeading() - targetAngle) > 5.0) {
            // Continue until turn is complete
        }
        
        stopDriveMotors();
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
     * Get encoder counts per inch
     */
    public double getCountsPerInch() {
        return COUNTS_PER_INCH;
    }
    
    /**
     * Get current motor positions
     */
    public int[] getMotorPositions() {
        return new int[]{
            leftFrontDrive.getCurrentPosition(),
            leftBackDrive.getCurrentPosition(),
            rightFrontDrive.getCurrentPosition(),
            rightBackDrive.getCurrentPosition()
        };
    }
    
    /**
     * Check if any motor is busy
     */
    public boolean isBusy() {
        return leftFrontDrive.isBusy() || leftBackDrive.isBusy() || 
               rightFrontDrive.isBusy() || rightBackDrive.isBusy();
    }
}
