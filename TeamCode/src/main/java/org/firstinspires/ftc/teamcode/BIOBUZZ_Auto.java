
package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.teamcode.SharedClasses.RobotHardware.flywheel_TARGET_VELOCITY;
import static org.firstinspires.ftc.teamcode.SharedClasses.RobotHardware.flywheel_TICKS_PER_REV;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.SharedClasses.RobotHardware;

@Autonomous(name = "BIOBUZZ Auto - Servo Test", group = "Competition")
public class BIOBUZZ_Auto extends LinearOpMode {

    ///////////////////// HARDWARE /////////////////////

    private final RobotHardware robot = new RobotHardware();
    enum directions {
        FORWARD,
        BACKWARD,
        LEFT,
        RIGHT,
        CLOCKWISE,
        COUNTERCLOCKWISE
    }

    ///////////////////// ARM SETTINGS /////////////////////

    private static final double ARM_UP = 0.25;
    private static final double ARM_DOWN = 0.0;

    private static final long ARM_UP_MS = 1000;
    private static final long ARM_DOWN_MS = 2000;

    private static final int POLLEN_COUNT = 4;

    ///////////////////// TEST SETTINGS /////////////////////

    public static final double TargetTPS =
            flywheel_TARGET_VELOCITY * flywheel_TICKS_PER_REV / 60.0;

    // Minimum acceptable velocity before launching
    public static final double LAUNCHER_MIN_VELOCITY = 1200.0;
    // Keep false while testing servos.

    @Override
    public void runOpMode() throws InterruptedException {

        ///////////////////// INITIALIZE /////////////////////

        robot.init(hardwareMap);


        // Start with loading arms lowered
        robot.AL.setPosition(ARM_DOWN);
        robot.AR.setPosition(ARM_DOWN);

        // Configure for Pollen
        robot.SL.setPosition(RobotHardware.Pollen_Size);
        robot.SR.setPosition(RobotHardware.Pollen_Size);

        // Flywheel stays OFF during test
        robot.flywheel.setVelocity(0);

        telemetry.addLine("Servo Test Ready");
        telemetry.update();

        waitForStart();

        if (!opModeIsActive()) return;

        int feedCyclesCompleted = 0;

        try {

            ///////////////////// WAIT 2 SECONDS /////////////////////
            robot.flywheel.setVelocity(TargetTPS);
            sleep(2000);

            ///////////////////// TEST SERVOS /////////////////////

            for (int pollen = 1;
                 pollen <= POLLEN_COUNT && opModeIsActive();
                 pollen++) {

                // Raise AL and AR
                robot.AL.setPosition(ARM_UP);
                robot.AR.setPosition(ARM_UP);

                telemetry.addData("Pollen", pollen);
                telemetry.addLine("Arms UP");
                telemetry.update();

                sleep(ARM_UP_MS);

                if (!opModeIsActive()) break;

                // Lower AL and AR
                robot.AL.setPosition(ARM_DOWN);
                robot.AR.setPosition(ARM_DOWN);

                telemetry.addLine("Arms DOWN");
                telemetry.update();

                feedCyclesCompleted++;

                sleep(ARM_DOWN_MS);
            }

            ///////////////////// DRIVE TO LOADING ZONE /////////////////////

            Drive(directions.LEFT,1,.5);

            // Stop
            StopDrive();
            sleep(300);

            Drive(directions.BACKWARD,1,.5);

            // Stop
            StopDrive();
            sleep(300);

            Drive(directions.LEFT,3.7,.5);

            // Stop
            StopDrive();
            sleep(300);

            Drive(directions.BACKWARD,0.7,.5);

           // Stop
            StopDrive();
            sleep(300);

            telemetry.addData(
                    "Completed Feed Cycles", feedCyclesCompleted);
            telemetry.addLine("Autonomous Finished");
            telemetry.addLine("Big Q so Cute");
            telemetry.update();

        } finally {

            ///////////////////// SAFETY STOP /////////////////////

            robot.flywheel.setVelocity(0);

            robot.AL.setPosition(ARM_DOWN);
            robot.AR.setPosition(ARM_DOWN);

            // Stop
            StopDrive();
        }
    }
    private void Drive(directions direction, double time, double speed) {

        speed = Math.max(0, Math.min(1, speed));

        int FL = 1;
        int FR = 1;
        int BL = 1;
        int BR = 1;

        switch (direction) {

            case FORWARD:
                break;

            case BACKWARD:
                FL = -1; FR = -1;
                BL = -1; BR = -1;
                break;

            case LEFT:
                FL = -1; FR = 1;
                BL = 1; BR = -1;
                break;

            case RIGHT:
                FL = 1; FR = -1;
                BL = -1; BR = 1;
                break;

            case CLOCKWISE:
                FL = 1; FR = -1;
                BL = 1; BR = -1;
                break;

            case COUNTERCLOCKWISE:
                FL = -1; FR = 1;
                BL = -1; BR = 1;
                break;
        }

        // Start motors
        robot.frontLeftDrive.setPower(speed * FL);
        robot.frontRightDrive.setPower(speed * FR);
        robot.backLeftDrive.setPower(speed * BL);
        robot.backRightDrive.setPower(speed * BR);

        // Timer
        ElapsedTime timer = new ElapsedTime();
        timer.reset();

        while (opModeIsActive() && timer.seconds() < time) {
            idle();
        }

        // Stop motors after movement
        StopDrive();
    }

    // ========================================
    // STOP DRIVE
    // ========================================

    private void StopDrive() {

        robot.frontLeftDrive.setPower(0);
        robot.frontRightDrive.setPower(0);
        robot.backLeftDrive.setPower(0);
        robot.backRightDrive.setPower(0);
    }// ends Stop Drive Function
}
