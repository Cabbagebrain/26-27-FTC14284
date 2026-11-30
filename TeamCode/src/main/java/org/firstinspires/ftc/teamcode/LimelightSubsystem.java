package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;

import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

public class LimelightSubsystem
{
    private Limelight3A limelight;
    private LLResult llResult;
    public LimelightSubsystem()
    {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
    }

    public Pose3D getTargetPose()
    {
        limelight.start();

        LLResult llResult = limelight.getLatestResult();

        if ((llResult != null) && llResult.isValid())
        {
            return llResult.getBotpose();
        }

        else return null;
    }
}
