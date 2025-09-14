package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * DECODE Shooter Subsystem
 * 
 * Handles all shooting functionality including:
 * - Shooter motor control
 * - Angle adjustment
 * - Height adjustment
 * - Shooting calculations
 * - Field position optimization
 */
public class DecodeShooterSubsystem {
    
    // Motors
    private DcMotorEx artifactShooter;
    
    // Servos
    private Servo shooterAngle;
    private Servo shooterHeight;
    
    // Constants
    private static final double SHOOTER_POWER = 0.8;
    private static final double SHOOTER_SPINUP_TIME = 1000; // milliseconds
    
    // Shooter positions
    private static final double SHOOTER_ANGLE_LOW = 0.2;
    private static final double SHOOTER_ANGLE_MEDIUM = 0.5;
    private static final double SHOOTER_ANGLE_HIGH = 0.8;
    
    // Shooter height positions
    private static final double SHOOTER_HEIGHT_LOW = 0.1;
    private static final double SHOOTER_HEIGHT_MEDIUM = 0.5;
    private static final double SHOOTER_HEIGHT_HIGH = 0.9;
    
    // Field dimensions
    private static final double FIELD_LENGTH = 144.0; // inches
    private static final double FIELD_WIDTH = 144.0;  // inches
    private static final double GOAL_HEIGHT = 12.0;   // inches
    
    // Shooting parameters
    private static final double MIN_SHOOTING_DISTANCE = 12.0;
    private static final double MAX_SHOOTING_DISTANCE = 72.0;
    private static final double OPTIMAL_SHOOTING_DISTANCE = 36.0;
    
    /**
     * Initialize the shooter subsystem
     */
    public void init(HardwareMap hardwareMap) {
        // Initialize motor
        artifactShooter = hardwareMap.get(DcMotorEx.class, "artifact_shooter");
        
        // Set motor direction
        artifactShooter.setDirection(DcMotorSimple.Direction.FORWARD);
        
        // Set motor mode
        artifactShooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        
        // Initialize servos
        shooterAngle = hardwareMap.get(Servo.class, "shooter_angle");
        shooterHeight = hardwareMap.get(Servo.class, "shooter_height");
        
        // Set initial servo positions
        shooterAngle.setPosition(SHOOTER_ANGLE_MEDIUM);
        shooterHeight.setPosition(SHOOTER_HEIGHT_MEDIUM);
    }
    
    /**
     * Control artifact shooter
     */
    public void setShooterPower(double power) {
        artifactShooter.setPower(power);
    }
    
    /**
     * Start shooter
     */
    public void startShooter() {
        setShooterPower(SHOOTER_POWER);
    }
    
    /**
     * Stop shooter
     */
    public void stopShooter() {
        setShooterPower(0);
    }
    
