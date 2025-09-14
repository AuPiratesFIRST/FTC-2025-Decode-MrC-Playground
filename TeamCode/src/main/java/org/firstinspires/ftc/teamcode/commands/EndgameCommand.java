package org.firstinspires.ftc.teamcode.commands;

import org.firstinspires.ftc.teamcode.subsystems.DecodeEndgameSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DecodeDriveSubsystem;

/**
 * Endgame Command
 * 
 * Command for positioning robot in 18"x18" endgame square
 */
public class EndgameCommand extends DecodeCommand {
    
    private DecodeEndgameSubsystem endgameSubsystem;
    private DecodeDriveSubsystem driveSubsystem;
    private boolean isLeftRobot;
    private boolean isPositioned = false;
    
    /**
     * Create an endgame command
     */
    public EndgameCommand(DecodeEndgameSubsystem endgameSubsystem, 
                         DecodeDriveSubsystem driveSubsystem, 
                         boolean isLeftRobot) {
        this.endgameSubsystem = endgameSubsystem;
        this.driveSubsystem = driveSubsystem;
        this.isLeftRobot = isLeftRobot;
    }
    
    @Override
    public void initialize() {
        // Enter endgame mode
        endgameSubsystem.enterEndgameMode();
        
        // Activate compact mode
        endgameSubsystem.activateCompactMode();
        
        isPositioned = false;
    }
    
    @Override
    public void execute() {
        if (!isPositioned) {
            // Calculate optimal position
            DecodeEndgameSubsystem.EndgamePosition targetPosition = 
                endgameSubsystem.calculateOptimalPosition(isLeftRobot);
            
            // Move to position (simplified - would need actual positioning logic)
            // This is a placeholder for the actual positioning algorithm
            driveSubsystem.mecanumDrive(0, 0, 0); // Stop driving
            
            // Mark as positioned
            isPositioned = true;
        }
    }
    
    @Override
    public boolean isFinished() {
        return isPositioned && endgameSubsystem.fitsInEndgameSquare();
    }
    
    @Override
    public void end() {
        // Ensure robot is in compact mode for endgame
        if (!endgameSubsystem.isCompactMode()) {
            endgameSubsystem.activateCompactMode();
        }
    }
    
    @Override
    public void interrupt() {
        // Exit endgame mode if interrupted
        endgameSubsystem.exitEndgameMode();
    }
}
