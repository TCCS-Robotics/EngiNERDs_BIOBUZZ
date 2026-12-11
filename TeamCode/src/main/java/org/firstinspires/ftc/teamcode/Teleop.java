package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.teamcode.SharedClasses.RobotHardware.ARM_DOWN;
import static org.firstinspires.ftc.teamcode.SharedClasses.RobotHardware.ARM_UP;
import static org.firstinspires.ftc.teamcode.SharedClasses.RobotHardware.Nectar_Size;
import static org.firstinspires.ftc.teamcode.SharedClasses.RobotHardware.Pollen_Size;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.SharedClasses.AprilTagTargeting_Turret;
import org.firstinspires.ftc.teamcode.SharedClasses.MecanumDrive_Smooth;
import org.firstinspires.ftc.teamcode.SharedClasses.RobotHardware;

@TeleOp(name = "TeleOp", group = "Robot")
//@Disabled
public class Teleop extends OpMode {
    //Import Hardware Class & Mecanum Drive Class
    RobotHardware robot = new RobotHardware();
    MecanumDrive_Smooth drive;
    private AprilTagTargeting_Turret targeting;
    private AprilTagTargeting_Turret.Alliance alliance = AprilTagTargeting_Turret.Alliance.RED; // Default if no selection is made
    private AprilTagTargeting_Turret.AimMode aimMode = AprilTagTargeting_Turret.AimMode.CLUSTER_CENTER;

    private boolean previousY = false;

    //Variables
    private boolean previousResetButton = false;

    ///////////////// COLOR SENSOR & SERVO VARIABLES /////////////////

// Tracks Y button so one press = one scan
    private boolean previousColorY = false;

    // Last detected color
    private String detectedColor = "NONE";

    // Minimum combined RGB reading
    private static final int MIN_COLOR_TOTAL = 30;

    // Separate timer for AR and AL
    private final ElapsedTime arAlTimer = new ElapsedTime();

    // Whether AR and AL are waiting to move
    private boolean arAlWaiting = false;

    // Target positions for AR and AL
    private double targetAR = 0.5;
    private double targetAL = 0.5;

    // Delay before AR and AL move
    private static final double AR_AL_DELAY = 0.5;
    /////////////////////     VARIABLES for Velocity Stepper     /////////////////////
    // These variables live OUTSIDE loop() so their values survive each loop.

    // START OF Velocity Toggling and Adjustment Variables
    private static final double RPM_STEP = 25.0; // RPM changed per D-pad press
    private static final double MAX_RPM = 6000.0; // Adjustable upper safety limit
    private static final double READY_TOLERANCE = 0.05; // Within 5% of target

    // These values must persist between loop() calls; local loop variables reset
    // on every iteration and would not remember the selected speed or ON/OFF state.
    private double targetRPM = 2650.0; //Starting Target RPM

    // Remember the PREVIOUS button state to detect a NEW press (rising edge).
    private boolean previousUp = false; //Checks to see if D Pad UP Button is still held or was released and then pressed again
    private boolean previousDown = false; //Checks to see if D Pad Down Button is still held or was released and then pressed again

    /////////////////////     VARIABLES for Toggle Button    /////////////////////
    // These variables live OUTSIDE loop() so their values survive each loop.

    private boolean flywheelOn = false; //Starting flywheel State is Off
    // Remember the PREVIOUS button state to detect a NEW press (rising edge).
    private boolean previousA = false; //Checks to see if A button is still held or was released and then pressed again
    // END OF Velocity Toggling and Adjustment Variables

    private boolean robotRelativeMode = false;
    private boolean previousLeftBumper = false;

    @Override
    //////////////////////// Initialization //////////////////////////////
    public void init() {
        //Initialize Hardware and Mecanum Drive Classes
        robot.init(hardwareMap);
        drive = new MecanumDrive_Smooth(robot);
        targeting = new AprilTagTargeting_Turret(robot.limelight);
        robot.limelight.pipelineSwitch(0); // AprilTag pipeline; verify pipeline number.


    }

