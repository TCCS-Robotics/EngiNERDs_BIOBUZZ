package org.firstinspires.ftc.teamcode.SharedClasses;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.SharedClasses.RobotHardware;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

    @TeleOp(name = "Pinpoint Localization Test", group = "Testing")
    public class PinpointLocalizationTest extends LinearOpMode {

        @Override
        public void runOpMode() {

            RobotHardware robot = new RobotHardware();
            robot.init(hardwareMap);

            telemetry.addLine("Keep robot stationary during calibration.");
            telemetry.update();

            waitForStart();

            while (opModeIsActive()) {

                // Request fresh position data from Pinpoint
                robot.odo.update();

                telemetry.addData(
                        "Status",
                        robot.odo.getDeviceStatus()
                );

                telemetry.addData(
                        "X Position (in)",
                        "%.2f",
                        robot.odo.getPosX(DistanceUnit.INCH)
                );

                telemetry.addData(
                        "Y Position (in)",
                        "%.2f",
                        robot.odo.getPosY(DistanceUnit.INCH)
                );

                telemetry.addData(
                        "Heading (deg)",
                        "%.2f",
                        robot.odo.getHeading(AngleUnit.DEGREES)
                );

                telemetry.update();
                idle();
            }
        }
    }

