# DECODE Robot Design Documentation

## Overview
This document outlines the design and implementation of a robot for the 2025-2026 FIRST Tech Challenge game "DECODE™" presented by RTX.

## Game Analysis

### Key Game Elements
- **ARTIFACTS**: Main scoring elements (purple and green colored)
- **PATTERN**: Scoring based on artifact color matching a MOTIF (2 purple + 1 green in specific order)
- **CLASSIFIER**: System with SQUARE, RAMP, and GATE components
- **GOAL**: 3-sided structure with triangular opening
- **OBELISK**: Triangular prism outside field perimeter
- **LAUNCH ZONES**: Triangular areas for scoring
- **LOADING ZONE**: 23" x 23" area for artifact management

### Match Structure
- 30-second AUTO period
- 8-second transition
- 2-minute TELEOP period

## Robot Architecture

### Drive System
- **Type**: Mecanum Drive
- **Motors**: 4x GoBILDA 5202 motors with 20:1 gear ratio
- **Wheels**: 4" mecanum wheels
- **Capabilities**: Omnidirectional movement (forward, backward, strafe, turn)

### Manipulator System
- **Intake**: Continuous rotation motor for artifact collection
- **Elevator**: Motor with encoder for vertical artifact positioning
- **Gripper**: Servo-controlled gripping mechanism
- **Gate**: Servo-controlled release mechanism
- **Classifier**: Servo for sorting artifacts by color
- **Launcher**: Motor for launching artifacts into scoring areas

### Sensor Suite
- **Color Sensor**: Detects artifact colors (purple/green)
- **Distance Sensors**: 4x sensors for navigation and obstacle avoidance
  - Front, back, left, right positioning
- **IMU**: Inertial measurement unit for field orientation

### Control System
- **Robot Controller**: REV Control Hub or Android device
- **Driver Station**: Android device for teleop control
- **Programming**: Java-based OpModes

## Hardware Configuration

### Motor Mapping
```
left_front_drive    - Left front mecanum wheel
left_back_drive     - Left back mecanum wheel
right_front_drive   - Right front mecanum wheel
right_back_drive    - Right back mecanum wheel
artifact_intake     - Intake mechanism
artifact_elevator   - Elevator mechanism
artifact_launcher   - Launcher mechanism
```

### Servo Mapping
```
artifact_gripper    - Gripper open/close
artifact_gate       - Gate open/close
artifact_classifier - Classifier position (purple/green/neutral)
```

### Sensor Mapping
```
artifact_color_sensor   - Color detection
front_distance_sensor   - Front obstacle detection
back_distance_sensor    - Back obstacle detection
left_distance_sensor    - Left obstacle detection
right_distance_sensor   - Right obstacle detection
imu                     - Field orientation
```

## Software Architecture

### Core Classes

#### DecodeRobotHardware
- Central hardware configuration class
- Manages all motors, servos, and sensors
- Provides high-level control methods
- Handles hardware initialization and configuration

#### DecodeTeleop
- Main teleoperated control OpMode
- Gamepad 1: Drive control and basic manipulation
- Gamepad 2: Advanced controls and fine adjustments
- Real-time telemetry display

#### DecodeAutonomous
- Autonomous operation OpMode
- Supports multiple starting positions
- Encoder-based movement
- Automated artifact collection and scoring

#### DecodeRobotUtils
- Utility methods for common operations
- Movement calculations and path following
- Artifact handling routines
- Sensor data processing

#### DecodeConfig
- Configuration constants and settings
- Hardware mapping names
- Timing and power constants
- Field dimensions and tolerances

#### DecodeTest
- Hardware testing and verification OpMode
- Individual component testing
- Real-time sensor data display
- Calibration assistance

## Control Scheme

### Gamepad 1 (Primary Driver)
- **Left Stick**: Forward/backward movement
- **Right Stick**: Turning
- **Left Trigger**: Strafe left
- **Right Trigger**: Strafe right
- **A Button**: Intake artifacts
- **B Button**: Outtake artifacts
- **X Button**: Open gripper
- **Y Button**: Close gripper
- **D-pad Up**: Elevator up
- **D-pad Down**: Elevator down
- **Left Bumper**: Launch artifacts
- **Right Bumper**: Reverse launcher

### Gamepad 2 (Secondary Driver)
- **A Button**: Set classifier for purple
- **B Button**: Set classifier for green
- **X Button**: Reset classifier
- **Y Button**: Open gate
- **Left Bumper**: Close gate
- **D-pad Up**: Fine elevator up
- **D-pad Down**: Fine elevator down
- **Right Trigger**: Variable intake power
- **Left Trigger**: Variable outtake power

## Autonomous Strategies

### Blue Alliance - Left Starting Position
1. Move to artifact collection area
2. Collect first artifact
3. Move to classifier and score
4. Return to collection area
5. Collect second artifact
6. Move to different scoring position
7. Score second artifact
8. Move to launch zone
9. Execute leave maneuver

### Blue Alliance - Right Starting Position
- Mirrored version of left position strategy

### Red Alliance
- Similar strategies adapted for red alliance field layout

## Scoring Mechanisms

### Artifact Collection
1. Navigate to loading zone
2. Use intake system to collect artifacts
3. Detect artifact color using color sensor
4. Secure artifact with gripper

### Artifact Classification
1. Move artifact to classifier
2. Set classifier position based on color
3. Release artifact into appropriate channel
4. Reset classifier for next artifact

### Artifact Scoring
1. Position robot at scoring location
2. Elevate artifact to appropriate height
3. Open gate to release artifact
4. Verify successful scoring

## Safety Features

### Hardware Safety
- Motor power limits to prevent damage
- Servo position limits
- Emergency stop functionality
- Hardware timeout protection

### Software Safety
- Input validation and range checking
- Error handling and recovery
- Telemetry monitoring
- Debug mode for testing

## Testing and Calibration

### Hardware Testing
- Individual motor testing
- Servo position verification
- Sensor calibration
- IMU orientation setup

### Software Testing
- OpMode functionality verification
- Autonomous routine testing
- Teleop control testing
- Sensor data validation

## Future Enhancements

### Potential Improvements
- Vision system integration for better navigation
- Advanced path planning algorithms
- Machine learning for artifact classification
- Enhanced autonomous strategies
- Real-time strategy adaptation

### Modular Design
- Easy hardware component replacement
- Configurable control schemes
- Extensible sensor integration
- Scalable autonomous routines

## Troubleshooting

### Common Issues
1. **Hardware Mapping Errors**: Verify all device names match configuration
2. **Motor Direction Issues**: Check motor wiring and direction settings
3. **Servo Position Problems**: Calibrate servo positions and ranges
4. **Sensor Reading Errors**: Verify sensor connections and power
5. **IMU Calibration**: Ensure proper IMU orientation setup

### Debug Tools
- DecodeTest OpMode for hardware verification
- Telemetry display for real-time monitoring
- Logging system for error tracking
- Configuration validation tools

## Conclusion

This DECODE robot design provides a comprehensive solution for the 2025-2026 FTC game. The modular architecture allows for easy customization and enhancement, while the robust software framework ensures reliable operation during competition.

The robot is designed to be competitive in both autonomous and teleoperated periods, with particular emphasis on efficient artifact collection, classification, and scoring. The extensive sensor suite and advanced control systems provide the foundation for sophisticated gameplay strategies.

For questions or support, refer to the individual class documentation and the FTC programming resources.
