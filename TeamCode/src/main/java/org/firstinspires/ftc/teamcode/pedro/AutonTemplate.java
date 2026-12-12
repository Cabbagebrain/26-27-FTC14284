package org.firstinspires.ftc.teamcode.pedro;

import static com.pedropathing.api.Paths.line;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static com.pedropathing.ivy.pedro.PedroCommands.hold;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.ShooterSubsystem;

public class AutonTemplate extends OpMode {
    private Follower follower;
    private final PoseFactory p = PoseFactory.degrees();
    private ShooterSubsystem shooter;
    private IntakeSubsystem intake;
    private Pose start = p.of(0,0,0);
    private Pose end = p.of(0,0,0);

    private Command fire() {
        return sequential(
                //instant(() -> shooter.runShooter(1180)),
                instant(() -> shooter.setPower(.78)),
                instant(() -> intake.runFeedIntake(.7)),
                instant(() -> intake.startLoad(.4)),
                waitMs(2000),
                instant(() -> shooter.openGate()),
                waitMs(2000),
                instant(() -> shooter.stopShooter()),
                instant(() -> shooter.closeGate()),
                instant(() -> intake.stopFeedIntake()),
                instant(() -> intake.stopLoad())
        );
    }

    private Path path1() {
        return line(start, end).linear(start,end);
    }

    @Override
    public void init() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        intake = new IntakeSubsystem(hardwareMap);
        shooter = new ShooterSubsystem(hardwareMap);
    }
    @Override
    public void start() {
        schedule(
                sequential(
                    follow(follower, path1())
                )
        );
    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();
        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.update();
    }
}
