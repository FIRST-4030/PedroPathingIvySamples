package org.firstinspires.ftc.teamcode.OpModes;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.repeat;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous
public class AutonomousInterruptUsingOpMode extends OpMode {

    private Follower follower;
    private boolean startNewPath=false;

    private final PoseFactory poseFactory = PoseFactory.degrees(); // add this

    private final Pose start = poseFactory.of(9, 9, 90);

    private final Pose point1 = poseFactory.of(9, 30, 0);
    private final Pose point2 = poseFactory.of(50, 30, -90);
    private final Pose point3 = poseFactory.of(50, 9, 180);

    public Path path1() { return line(start, point1).linear(start, point1); }

    public Path path2() {
        return line(point1, point2).linear(point1, point2);
    }

    public Path path3() {
        return line(point2, point3).linear(point2, point3);
    }

    public Path path4() {
        return line(point3, start).linear(point3, start);
    }

    @Override
    public void init()
    {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
    }

    @Override
    public void init_loop()
    {
        telemetry.addLine("Select X to abort.");
        telemetry.update();
    }

    @Override
    public void start()
    {
        sequential( doForever() ).schedule();
    }

    @Override
    public void loop()
    {
        handleInput();

        follower.update();
        Scheduler.execute();

        if (startNewPath) {
            schedule(goHome());
            startNewPath = false;
        }
    }

    public Command goHome()
    {
        Pose currentPose = follower.closestPose();

        return follow(follower,line(currentPose, start).linear(currentPose, start));
    }

    /**
     * In an OpMode you cannot use the Ivy command 'loop'
     */
    public Command doForever()
    {
        return repeat(oneLoop(),1000);
    }

    private Command oneLoop()
    {
        handleInput();

        return sequential(
            follow(follower, path1()),
            follow(follower, path2()),
            follow(follower, path3()),
            follow(follower, path4())
        );
    }

    private void handleInput() {
        if (gamepad1.xWasReleased()) {
            Scheduler.cancel(doForever());
            startNewPath = true;
        }
    }
}