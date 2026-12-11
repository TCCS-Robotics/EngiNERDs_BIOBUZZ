package org.firstinspires.ftc.teamcode;

// Annotation used to indicate that a parameter cannot be null.
import androidx.annotation.NonNull;

// FTC Dashboard and Road Runner libraries.
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.ftc.Actions;

// Standard FTC SDK libraries.
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

// Shared hardware mapping and configuration.
import org.firstinspires.ftc.teamcode.RR_Background.MecanumDrive;
import org.firstinspires.ftc.teamcode.SharedClasses.RobotHardware;

// Registers this autonomous program on the Driver Hub.
@Autonomous(name = "RR_Long_Auto")
public class RR_Long_Auto extends LinearOpMode {

    @Override
    public void runOpMode() throws InterruptedException {

        // ========== INITIALIZE HARDWARE ==========

        // Map and configure the robot's motors, servos, and sensors.
        // Do this before Road Runner configures the drivetrain.
        RobotHardware robot = new RobotHardware();
        robot.init(hardwareMap);

        // Ensure the intake starts stopped.
        robot.intake.setPower(0);

        // ========== INITIALIZE ROAD RUNNER ==========

        // Pose2d(x, y, heading): position in inches, heading in radians.
        // Start at the origin, facing the positive X direction.
        Pose2d startPose = new Pose2d(0, 0, 0);

        // Create the Road Runner drive object using the starting pose.
        MecanumDrive drive = new MecanumDrive(hardwareMap, startPose);

        // Wait for the driver to press START.
        waitForStart();

        // Exit if STOP was pressed during initialization.
        if (isStopRequested()) return;

        // ========== AUTONOMOUS SEQUENCE ==========

        // SequentialAction runs each action in order.
        // runBlocking waits until the sequence finishes or is interrupted.
        try {
            Actions.runBlocking(new SequentialAction(

                    // STEP 1: Turn on the intake at full power.
                    // The motor continues spinning after this action ends.
                    new IntakeAction(robot.intake, 1.0),

                    // STEP 2: Drive forward to X = 64 inches.
                    // lineToX uses an absolute X coordinate, not a distance.
                    // build() converts the planned movement into an Action.
                    drive.actionBuilder(startPose)
                            .lineToX(64)
                            .build(),

                    // STEP 3: Stop the intake before returning.
                    new IntakeAction(robot.intake, 0.0),

                    // STEP 4: Return to X = 0 inches.
                    // Start planning from the expected end of STEP 2.
                    drive.actionBuilder(new Pose2d(64, 0, 0))
                            .lineToX(0)
                            .build()
            ));
        } finally {
            // Cleanup: stop the intake when leaving the try block,
            // whether the sequence finishes normally or is interrupted.
            robot.intake.setPower(0);
        }
    }

    // ========== CUSTOM INTAKE ACTION ==========

    // Reusable Road Runner action for starting, stopping, or reversing
    // the intake. Static means it does not need the enclosing OpMode.
    public static class IntakeAction implements Action {

        // Store the motor reference and requested power.
        // final means these values cannot be reassigned after construction.
        private final DcMotor intake;
        private final double power;

        // Constructor: receives the motor and desired power (-1.0 to 1.0).
        // Examples: 1.0 = full positive power, 0.0 = stop,
        // -1.0 = full reverse power (relative to configured motor direction).
        public IntakeAction(DcMotor intake, double power) {
            this.intake = intake;
            this.power = power;
        }

        // Road Runner calls run() when executing this action.
        // The telemetry packet can carry data to FTC Dashboard.
        @Override
        public boolean run(@NonNull TelemetryPacket telemetryPacket) {

            // Apply the requested power to the intake motor.
            intake.setPower(power);

            // false = action complete; true = call run() again.
            // Returning false does NOT stop the motor. Its power remains
            // set until another command changes it or the robot is stopped.
            return false;
        }
    }
}
