package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@Config
public class Drive {

    final Gamepad gamepad;
    final DcMotor frontLeftDrive;
    final DcMotor backLeftDrive;
    final DcMotor frontRightDrive;
    final DcMotor backRightDrive;

    private final IMU imu;
    public double angleWant;

    public static double kp;
    public static double straightTolerance;

    public Drive(Gamepad gamepad, HardwareMap hardwareMap) {
        this.gamepad = gamepad;
        this.frontLeftDrive = hardwareMap.get(DcMotor.class, "port0");
        this.backLeftDrive = hardwareMap.get(DcMotor.class, "port2");
        this.frontRightDrive = hardwareMap.get(DcMotor.class, "port1");
        this.backRightDrive = hardwareMap.get(DcMotor.class, "port3");
        this.imu = hardwareMap.get(IMU.class, "imu");
        this.frontRightDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        this.backRightDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        this.frontLeftDrive.setDirection(DcMotorSimple.Direction.FORWARD);
        this.backLeftDrive.setDirection(DcMotorSimple.Direction.FORWARD);
        RevHubOrientationOnRobot orientation = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                RevHubOrientationOnRobot.UsbFacingDirection.BACKWARD
        );
        imu.initialize(new IMU.Parameters(orientation));

        this.angleWant = 0;
    }

    public void update() {
        drive(
            -gamepad.left_stick_y,  // Note: pushing stick forward gives negative value
            gamepad.left_stick_x,
            gamepad.right_stick_x
        );
    }

    public void drive(double forward, double strafe, double turn) {

        // Combine the joystick requests for each axis-motion to determine each wheel's power.
        // Set up a variable for each drive wheel to save the power level for telemetry.
        double currentAngle = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
        double angleError = angleWant-currentAngle;
        if (Math.abs(turn)<=straightTolerance) {
            if (Math.abs(angleError)>150){
                turn = angleError*kp/360;
            }
        }else {
            angleWant=currentAngle;
        }

        TelemetryPacket p = new TelemetryPacket();
        p.put("angle want", angleWant);
        p.put("current angle", currentAngle);
        p.put("error", angleError);
        FtcDashboard.getInstance().sendTelemetryPacket(p);


        double frontLeftPower  = forward + strafe + turn;
        double frontRightPower = forward - strafe - turn;
        double backLeftPower   = forward - strafe + turn;
        double backRightPower  = forward + strafe - turn;

        // Normalize the values so no wheel power exceeds 100%
        // This ensures that the robot maintains the desired motion.
        double max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
        max = Math.max(max, Math.abs(backLeftPower));
        max = Math.max(max, Math.abs(backRightPower));


        frontLeftPower  *= 0.7;
        frontRightPower *= 0.7;
        backLeftPower   *= 0.7;
        backRightPower  *= 0.7;


        // Send calculated power to wheels
        frontLeftDrive.setPower(frontLeftPower);
        frontRightDrive.setPower(frontRightPower);
        backLeftDrive.setPower(backLeftPower);
        backRightDrive.setPower(backRightPower);
    }
}
