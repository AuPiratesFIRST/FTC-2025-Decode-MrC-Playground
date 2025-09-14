package org.firstinspires.ftc.teamcode;

/**
 * DECODE Shooting Strategy
 * 
 * This class calculates optimal shooting parameters based on field position,
 * AprilTag detection, and MOTIF pattern requirements.
 */
public class DecodeShootingStrategy {
    
    // Field dimensions (in inches)
    private static final double FIELD_LENGTH = 144.0; // 6 tiles
    private static final double FIELD_WIDTH = 144.0;  // 6 tiles
    private static final double GOAL_HEIGHT = 12.0;   // Estimated goal height
    
    // Shooting parameters
    private static final double MIN_SHOOTING_DISTANCE = 12.0;
    private static final double MAX_SHOOTING_DISTANCE = 72.0;
    private static final double OPTIMAL_SHOOTING_DISTANCE = 36.0;
    
    // MOTIF pattern storage
    private int[] motifPattern = new int[3]; // 1 = purple, 2 = green
    private int currentScoringPosition = 0;
    private int[] storedArtifacts = new int[3]; // Track stored artifacts
    private int storedCount = 0;
    
    /**
     * Set the MOTIF pattern from AprilTag detection
     */
    public void setMotifPattern(int[] pattern) {
        motifPattern = pattern.clone();
        currentScoringPosition = 0;
    }
    
    /**
     * Get the next color that should be scored
     */
    public int getNextScoringColor() {
        if (currentScoringPosition < motifPattern.length) {
            return motifPattern[currentScoringPosition];
        }
        return 0; // Pattern complete
    }
    
    /**
     * Check if an artifact should be scored now
     */
    public boolean shouldScoreArtifact(int artifactColor) {
        return artifactColor == getNextScoringColor();
    }
    
    /**
     * Store an artifact for later scoring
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
     * Get the next stored artifact that should be scored
     */
    public int getNextStoredArtifact() {
        int nextColor = getNextScoringColor();
        for (int i = 0; i < storedCount; i++) {
            if (storedArtifacts[i] == nextColor) {
                return i; // Return index of artifact to use
            }
        }
        return -1; // No matching artifact found
    }
    
    /**
     * Remove a stored artifact (after scoring)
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
     * Advance to next scoring position
     */
    public void advanceScoringPosition() {
        currentScoringPosition++;
    }
    
    /**
     * Check if MOTIF pattern is complete
     */
    public boolean isPatternComplete() {
        return currentScoringPosition >= motifPattern.length;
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
            shooterAngle = 0.2; // Low angle
            shooterHeight = 0.1; // Low height
            shooterPower = 0.6;  // Lower power
        } else if (distance < 48) { // Medium range
            shooterAngle = 0.5; // Medium angle
            shooterHeight = 0.5; // Medium height
            shooterPower = 0.8;  // Medium power
        } else { // Long range
            shooterAngle = 0.8; // High angle
            shooterHeight = 0.9; // High height
            shooterPower = 1.0;  // High power
        }
        
        return new ShootingParameters(shooterAngle, shooterHeight, shooterPower, distance, angle);
    }
    
    /**
     * Calculate shooting parameters using AprilTag detection
     */
    public ShootingParameters calculateShootingParametersFromAprilTag(double tagRange, double tagBearing, double tagElevation) {
        // Convert AprilTag data to shooting parameters
        double distance = tagRange * 12; // Convert feet to inches
        
        double shooterAngle;
        double shooterHeight;
        double shooterPower;
        
        // Adjust for AprilTag elevation
        if (tagElevation > 10) { // High elevation
            shooterAngle = 0.8;
            shooterHeight = 0.9;
            shooterPower = 1.0;
        } else if (tagElevation > 0) { // Medium elevation
            shooterAngle = 0.5;
            shooterHeight = 0.5;
            shooterPower = 0.8;
        } else { // Low elevation
            shooterAngle = 0.2;
            shooterHeight = 0.1;
            shooterPower = 0.6;
        }
        
        return new ShootingParameters(shooterAngle, shooterHeight, shooterPower, distance, tagBearing);
    }
    
    /**
     * Get the best shooting position on the field
     */
    public FieldPosition getOptimalShootingPosition(double goalX, double goalY) {
        // Calculate optimal position for shooting
        // This would be calibrated based on field testing
        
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
     * Get shooting strategy summary
     */
    public String getStrategySummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("MOTIF Pattern: ");
        for (int color : motifPattern) {
            summary.append(color == 1 ? "P" : color == 2 ? "G" : "?");
        }
        summary.append("\nCurrent Position: ").append(currentScoringPosition);
        summary.append("\nStored Artifacts: ").append(storedCount);
        summary.append("\nNext Color: ").append(getNextScoringColor() == 1 ? "Purple" : getNextScoringColor() == 2 ? "Green" : "Complete");
        return summary.toString();
    }
    
    /**
     * Reset strategy for new match
     */
    public void reset() {
        motifPattern = new int[3];
        currentScoringPosition = 0;
        storedArtifacts = new int[3];
        storedCount = 0;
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