    // Called repeatedly while the Driver Hub shows INIT, before PLAY.
    @Override
    public void init_loop() {
        if (gamepad2.dpad_left) {
            alliance = AprilTagTargeting_Turret.Alliance.RED;
        } else if (gamepad2.dpad_right) {
            alliance = AprilTagTargeting_Turret.Alliance.BLUE;
        }

        telemetry.addLine("=== SELECT ALLIANCE BEFORE PLAY ===");
        telemetry.addLine("Gamepad 2: D-pad LEFT = RED");
        telemetry.addLine("Gamepad 2: D-pad RIGHT = BLUE");
        telemetry.addData("SELECTED ALLIANCE", alliance);
        telemetry.addLine("Press PLAY to lock this selection for the match.");
        telemetry.addLine("Default is RED if no selection is made.");
        telemetry.update();
    }

    @Override
    public void start() {
        robot.limelight.start();
    }

    @Override
    /////////////// TeleOp Loop ////////////////////////////////////
    public void loop() {

        // Update Pinpoint
        robot.odo.update();

/////////////////////////////////   INTAKE   /////////////////////////////////////////////
        if (gamepad2.right_trigger > 0 && gamepad1.left_trigger == 0) {
            robot.intake.setPower(1);
        }
        else if (gamepad2.left_trigger > 0 && gamepad1.right_trigger == 0) {
            robot.intake.setPower(-1);
        }
        else {
            robot.intake.setPower(0);
        }
        // Servos to Lift and Lower Arm to move elemnts into Flywheel
        if (gamepad2.x && !gamepad2.left_bumper) {      // Lowered Position
            robot.AL.setPosition(ARM_DOWN);
            robot.AR.setPosition(ARM_DOWN);
        }
        /*if (gamepad2.y) {  // Raised Position
            robot.AL.setPosition(ARM_UP);
            robot.AR.setPosition(ARM_UP);
        }*/
/////////////////////////////////////////////////////////////////////////////////////
//////////////////             Turret & Slider                      /////////////////////
///////////////////////////////////////////////////////////////////////////////////
        // Alliance was chosen during INIT and stays locked throughout TeleOp.

        // Hold left bumper to access aim-mode selection without changing arm position.
        if (gamepad2.left_bumper && gamepad2.x) {
            aimMode = AprilTagTargeting_Turret.AimMode.CLUSTER_CENTER;
        }
        if (gamepad2.left_bumper && gamepad2.b) {
            aimMode = AprilTagTargeting_Turret.AimMode.SCORING_OPENING;
        }

        // Limelight is assumed to be mounted on and rotate with the turret.
        // Calculate every loop, but move only while operator holds right bumper.
        AprilTagTargeting_Turret.AimResult aim = targeting.calculate(alliance, aimMode);
        double turretPower = gamepad2.right_bumper && aim.valid ? aim.motorPower : 0.0;
        robot.turret.setPower(turretPower);

        //Slider use gamepad 2 left Stick
        if (gamepad2.dpad_right) {
            robot.SR.setPosition(Nectar_Size);
            robot.SL.setPosition(Nectar_Size);
        }
        if (gamepad2.dpad_left){
            robot.SR.setPosition(Pollen_Size);
            robot.SL.setPosition(Pollen_Size);
        }


/////////////////////////////////////////////////////////////////////////////////////
//////////////////              Flywheel                       /////////////////////
///////////////////////////////////////////////////////////////////////////////////

        /////////////////////////////////////////////////////////////////////////////
        ///           Velocity Increase/Decrease using Dpad Up and Down          ///
        ////////////////////////////////////////////////////////////////////////////
        // Check TWO conditions:
        // 1. gamepad2.dpad_up/down is TRUE (the button is being pressed).
        // 2. !previousUp/Down is TRUE (the button was NOT pressed last loop).

        //The ! operator reverses a boolean value.

        // Increase target RPM when D-pad UP is newly pressed. (not held down - rising edge)
        if (gamepad2.dpad_up && !previousUp) {
            targetRPM = Math.min(MAX_RPM, targetRPM + RPM_STEP);
        }

        // Decrease target RPM when D-pad DOWN is newly pressed. (not held down - rising edge)
        if (gamepad2.dpad_down && !previousDown) {
            targetRPM = Math.max(0, targetRPM - RPM_STEP);
        }

        // Save button states for the next loop.
        previousUp = gamepad2.dpad_up;
        previousDown = gamepad2.dpad_down;

        // Convert target RPM into encoder ticks per second.
        // FTC setVelocity() uses ticks per second, not RPM.
        //FORMULA:  TPS = RPM * TICKS_PER_REV / 60
        //We multiply by ticks per revolution to convert revolutions into encoder ticks. We divide by 60 because there are 60 seconds in one minute.
        double targetTPS = targetRPM * RobotHardware.flywheel_TICKS_PER_REV / 60.0;
        /////////////////////////////////////////////////////////////////////////////
        ///                Toggle Flywheel on and Off using A button             ///
        ////////////////////////////////////////////////////////////////////////////

        // Toggle flywheel ON or OFF with each new A button press. (not held down - rising edge)
        //The ! operator reverses a boolean value.
        if (gamepad2.a && !previousA) {
            flywheelOn = !flywheelOn;
        }

        // Save A button state for the next loop
        previousA = gamepad2.a;

        // Determine the commanded RPM based on ON/OFF state.
        // If ON, use targetRPM. If OFF, use zero.
        double commandedRPM = flywheelOn ? targetRPM : 0.0; //
        robot.flywheel.setVelocity(flywheelOn ? targetTPS : 0.0); //reads as If flywheel on

        /////////////////////////////////////////////////////////////////////////////
        ///                   FLYWHEEL ENCODER FEEDBACK                          ///
        ////////////////////////////////////////////////////////////////////////////
        // Read actual motor speed in encoder ticks per second.
        double actualTPS = robot.flywheel.getVelocity();
        // Convert actual motor speed to RPM.
        double actualRPM = actualTPS * 60.0 / RobotHardware.flywheel_TICKS_PER_REV;
        // Calculate difference between commanded and actual RPM.
        double errorRPM = commandedRPM - actualRPM;
        // Check whether flywheel is within the allowed speed range. If it is it's "Ready"
        boolean ready = flywheelOn && commandedRPM > 0
                && Math.abs(errorRPM) <= commandedRPM * READY_TOLERANCE;



///////////////// COLOR SENSOR & SERVO CONTROL /////////////////

// Check Gamepad 2 Y
        boolean colorYPressed = gamepad2.y;

// Only scan once per Y button press
        if (colorYPressed && !previousColorY) {

            // Read REV Color Sensor V3
            int red = robot.colorSensor.red();
            int green = robot.colorSensor.green();
            int blue = robot.colorSensor.blue();

            int total = red + green + blue;

            // Default to NECTAR if color is UNKNOWN
            double selectedPosition = robot.Pollen_Size;

            // Identify color
            if (total < MIN_COLOR_TOTAL) {

                detectedColor = "UNKNOWN";

            } else if (red > blue * 1.5 &&
                    green > blue * 1.5 &&
                    green > red * 0.45) {

                // YELLOW = POLLEN
                detectedColor = "YELLOW";

            } else if (red > green * 1.4 &&
                    red > blue * 1.5) {

                // RED = NECTAR
                detectedColor = "RED";
                selectedPosition = robot.Nectar_Size;

            } else if (blue > red * 1.3 &&
                    blue > green * 1.2) {

                // BLUE = NECTAR
                detectedColor = "BLUE";
                selectedPosition = robot.Nectar_Size;

            } else {

                // UNKNOWN = POLLEN
                detectedColor = "UNKNOWN";
            }

            // Move SR and SL immediately to the correct size
            robot.SR.setPosition(selectedPosition);
            robot.SL.setPosition(selectedPosition);

            // Schedule AR and AL to move after 0.5 seconds
            // Set target positions for AR and AL
            targetAR = ARM_UP;
            targetAL = ARM_UP;

// Start the 0.5-second delay
            arAlWaiting = true;
            arAlTimer.reset();

        } // CLOSES the Y button if statement

// Save button state
        previousColorY = colorYPressed;

///////////////// DELAYED AR AND AL MOVEMENT /////////////////

// Runs every loop, but moves only after 0.5 seconds
        if (arAlWaiting && arAlTimer.seconds() >= AR_AL_DELAY) {

            robot.AR.setPosition(targetAR);
            robot.AL.setPosition(targetAL);

            // Stop waiting after movement
            arAlWaiting = false;
        }



/////////////////////////////////////////////////////////////////////////////////////
////////////////////////    Drive Code - Game Pad 1       //////////////////////////
/////////////////////////////////////////////////////////////////////////////////////
        // Back = Reset Position
        if (gamepad1.back && !previousResetButton) {
            robot.odo.resetPosAndIMU();
        }
        previousResetButton = gamepad1.back;


        // Read gamepad 1
        double forward = -gamepad1.left_stick_y;
        double right = gamepad1.left_stick_x;
        double rotate = gamepad1.right_stick_x;

        // Slow mode while holding right trigger
        if (gamepad1.right_trigger > 0) {
            drive.setMaxSpeed(0.5);
        } else {
            drive.setMaxSpeed(1.0);
        }

        // Toggle driving mode when left bumper is pressed
        boolean currentLeftBumper = gamepad1.left_bumper;

// Only toggle once per button press
        if (currentLeftBumper && !previousLeftBumper) {
            robotRelativeMode = !robotRelativeMode;
        }

// Remember bumper state for next loop
        previousLeftBumper = currentLeftBumper;

// Drive using selected mode
        if (robotRelativeMode) {
            drive.driveRobotRelative(forward, right, rotate);
        } else {
            drive.driveFieldRelative(forward, right, rotate);
        }

////////////////////////    TELEMETRY        //////////////////////////


        ///////////////// COLOR SENSOR TELEMETRY /////////////////

        telemetry.addData("Detected Color", detectedColor);
        telemetry.addData("Red", robot.colorSensor.red());
        telemetry.addData("Green", robot.colorSensor.green());
        telemetry.addData("Blue", robot.colorSensor.blue());
        telemetry.addData("SR Position", robot.SR.getPosition());
        telemetry.addData("SL Position", robot.SL.getPosition());
        telemetry.addData("AR Target", targetAR);
        telemetry.addData("AL Target", targetAL);
        telemetry.addData("AR/AL Waiting", arAlWaiting);
        telemetry.addData("AR/AL Timer", "%.2f", arAlTimer.seconds());
        telemetry.addData("Hive alliance", alliance);
        telemetry.addData("Turret aim mode", aimMode);
        telemetry.addData("Turret aim status", aim.status);
        telemetry.addData("Cluster first tag ID", aim.firstTagId);
        telemetry.addData("Cluster tags visible", aim.count);
        telemetry.addData("Turret error (deg)", "%.2f", aim.errorDeg);
        telemetry.addData("Turret power", "%.2f", turretPower);
        telemetry.addData("Flywheel ready", ready);
        telemetry.addData("Heading",robot.odo.getHeading(AngleUnit.RADIANS));
        telemetry.addData("Motor", flywheelOn ? "ON" : "OFF");
        telemetry.addData("Selected RPM", "%.0f", targetRPM);
        telemetry.addData("Commanded RPM", "%.0f", commandedRPM);
        telemetry.addData("Actual RPM", "%.0f", actualRPM);
        telemetry.addLine("Gamepad 2: A toggles Flywheel on/off");
        telemetry.addLine("Gamepad 2: D-pad Up/Down changes RPM");
        telemetry.addLine("Hive alliance locked at PLAY (selected during INIT)");
        telemetry.addLine("Gamepad 2: LB+X center, LB+B scoring opening");
        telemetry.addLine("Gamepad 2: Hold RB to aim turret");
        telemetry.addLine("Game Pad 1: Press Back to reset Yaw");
        telemetry.addLine("Game Pad 1: Hold Left Bumper for Robot Centric");
        telemetry.addLine("Game Pad 1: Hold Right Trigger for Slow Mode");
        telemetry.update();


    }//Closes TeleOp Loop

    @Override
    public void stop() {
        robot.turret.setPower(0);
        robot.intake.setPower(0);
        robot.flywheel.setVelocity(0);
        drive.stop();
        robot.limelight.stop();
    }

////////////////////////////////// ENTER FUNCTIONS HERE//////////////////////////////////////



}//Closes Op Mode
