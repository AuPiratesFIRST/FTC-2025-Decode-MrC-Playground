package org.firstinspires.ftc.teamcode.commands;

/**
 * DECODE Command Base Class
 * 
 * Base class for all commands in the DECODE robot system.
 * Provides common functionality for command execution and management.
 */
public abstract class DecodeCommand {
    
    protected boolean isFinished = false;
    protected boolean isInitialized = false;
    protected boolean isInterrupted = false;
    
    /**
     * Initialize the command
     */
    public abstract void initialize();
    
    /**
     * Execute the command
     */
    public abstract void execute();
    
    /**
     * Check if the command is finished
     */
    public abstract boolean isFinished();
    
    /**
     * End the command
     */
    public abstract void end();
    
    /**
     * Interrupt the command
     */
    public abstract void interrupt();
    
    /**
     * Run the command
     */
    public void run() {
        if (!isInitialized) {
            initialize();
            isInitialized = true;
        }
        
        if (!isFinished && !isInterrupted) {
            execute();
            isFinished = isFinished();
        }
        
        if (isFinished || isInterrupted) {
            end();
        }
    }
    
    /**
     * Reset the command
     */
    public void reset() {
        isFinished = false;
        isInitialized = false;
        isInterrupted = false;
    }
    
    /**
     * Check if command is running
     */
    public boolean isRunning() {
        return isInitialized && !isFinished && !isInterrupted;
    }
}
