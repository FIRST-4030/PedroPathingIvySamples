package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.infinite;

import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Chassis;
import org.firstinspires.ftc.teamcode.ControlHub;
import org.firstinspires.ftc.teamcode.Limelight;
import org.firstinspires.ftc.teamcode.Poses;

@TeleOp(name="TeleOpBasic")
public class TeleOpBasic extends OpMode
{
    public ControlHub controlHub;
    public IMU imu;
    public Limelight limelight;
    public Chassis chassis;
    public Follower follower;
    DcMotor shooter;

    private final ElapsedTime runtime = new ElapsedTime();
    double shootSpeed = .2;

    @Override
    public void init() {
        Scheduler.reset();

        controlHub = new ControlHub(hardwareMap);
        imu = hardwareMap.get(IMU.class, "imu");
        limelight = new Limelight(hardwareMap);
        chassis = new Chassis(hardwareMap, controlHub);
        follower = controlHub.createRobotSpecificFollower();

        shooter = hardwareMap.get(DcMotor.class, "shooter");

        schedule( infinite(follower::update));
    }

    @Override
    public void init_loop() {
        controlHub.processBotIdentificationTelemetry(telemetry);
        Scheduler.execute();
    }

    @Override
    public void start() {
        follower.setPose(Poses.start);
        runtime.reset();
    }

    @Override
    public void loop() {
        arcadeDrive(gamepad1);
        handleInput();
        Scheduler.execute();
    }

    private void arcadeDrive(Gamepad gamepad) {
        ManualDrive.driveOrHold(follower,
                -gamepad.left_stick_y, -gamepad.left_stick_x, -gamepad.right_stick_x);
    }

    private void handleInput() {
        if (gamepad1.left_trigger_pressed) {
            shooter.setPower(shootSpeed);
        }
        else if (gamepad1.leftBumperWasPressed()) {
            shooter.setPower(0);
        }
        else if (gamepad1.right_trigger_pressed) {
            shooter.setPower(-shootSpeed);
        }
        else if (gamepad1.rightBumperWasPressed()) {
            shooter.setPower(0);
        }
    }
}