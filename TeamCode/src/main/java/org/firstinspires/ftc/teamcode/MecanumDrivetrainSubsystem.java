package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.seattlesolvers.solverslib.command.SubsystemBase;

import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.ArrayList;
import java.util.List;

public class MecanumDrivetrainSubsystem extends SubsystemBase{

    private Follower follower;

    public MecanumDrivetrainSubsystem() {
        follower = Constants.create(hardwareMap);
    }

    public void setPower(double x, double y, double rx) {
        DrivePowers powers = ManualDrive.fieldCentric(
                x,
                y,
                rx,
                follower.pose().heading()
        );

        ManualDrive.driveOrHold(follower, powers);
        follower.update();
    }

    public void targetTrack(Limelight3A limelight)
    {
        LimelightSubsystem limelightSubsystem = new LimelightSubsystem();
        double targetX = limelightSubsystem.getTargetPose().getPosition().x;
        double targetY = limelightSubsystem.getTargetPose().getPosition().y;


        double targetHeading = Math.atan2(targetY - follower.pose().y(),
                                          targetX - follower.pose().x());

        // Wrap error to [-PI, PI] so the robot always turns the shortest direction
        double headingError = Math.atan2(
                Math.sin(targetHeading - follower.pose().heading()),
                Math.cos(targetHeading - follower.pose().heading())
        );

        // Feed error into Pedro's already-tuned heading PIDF
        // Note: headingFeedback returns a positive power when error is positive;
        // negate it if your ManualDrive expects clockwise-positive turn inputs.
        //turn = -follower.controllers.headingFeedback.calculate(headingError, 0); FIX THIS
    }

    public Pose getCurrPose()
    {
        return follower.pose();
    }

    public void periodic()
    {
        Pose pose = follower.pose();
        telemetry.addData("Robot X", pose.x());
        telemetry.addData("Robot Y", pose.y());
        telemetry.addData("Robot Heading", Math.toDegrees(pose.heading()));
    }
}