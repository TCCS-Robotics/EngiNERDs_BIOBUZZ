package org.firstinspires.ftc.teamcode.SharedClasses;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/** Blocking, Pinpoint-based autonomous movements. Call only from LinearOpMode. */
public class MecanumAutoDrive_Pinpoint {
    private final RobotHardware robot;
    private final LinearOpMode opMode;

    // Starting values; tune on your actual robot.
    private static final double KP_TRANSLATE = 0.055; // power per inch
    private static final double KP_HEADING = 1.5;     // power per radian
    private static final double POSITION_TOL_IN = 0.75;
    private static final double HEADING_TOL_RAD = Math.toRadians(3);
    private static final double MIN_TRANSLATE_POWER = 0.12;
    private static final double MIN_TURN_POWER = 0.10;

    public MecanumAutoDrive_Pinpoint(RobotHardware robot, LinearOpMode opMode) {
        this.robot = robot;
        this.opMode = opMode;
    }

    public void forward(double inches, double maxPower, double timeoutSeconds) {
        move(inches, 0, maxPower, timeoutSeconds);
    }

    public void backward(double inches, double maxPower, double timeoutSeconds) {
        move(-inches, 0, maxPower, timeoutSeconds);
    }

    public void strafeRight(double inches, double maxPower, double timeoutSeconds) {
        move(0, inches, maxPower, timeoutSeconds);
    }

    public void strafeLeft(double inches, double maxPower, double timeoutSeconds) {
        move(0, -inches, maxPower, timeoutSeconds);
    }

    /** Distances are robot-relative to its heading at the start of this command. */
    public void move(double forwardInches, double rightInches,
                     double maxPower, double timeoutSeconds) {
        maxPower = Range.clip(Math.abs(maxPower), 0.0, 1.0);
        if (maxPower == 0 || timeoutSeconds <= 0) { stop(); return; }

        robot.odo.update();
        double startX = robot.odo.getPosX(DistanceUnit.INCH);
        double startY = robot.odo.getPosY(DistanceUnit.INCH);
        double targetHeading = robot.odo.getHeading(AngleUnit.RADIANS);

        // Pinpoint X = robot forward, Y = robot left (standard FTC Pinpoint frame).
        // Rotate the desired robot-relative displacement into the field frame.
        double targetX = startX + forwardInches * Math.cos(targetHeading)
                + rightInches * Math.sin(targetHeading);
        double targetY = startY + forwardInches * Math.sin(targetHeading)
                - rightInches * Math.cos(targetHeading);

        ElapsedTime timer = new ElapsedTime();
        try {
            while (opMode.opModeIsActive() && timer.seconds() < timeoutSeconds) {
                robot.odo.update();
                double heading = robot.odo.getHeading(AngleUnit.RADIANS);
                double errorX = targetX - robot.odo.getPosX(DistanceUnit.INCH);
                double errorY = targetY - robot.odo.getPosY(DistanceUnit.INCH);
                double headingError = AngleUnit.normalizeRadians(targetHeading - heading);

                if (Math.hypot(errorX, errorY) <= POSITION_TOL_IN
                        && Math.abs(headingError) <= HEADING_TOL_RAD) break;

                // Field-frame error to robot-frame commands.
                double forwardError = errorX * Math.cos(heading) + errorY * Math.sin(heading);
                double rightError = errorX * Math.sin(heading) - errorY * Math.cos(heading);
                double forward = Range.clip(KP_TRANSLATE * forwardError, -maxPower, maxPower);
                double right = Range.clip(KP_TRANSLATE * rightError, -maxPower, maxPower);
                double turn = Range.clip(KP_HEADING * headingError, -maxPower, maxPower);

                if (Math.hypot(errorX, errorY) > POSITION_TOL_IN) {
                    if (Math.abs(forward) > 0 && Math.abs(forward) < MIN_TRANSLATE_POWER)
                        forward = Math.copySign(Math.min(MIN_TRANSLATE_POWER, maxPower), forward);
                    if (Math.abs(right) > 0 && Math.abs(right) < MIN_TRANSLATE_POWER)
                        right = Math.copySign(Math.min(MIN_TRANSLATE_POWER, maxPower), right);
                } else {
                    forward = 0;
                    right = 0;
                }
                if (Math.abs(headingError) <= HEADING_TOL_RAD) turn = 0;
                else if (Math.abs(turn) < MIN_TURN_POWER)
                    turn = Math.copySign(Math.min(MIN_TURN_POWER, maxPower), turn);

                setDrive(forward, right, turn, maxPower);
                opMode.telemetry.addData("Pinpoint X (in)", "%.1f", robot.odo.getPosX(DistanceUnit.INCH));
                opMode.telemetry.addData("Pinpoint Y (in)", "%.1f", robot.odo.getPosY(DistanceUnit.INCH));
                opMode.telemetry.addData("Remaining distance (in)", "%.1f", Math.hypot(errorX, errorY));
                opMode.telemetry.update();
                opMode.idle();
            }
        } finally {
            stop();
        }
    }

    /** Positive degrees = counterclockwise in the Pinpoint coordinate frame. */
    public void turnDegrees(double degrees, double maxPower, double timeoutSeconds) {
        maxPower = Range.clip(Math.abs(maxPower), 0, 1);
        if (maxPower == 0 || timeoutSeconds <= 0) { stop(); return; }
        robot.odo.update();
        double target = AngleUnit.normalizeRadians(
                robot.odo.getHeading(AngleUnit.RADIANS) + Math.toRadians(degrees));
        ElapsedTime timer = new ElapsedTime();
        try {
            while (opMode.opModeIsActive() && timer.seconds() < timeoutSeconds) {
                robot.odo.update();
                double error = AngleUnit.normalizeRadians(
                        target - robot.odo.getHeading(AngleUnit.RADIANS));
                if (Math.abs(error) <= HEADING_TOL_RAD) break;
                double turn = Range.clip(KP_HEADING * error, -maxPower, maxPower);
                if (Math.abs(turn) < MIN_TURN_POWER)
                    turn = Math.copySign(Math.min(MIN_TURN_POWER, maxPower), turn);
                setDrive(0, 0, turn, maxPower);
                opMode.telemetry.addData("Heading error (deg)", "%.1f", Math.toDegrees(error));
                opMode.telemetry.update();
                opMode.idle();
            }
        } finally {
            stop();
        }
    }

    private void setDrive(double forward, double right, double rotate, double maxPower) {
        double fl = forward + right + rotate;
        double fr = forward - right - rotate;
        double bl = forward - right + rotate;
        double br = forward + right - rotate;
        double scale = Math.max(1.0, Math.max(Math.max(Math.abs(fl), Math.abs(fr)),
                Math.max(Math.abs(bl), Math.abs(br))) / Math.max(maxPower, 0.001));
        robot.frontLeftDrive.setPower(fl / scale);
        robot.frontRightDrive.setPower(fr / scale);
        robot.backLeftDrive.setPower(bl / scale);
        robot.backRightDrive.setPower(br / scale);
    }

    public void stop() {
        robot.frontLeftDrive.setPower(0);
        robot.frontRightDrive.setPower(0);
        robot.backLeftDrive.setPower(0);
        robot.backRightDrive.setPower(0);
    }
}
