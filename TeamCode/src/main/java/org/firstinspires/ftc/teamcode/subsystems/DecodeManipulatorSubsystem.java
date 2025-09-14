package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * DECODE Manipulator Subsystem
 * 
 * Handles all artifact manipulation including:
 * - Intake system
 * - Elevator positioning
 * - Gripper control
 * - Gate control
 * - Classifier sorting
 */
public class DecodeManipulatorSubsystem {
    
    // Motors
    private DcMotorEx artifactIntake;
    private DcMotorEx artifactElevator;
    
    // Servos
    private Servo artifactGripper;
    private Servo artifactGate;
    private Servo artifactClassifier;
    
    // Constants
    private static final double INTAKE_POWER = 0.8;
    private static final double OUTTAKE_POWER = -0.6;
    private static final double ELEVATOR_POWER = 0.5;
    
    // Servo positions
    private static final double GRIPPER_OPEN = 0.0;
    private static final double GRIPPER_CLOSED = 1.0;
    private static final double GATE_OPEN = 0.0;
    private static final double GATE_CLOSED = 1.0;
    private static final double CLASSIFIER_NEUTRAL = 0.5;
    private static final double CLASSIFIER_PURPLE = 0.0;
    private static final double CLASSIFIER_GREEN = 1.0;
    
    // Storage positions (3 artifacts)
    private static final double STORAGE_POSITION_1 = 0.2;
    private static final double STORAGE_POSITION_2 = 0.5;
    private static final double STORAGE_POSITION_3 = 0.8;
    
    // Storage tracking
    private int[] storedArtifacts = new int[3]; // 1 = purple, 2 = green, 0 = empty
    private int storedCount = 0;
    
    /**
     * Initialize the manipulator subsystem
     */
    public void init(HardwareMap hardwareMap) {
        // Initialize motors
        artifactIntake = hardwareMap.get(DcMotorEx.class, "artifact_intake");
        artifactElevator = hardwareMap.get(DcMotorEx.class, "artifact_elevator");
        
        // Set motor directions
        artifactIntake.setDirection(DcMotorSimple.Direction.FORWARD);
        artifactElevator.setDirection(DcMotorSimple.Direction.FORWARD);
        
        // Set motor modes
        artifactIntake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        artifactElevator.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        
        // Initialize servos
        artifactGripper = hardwareMap.get(Servo.class, "artifact_gripper");
        artifactGate = hardwareMap.get(Servo.class, "artifact_gate");
        artifactClassifier = hardwareMap.get(Servo.class, "artifact_classifier");
        
        // Set initial servo positions
        artifactGripper.setPosition(GRIPPER_OPEN);
        artifactGate.setPosition(GATE_CLOSED);
        artifactClassifier.setPosition(CLASSIFIER_NEUTRAL);
        
        // Initialize storage
        resetStorage();
    }
    
    /**
     * Control artifact intake
     */
    public void setIntakePower(double power) {
        artifactIntake.setPower(power);
    }
    
    /**
     * Start intake
     */
    public void startIntake() {
        setIntakePower(INTAKE_POWER);
    }
    
    /**
     * Start outtake
     */
    public void startOuttake() {
        setIntakePower(OUTTAKE_POWER);
    }
    
    /**
     * Stop intake
     */
    public void stopIntake() {
        setIntakePower(0);
    }
    
    /**
     * Control artifact elevator
     */
    public void setElevatorPower(double power) {
        artifactElevator.setPower(power);
    }
    
    /**
     * Move elevator up
     */
    public void elevatorUp() {
        setElevatorPower(ELEVATOR_POWER);
    }
    
    /**
     * Move elevator down
     */
    public void elevatorDown() {
        setElevatorPower(-ELEVATOR_POWER);
    }
    
    /**
     * Stop elevator
     */
    public void stopElevator() {
        setElevatorPower(0);
    }
    
    /**
     * Control artifact gripper
     */
    public void setGripperPosition(double position) {
        artifactGripper.setPosition(position);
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
     * Control artifact gate
     */
    public void setGatePosition(double position) {
        artifactGate.setPosition(position);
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
     * Control artifact classifier
     */
    public void setClassifierPosition(double position) {
        artifactClassifier.setPosition(position);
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
     * Store an artifact
     */
    public boolean storeArtifact(int artifactColor) {
        if (storedCount < 3) {
            storedArtifacts[storedCount] = artifactColor;
            storedCount++;
            return true;
        }
        return false; // Storage full
    }
    
    /**
     * Get stored artifact at index
     */
    public int getStoredArtifact(int index) {
        if (index >= 0 && index < storedCount) {
            return storedArtifacts[index];
        }
        return 0; // Empty
    }
    
    /**
     * Remove stored artifact at index
     */
    public void removeStoredArtifact(int index) {
        if (index >= 0 && index < storedCount) {
            // Shift remaining artifacts
            for (int i = index; i < storedCount - 1; i++) {
                storedArtifacts[i] = storedArtifacts[i + 1];
            }
            storedCount--;
        }
    }
    
    /**
     * Get number of stored artifacts
     */
    public int getStoredCount() {
        return storedCount;
    }
    
    /**
     * Check if storage is full
     */
    public boolean isStorageFull() {
        return storedCount >= 3;
    }
    
    /**
     * Check if storage is empty
     */
    public boolean isStorageEmpty() {
        return storedCount == 0;
    }
    
    /**
     * Get storage position for index
     */
    public double getStoragePosition(int index) {
        switch (index) {
            case 0: return STORAGE_POSITION_1;
            case 1: return STORAGE_POSITION_2;
            case 2: return STORAGE_POSITION_3;
            default: return CLASSIFIER_NEUTRAL;
        }
    }
    
    /**
     * Move to storage position
     */
    public void moveToStoragePosition(int index) {
        setClassifierPosition(getStoragePosition(index));
    }
    
    /**
     * Reset storage
     */
    public void resetStorage() {
        storedArtifacts = new int[3];
        storedCount = 0;
        resetClassifier();
    }
    
    /**
     * Get storage summary
     */
    public String getStorageSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("Storage: [");
        for (int i = 0; i < storedCount; i++) {
            if (i > 0) summary.append(", ");
            summary.append(storedArtifacts[i] == 1 ? "P" : storedArtifacts[i] == 2 ? "G" : "?");
        }
        summary.append("] (").append(storedCount).append("/3)");
        return summary.toString();
    }
    
    /**
     * Get current servo positions
     */
    public double[] getServoPositions() {
        return new double[]{
            artifactGripper.getPosition(),
            artifactGate.getPosition(),
            artifactClassifier.getPosition()
        };
    }
    
    /**
     * Get current motor powers
     */
    public double[] getMotorPowers() {
        return new double[]{
            artifactIntake.getPower(),
            artifactElevator.getPower()
        };
    }
    
    /**
     * Get elevator position
     */
    public int getElevatorPosition() {
        return artifactElevator.getCurrentPosition();
    }
}
