package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.Range;

import static org.firstinspires.ftc.teamcode.Constants.DriveConstants.HEADING_KD;
import static org.firstinspires.ftc.teamcode.Constants.DriveConstants.HEADING_KI;
import static org.firstinspires.ftc.teamcode.Constants.DriveConstants.HEADING_KP;
import static org.firstinspires.ftc.teamcode.Constants.AprilConstants.DESIRED_TX;
import static org.firstinspires.ftc.teamcode.Constants.DriveConstants.MAX_PID_OUTPUT;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

public class AprilTag {
    private MecanumDrivetrainSubsystem drivetrain;
    private IMU imu;
    private PIDController headingPID;
    public AprilTag(MecanumDrivetrainSubsystem drive, IMU eyeMYou) {
        drivetrain = drive;
        imu = eyeMYou;
        headingPID = new PIDController(HEADING_KP, HEADING_KI, HEADING_KD);
    }
    public void faceTag(LLResult result, double deltaTime) {
        double error = DESIRED_TX - result.getTx();
        if(result == null || Math.abs(error) < MAX_PID_OUTPUT) {
            drivetrain.setPower(imu, 0, 0, 0);
            headingPID.reset();
            return;
        } else {
            double rx = headingPID.calculateHeadingOutput(error, deltaTime);
            rx = Range.clip(rx,-0.3, 0.3);
            drivetrain.setPower(imu, 0, 0, rx);
        }
    }

    public void resetPID() {
        headingPID.reset();
    }
    private double getHeadingDegrees(IMU imu) {
        YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
        return orientation.getYaw(AngleUnit.DEGREES);
    }
}
