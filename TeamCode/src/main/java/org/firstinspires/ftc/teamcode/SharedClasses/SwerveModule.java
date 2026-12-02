
package org.firstinspires.ftc.teamcode.SharedClasses;

import com.qualcomm.robotcore.hardware.DcMotorEx;

public class SwerveModule {

    // Hardware
    private final DcMotorEx driveMotor;

    // Variables
    private double targetAngle = 0.0;
    private double targetSpeed = 0.0;

    // Constructor
    public SwerveModule(DcMotorEx driveMotor) {
        this.driveMotor = driveMotor;
    }

    // Calculate wheel movement
    public void calculateMovement(double forward, double right) {

        // Calculate desired wheel speed
        targetSpeed = Math.hypot(forward, right);

        // Joystick deadzone
        if (targetSpeed < 0.05) {
            targetSpeed = 0.0;
            return;
        }

        // Calculate desired wheel angle
        targetAngle = Math.toDegrees(
                Math.atan2(right, forward)
        );

        // Limit motor power
        targetSpeed = Math.min(targetSpeed, 1.0);

    }

}
