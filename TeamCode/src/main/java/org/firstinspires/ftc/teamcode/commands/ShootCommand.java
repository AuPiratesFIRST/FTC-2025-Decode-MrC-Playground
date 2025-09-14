package org.firstinspires.ftc.teamcode.commands;

import org.firstinspires.ftc.teamcode.subsystems.DecodeShooterSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DecodeManipulatorSubsystem;

/**
 * Shoot Command
 * 
 * Command for shooting artifacts into goals
 */
public class ShootCommand extends DecodeCommand {
    
    private DecodeShooterSubsystem shooterSubsystem;
    private DecodeManipulatorSubsystem manipulatorSubsystem;
    private double power;
    private long startTime;
    private boolean hasShot = false;
    
    /**
     * Create a shoot command
     */
    public ShootCommand(DecodeShooterSubsystem shooterSubsystem, 
                       DecodeManipulatorSubsystem manipulatorSubsystem, 
                       double power) {
        this.shooterSubsystem = shooterSubsystem;
        this.manipulatorSubsystem = manipulatorSubsystem;
        this.power = power;
    }
    
    @Override
    public void initialize() {
        startTime = System.currentTimeMillis();
        hasShot = false;
    }
    
    @Override
    public void execute() {
        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - startTime;
        
        if (elapsedTime < 1000) { // Spin up for 1 second
            shooterSubsystem.setShooterPower(power);
        } else if (elapsedTime < 1500 && !hasShot) { // Shoot for 0.5 seconds
            manipulatorSubsystem.openGate();
            hasShot = true;
        } else if (elapsedTime >= 1500) { // Stop after 1.5 seconds
            manipulatorSubsystem.closeGate();
            shooterSubsystem.stopShooter();
        }
    }
    
    @Override
    public boolean isFinished() {
        return System.currentTimeMillis() - startTime >= 1500;
    }
    
    @Override
    public void end() {
        manipulatorSubsystem.closeGate();
        shooterSubsystem.stopShooter();
    }
    
    @Override
    public void interrupt() {
        manipulatorSubsystem.closeGate();
        shooterSubsystem.stopShooter();
    }
}