    /**
     * Reverse shooter
     */
    public void reverseShooter() {
        setShooterPower(-SHOOTER_POWER);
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
    public void setShooterAngleLow() {
        setShooterAngle(SHOOTER_ANGLE_LOW);
    }
    
    /**
     * Set shooter to medium angle
     */
    public void setShooterAngleMedium() {
        setShooterAngle(SHOOTER_ANGLE_MEDIUM);
    }
    
    /**
     * Set shooter to high angle
     */
    public void setShooterAngleHigh() {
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
     * Configure shooter using AprilTag data
     */
    public void configureShooterFromAprilTag(double tagRange, double tagBearing, double tagElevation) {
        // Convert AprilTag data to shooting parameters
        double distance = tagRange * 12; // Convert feet to inches
        
        // Adjust for AprilTag elevation
        if (tagElevation > 10) { // High elevation
            setShooterAngle(SHOOTER_ANGLE_HIGH);
            setShooterHeight(SHOOTER_HEIGHT_HIGH);
        } else if (tagElevation > 0) { // Medium elevation
            setShooterAngle(SHOOTER_ANGLE_MEDIUM);
            setShooterHeight(SHOOTER_HEIGHT_MEDIUM);
        } else { // Low elevation
            setShooterAngle(SHOOTER_ANGLE_LOW);
            setShooterHeight(SHOOTER_HEIGHT_LOW);
        }
    }
    
    /**
     * Shoot artifact with current configuration
     */
    public void shootArtifact() {
        // Start shooter
        startShooter();
        
        // Wait for shooter to reach speed
        try {
            Thread.sleep(SHOOTER_SPINUP_TIME);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Stop shooter
        stopShooter();
    }
    
    /**
     * Shoot artifact with custom power
     */
    public void shootArtifact(double power) {
        // Start shooter with custom power
        setShooterPower(power);
        
        // Wait for shooter to reach speed
        try {
            Thread.sleep(SHOOTER_SPINUP_TIME);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Stop shooter
        stopShooter();
    }
    
    /**
     * Calculate optimal shooting parameters based on field position
     */
    public ShootingParameters calculateShootingParameters(double robotX, double robotY, double goalX, double goalY) {
        // Calculate distance to goal
        double distance = Math.sqrt(Math.pow(goalX - robotX, 2) + Math.pow(goalY - robotY, 2));
        
        // Calculate angle to goal
        double angle = Math.toDegrees(Math.atan2(goalY - robotY, goalX - robotX));
        
        // Determine shooting configuration
        double shooterAngle;
        double shooterHeight;
        double shooterPower;
        
        if (distance < 24) { // Close range
            shooterAngle = SHOOTER_ANGLE_LOW;
            shooterHeight = SHOOTER_HEIGHT_LOW;
            shooterPower = 0.6;  // Lower power
        } else if (distance < 48) { // Medium range
            shooterAngle = SHOOTER_ANGLE_MEDIUM;
            shooterHeight = SHOOTER_HEIGHT_MEDIUM;
            shooterPower = 0.8;  // Medium power
        } else { // Long range
            shooterAngle = SHOOTER_ANGLE_HIGH;
            shooterHeight = SHOOTER_HEIGHT_HIGH;
            shooterPower = 1.0;  // High power
        }
        
        return new ShootingParameters(shooterAngle, shooterHeight, shooterPower, distance, angle);
    }
    
    /**
     * Get the best shooting position on the field
     */
    public FieldPosition getOptimalShootingPosition(double goalX, double goalY) {
        // Calculate optimal position for shooting
        double optimalX = goalX - OPTIMAL_SHOOTING_DISTANCE;
        double optimalY = goalY;
        
        // Ensure position is within field bounds
        optimalX = Math.max(12, Math.min(optimalX, FIELD_LENGTH - 12));
        optimalY = Math.max(12, Math.min(optimalY, FIELD_WIDTH - 12));
        
        return new FieldPosition(optimalX, optimalY);
    }
    
    /**
     * Check if current position is good for shooting
     */
    public boolean isGoodShootingPosition(double robotX, double robotY, double goalX, double goalY) {
        double distance = Math.sqrt(Math.pow(goalX - robotX, 2) + Math.pow(goalY - robotY, 2));
        return distance >= MIN_SHOOTING_DISTANCE && distance <= MAX_SHOOTING_DISTANCE;
    }
    
    /**
     * Get current shooter configuration
     */
    public double[] getShooterConfiguration() {
        return new double[]{
            shooterAngle.getPosition(),
            shooterHeight.getPosition(),
            artifactShooter.getPower()
        };
    }
    
    /**
     * Reset shooter to default position
     */
    public void resetShooter() {
        setShooterAngle(SHOOTER_ANGLE_MEDIUM);
        setShooterHeight(SHOOTER_HEIGHT_MEDIUM);
        stopShooter();
    }
    
    /**
     * Shooting parameters class
     */
    public static class ShootingParameters {
        public final double shooterAngle;
        public final double shooterHeight;
        public final double shooterPower;
        public final double distance;
        public final double angle;
        
        public ShootingParameters(double shooterAngle, double shooterHeight, double shooterPower, double distance, double angle) {
            this.shooterAngle = shooterAngle;
            this.shooterHeight = shooterHeight;
            this.shooterPower = shooterPower;
            this.distance = distance;
            this.angle = angle;
        }
    }
    
    /**
     * Field position class
     */
    public static class FieldPosition {
        public final double x;
        public final double y;
        
        public FieldPosition(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }
}
