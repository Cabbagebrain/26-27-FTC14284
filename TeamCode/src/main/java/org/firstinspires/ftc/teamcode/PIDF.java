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
