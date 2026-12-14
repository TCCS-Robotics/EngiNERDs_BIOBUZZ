package org.firstinspires.ftc.teamcode.SharedClasses;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class RobotHardware {
    //DcMotorEx has extended capabilities like velocity control

    //Drive Motors     Format  - public DcMotor name; or public DcMotorEx name;
    public DcMotor frontLeftDrive;
    public DcMotor frontRightDrive;
    public DcMotor backLeftDrive;
    public DcMotor backRightDrive;

    public DcMotor Swerve;


    //Mechanism Motors
    public DcMotor intake;
    public DcMotor turret; // Turret rotation motor
    public DcMotorEx flywheel; // Motor for FLYWHEEL - Needs to be DcMotorEX to use Velocity Feature of encoders

    //Servos -  Format  - public Servo name; - or public CRServo name; -
    public Servo AL;
    public Servo AR;
    public Servo SL;
    public Servo SR;
    public Servo Swervo;



    //Sensors   FORMAT public Sensor Type name;
    public GoBildaPinpointDriver odo;  //Pinpoint for Field Centric & Odometry
    public Limelight3A limelight;  //Camera for April Tag Detection
    public RevColorSensorV3 colorSensor;


    ///////////////////     STATIC VARIABLES     ///////////////////////
    // goBILDA 1:1 motor Encoder Resolution at Output Shaft
    public static final double flywheel_TICKS_PER_REV = 28.0;
    public static final int flywheel_TARGET_VELOCITY = 2600;
    public static final int LAUNCHER_MIN_VELOCITY = 1200;


    //Position for Servos for Pollen and Nectar
    public static final double Nectar_Size = 0.44;
    public static final double Pollen_Size = 0.27;

    //Position for Servos for Lifting Arm
    public static final double ARM_UP = 0.25;
    public static final double ARM_DOWN = 0.0;



    //////////////////////////    INITIALIZE ALL HARDWARE    /////////////////////////////
    public void init(HardwareMap hardwareMap) {
        Swerve = hardwareMap.get(DcMotor.class,"Swerve");
        /*
        // Drive Motors
        frontLeftDrive = hardwareMap.get(DcMotor.class, "motorFL");
        frontRightDrive = hardwareMap.get(DcMotor.class, "motorFR");
        backLeftDrive = hardwareMap.get(DcMotor.class, "motorBL");
        backRightDrive = hardwareMap.get(DcMotor.class, "motorBR");
        Swerve = hardwareMap.get(DcMotor.class,"Swerve");


        // Mechanism Motors
        intake = hardwareMap.get(DcMotor.class, "intake");
        turret = hardwareMap.get(DcMotor.class, "turret");
        flywheel = hardwareMap.get(DcMotorEx.class,"flywheel");

        // Servos
        AL = hardwareMap.get(Servo.class,"AL");
        AR = hardwareMap.get(Servo.class,"AR");
        SL = hardwareMap.get(Servo.class,"SL");
        SR = hardwareMap.get(Servo.class,"SR");
        */Swervo = hardwareMap.get(Servo.class,"Swervo");


        /*
        // Sensors
        odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        colorSensor = hardwareMap.get(RevColorSensorV3.class, "colorSensor");

        //Odo Configuration
        // Pinpoint odometry pod offsets
        odo.setOffsets(48.6,76.5, DistanceUnit.MM);


        // Motor Directions
        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);

        frontRightDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.FORWARD);

        Swerve.setDirection(DcMotor.Direction.FORWARD);

        // Brake Mode
        frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Swerve.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);


        // Servo Configuration
        //Directions
        AL.setDirection(Servo.Direction.REVERSE);
        AR.setDirection(Servo.Direction.FORWARD);
        SL.setDirection(Servo.Direction.FORWARD);
        SR.setDirection(Servo.Direction.REVERSE);
        Swervo.setDirection(Servo.Direction.FORWARD);

        //Starting position
        AL.setPosition(ARM_DOWN); // FTC servo positions must be 0.0 to 1.0; verify desired start
        AR.setPosition(ARM_DOWN); // Verify desired start position
        SL.setPosition(Pollen_Size);  //Variables are up in static Variables
        SR.setPosition(Pollen_Size);  //Variables are up in static Variables


        // Turret: start stopped, brake when power is released.
        // Encoder position is not reset here; add calibrated limits before full-speed use.
        turret.setDirection(DcMotor.Direction.REVERSE);
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        turret.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turret.setPower(0);

        // flywheel Configuration
        flywheel.setDirection(DcMotor.Direction.FORWARD);


        //Set Brake Behavior - This allows the flywheel to gradually slow down instead of immediately breaking
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Encoder mode lets the motor controller regulate requested velocity.
        /////  NEEDED TO USE VELOCITY FEEDBACK /////
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(40, 0, 0, 12.5));

        // Sets the flywheel Starting Velocity to 0 so it starts stopped.
        flywheel.setVelocity(0);




        // Reset Odometry
        odo.resetPosAndIMU();
    */
    }//Closes Initialization


}// Closes Public Class
