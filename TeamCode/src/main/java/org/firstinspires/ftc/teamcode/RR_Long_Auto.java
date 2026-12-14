package org.firstinspires.ftc.teamcode;

// Annotation used to indicate that a parameter cannot be null.
import static org.firstinspires.ftc.teamcode.SharedClasses.RobotHardware.ARM_DOWN;
import static org.firstinspires.ftc.teamcode.SharedClasses.RobotHardware.ARM_UP;

import androidx.annotation.NonNull;

// FTC Dashboard and Road Runner libraries.
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.Vector2d;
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
        robot.flywheel.setVelocity(1100);
        sleep(3000);
        robot.AL.setPosition(ARM_UP);
        robot.AR.setPosition(ARM_UP);
        sleep(500);
        robot.AL.setPosition(ARM_DOWN);
        robot.AR.setPosition(ARM_DOWN);
        sleep(2000);
        robot.AL.setPosition(ARM_UP);
        robot.AR.setPosition(ARM_UP);
        sleep(500);
        robot.AL.setPosition(ARM_DOWN);
        robot.AR.setPosition(ARM_DOWN);
        sleep(2000);
        robot.AL.setPosition(ARM_UP);
        robot.AR.setPosition(ARM_UP);
        sleep(500);
        robot.AL.setPosition(ARM_DOWN);
        robot.AR.setPosition(ARM_DOWN);
        sleep(2000);
        robot.AL.setPosition(ARM_UP);
        robot.AR.setPosition(ARM_UP);
        sleep(500);
        robot.AL.setPosition(ARM_DOWN);
        robot.AR.setPosition(ARM_DOWN);
        robot.intake.setPower(-1);

        Actions.runBlocking(new SequentialAction(
                drive.actionBuilder(startPose)
                        .strafeTo(new Vector2d(-40, 0))
                        .build()

        ));
        robot.intake.setPower(0);

        Actions.runBlocking(new SequentialAction(
                drive.actionBuilder(startPose)
                        .strafeTo(new Vector2d(-40, 83))
                        .build()
        ));


    // ========== CUSTOM INTAKE ACTION ==========

    // Reusable Road Runner action for starting, stopping, or reversing
    // the intake. Static means it does not need the enclosing OpMode.

    }
}
