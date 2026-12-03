
package org.firstinspires.ftc.teamcode;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.seattlesolvers.solverslib.command.CommandBase;

public class AimCommand extends CommandBase {

    private final Follower follower;
    private final LimelightSubsystem limelight;

    private Pose endPose;

    private static final double HEADING_TOLERANCE =
            Math.toRadians(1.5);

    public AimCommand(
            Follower follower,
            LimelightSubsystem limelight
    ) {
        this.follower = follower;
        this.limelight = limelight;

        addRequirements();
    }

    @Override
    public void initialize() {

        Pose startPose = follower.pose();

        // Limelight TX is in degrees.
        double tx = limelight.getTargetPose();

        // Convert TX to radians.
        double txRadians = Math.toRadians(tx);

        // Calculate the target heading.
        double targetHeading =
                startPose.heading() - txRadians;

        endPose = new Pose(
                startPose.x(),
                startPose.y(),
                targetHeading
        );

        // Rotate toward the target while holding position.
        follower.hold(endPose);
    }

    @Override
    public void execute() {
        follower.update();
    }

    @Override
    public boolean isFinished() {

        double currentHeading =
                follower.pose().heading();

        double headingError = Math.atan2(
                Math.sin(endPose.heading() - currentHeading),
                Math.cos(endPose.heading() - currentHeading)
        );

        return Math.abs(headingError) < HEADING_TOLERANCE;
    }

    @Override
    public void end(boolean interrupted) {
        follower.stop();
    }
}
