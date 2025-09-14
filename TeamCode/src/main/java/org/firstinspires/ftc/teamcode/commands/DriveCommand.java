package org.firstinspires.ftc.teamcode.commands;

import org.firstinspires.ftc.teamcode.subsystems.DecodeDriveSubsystem;

/**
 * Drive Command
 * 
 * Command for driving the robot using mecanum wheels
 */
public class DriveCommand extends DecodeCommand {
    
    private DecodeDriveSubsystem driveSubsystem;
    private double forward;
    private double strafe;
    private double turn;
    
    /**
     * Create a drive command
     */
    public DriveCommand(DecodeDriveSubsystem driveSubsystem, double forward, double strafe, double turn) {
        this.driveSubsystem = driveSubsystem;
        this.forward = forward;
        this.strafe = strafe;
        this.turn = turn;
    }
    
    @Override
    public void initialize() {
        // No initialization needed
    }
    
    @Override
    public void execute() {
        driveSubsystem.mecanumDrive(forward, strafe, turn);
    }
    
    @Override
    public boolean isFinished() {
        return false; // Continuous command
    }
    
    @Override
    public void end() {
        driveSubsystem.stopDriveMotors();
    }
    
    @Override
    public void interrupt() {
        driveSubsystem.stopDriveMotors();
    }
}
