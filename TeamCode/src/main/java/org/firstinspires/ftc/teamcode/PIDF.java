/*
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@TeleOp
public class PIDF extends OpMode {

    public DcMotorEx shooter;
    public double highVelocity = 1200;
    public double lowVelocity = 900;

    double curTargetVelocity = highVelocity;

    double p = 23;
    double f = 18.0020;


    double[] stepSizes = {10.0, 1.0, 0.1, 0.01, 0.001, 0.0001};

    int stepIndex = 1;

    @Override
    public void init() {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(p, 0, 0, f);
        shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);

    }

    @Override
    public void loop() {

        //get all our gamepad commands
        // set target velocity
        //update telemetry
        if (gamepad1.yWasPressed()) {
            if (curTargetVelocity == highVelocity) {
                curTargetVelocity = lowVelocity;
            } else {
                curTargetVelocity = highVelocity;
            }
        }
        if (gamepad1.bWasPressed()) {
            stepIndex = (stepIndex + 1) % stepSizes.length;
        }
        if (gamepad1.dpadLeftWasPressed()) {
            f -= stepSizes[stepIndex];
        }
        if (gamepad1.dpadRightWasPressed()) {
            f += stepSizes[stepIndex];
        }
        if (gamepad1.dpadUpWasPressed()) {
            p += stepSizes[stepIndex];
        }
        if (gamepad1.dpadDownWasPressed()) {
            p -= stepSizes[stepIndex];

        }
        //set new PIDF coefficients
        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(p, 0, 0, f);
        shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        // set velocity
        shooter.setVelocity(curTargetVelocity);

        double curVelocity = shooter.getVelocity();
        double error = curTargetVelocity - curVelocity;

        telemetry.addData("Target Velocity", curTargetVelocity);
        telemetry.addData("Current Velocity", "%.2f", curVelocity);
        telemetry.addData("Error", "%.2f", error);
        telemetry.addLine("----------------------");
        telemetry.addData("Tuning p", "%.4f (D-Pad U/D", p);
        telemetry.addData("Tuning f", "%.4f (D-Pad L/R", f);
        telemetry.addData("Step Size", "%.4f (B Button)", stepSizes[stepIndex]);


    }
}
*/
package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@Config
@TeleOp(name = "PIDF", group = "Tuning")
public class PIDF extends OpMode {

    public DcMotorEx shooter;

    // Tunable from the Dashboard (must be public static, not final)
    public static double highVelocity = 1200;
    public static double lowVelocity = 900;
    public static double p = 50;
    public static double f = 18.0020;
    public static double stepSize = 1.0; // size of each D-pad nudge

    double curTargetVelocity = highVelocity;
    boolean targetIsHigh = true;

    double[] stepSizes = {10.0, 1.0, 0.1, 0.01, 0.001, 0.0001};
    int stepIndex = 1;

    double lastP = Double.NaN, lastF = Double.NaN;

    @Override
    public void init() {
        // Send telemetry to both the Driver Station and the Dashboard
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);

        stepSize = stepSizes[stepIndex];
    }

    @Override
    public void loop() {
        // Gamepad controls
        if (gamepad1.yWasPressed()) {
            targetIsHigh = !targetIsHigh;
        }
        if (gamepad1.bWasPressed()) {
            stepIndex = (stepIndex + 1) % stepSizes.length;
            stepSize = stepSizes[stepIndex];
        }
        if (gamepad1.dpadLeftWasPressed())  f -= stepSize;
        if (gamepad1.dpadRightWasPressed()) f += stepSize;
        if (gamepad1.dpadUpWasPressed())    p += stepSize;
        if (gamepad1.dpadDownWasPressed())  p -= stepSize;

        // Re-read the (possibly Dashboard-edited) velocities every loop
        curTargetVelocity = targetIsHigh ? highVelocity : lowVelocity;

        // Only push new coefficients to the motor when they actually change
        if (p != lastP || f != lastF) {
            shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                    new PIDFCoefficients(p, 0, 0, f));
            lastP = p;
            lastF = f;
        }

        shooter.setVelocity(curTargetVelocity);

        double curVelocity = shooter.getVelocity();
        double error = curTargetVelocity - curVelocity;

        // Raw numbers (no format strings) so the Dashboard can graph them
        telemetry.addData("Target Velocity", curTargetVelocity);
        telemetry.addData("Current Velocity", curVelocity);
        telemetry.addData("Error", error);
        telemetry.addLine("----------------------");
        telemetry.addData("p (D-Pad U/D)", p);
        telemetry.addData("f (D-Pad L/R)", f);
        telemetry.addData("Step Size (B)", stepSize);
        telemetry.update(); // required with MultipleTelemetry
    }
}