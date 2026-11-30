/*package org.firstinspires.ftc.teamcode;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.gamepad1;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.Range;
@TeleOp
public class newPIDF extends OpMode {



        private DcMotorEx shooter;
        private VoltageSensor battery;

        private double highVelocity = 1200;   // ticks/sec
        private double lowVelocity = 900;
        private double curTargetVelocity = highVelocity;

        private double kV = 0.000556;          // power per tick/sec
        private double kP = 0.01;

        // Smaller steps than the built-in PIDF version, since kV/kP are tiny numbers
        private final double[] stepSizes = {0.001, 0.0001, 0.00001, 0.000001};
        private int stepIndex = 1;

        private boolean spinning = false;

        @Override
        public void init() {
            shooter = hardwareMap.get(DcMotorEx.class, "shooter");
            shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            shooter.setDirection(DcMotorSimple.Direction.REVERSE);
            shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            battery = hardwareMap.voltageSensor.iterator().next();

            telemetry.setMsTransmissionInterval(50);
            telemetry.addLine("Init complete");
        }

        @Override
        public void loop() {
            // ----- Gamepad commands -----
            if (gamepad1.yWasPressed()) {
                curTargetVelocity = (curTargetVelocity == highVelocity) ? lowVelocity : highVelocity;
            }
            if (gamepad1.aWasPressed()) {
                spinning = !spinning;
            }
            if (gamepad1.bWasPressed()) {
                stepIndex = (stepIndex + 1) % stepSizes.length;
            }
            if (gamepad1.dpadLeftWasPressed())  kV -= stepSizes[stepIndex];
            if (gamepad1.dpadRightWasPressed()) kV += stepSizes[stepIndex];
            if (gamepad1.dpadUpWasPressed())    kP += stepSizes[stepIndex];
            if (gamepad1.dpadDownWasPressed())  kP -= stepSizes[stepIndex];

            kV = Math.max(0, kV);
            kP = Math.max(0, kP);

            // ----- Control: feedforward + P, scaled for battery voltage -----
            double voltage = battery.getVoltage();
            double curVelocity = shooter.getVelocity();
            double error = curTargetVelocity - curVelocity;

            double power = 0;
            if (spinning) {
                power = (kV * curTargetVelocity + kP * error) * (12.0 / voltage);
            }
            shooter.setPower(Range.clip(power, 0, 1));

            // ----- Telemetry -----
            telemetry.addData("Running", spinning ? "YES (A to stop)" : "NO (A to start)");
            telemetry.addData("Target Velocity", curTargetVelocity);
            telemetry.addData("Current Velocity", "%.2f", curVelocity);
            telemetry.addData("Error", "%.2f", error);
            telemetry.addData("Power", "%.3f", power);
            telemetry.addData("Voltage", "%.2f", voltage);
            telemetry.addLine("----------------------");
            telemetry.addData("Tuning kP", "%.6f (D-Pad U/D)", kP);
            telemetry.addData("Tuning kV", "%.6f (D-Pad L/R)", kV);
            telemetry.addData("Step Size", "%.6f (B Button)", stepSizes[stepIndex]);
            telemetry.addLine("Y = switch high/low target");
        }
    }
*/
/*
package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.Range;

@Config
@TeleOp(name = "newPIDF", group = "Tuning")
public class newPIDF extends OpMode {

    private DcMotorEx shooter;
    private VoltageSensor battery;

    // Tunable from the Dashboard (public static, not final)
    public static double highVelocity = 1180;   // ticks/sec
    public static double lowVelocity = 900;
    public static double kV = 0.0006;    //0.000556     // power per tick/sec
    public static double kP = 0.009;         //0.01
    public static double stepSize = 0.0001;     // size of each D-pad nudge

    private final double[] stepSizes = {0.001, 0.0001, 0.00001, 0.000001};
    private int stepIndex = 1;

    private boolean targetIsHigh = true;
    private boolean spinning = false;

    @Override
    public void init() {
        // Send telemetry to both the Driver Station and the Dashboard
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        shooter = hardwareMap.get(DcMotorEx.class, "shooter");
        shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        battery = hardwareMap.voltageSensor.iterator().next();

        stepSize = stepSizes[stepIndex];

        telemetry.setMsTransmissionInterval(50);
        telemetry.addLine("Init complete");
        telemetry.update();
    }

    @Override
    public void loop() {
        // ----- Gamepad commands -----
        if (gamepad1.yWasPressed()) {
            targetIsHigh = !targetIsHigh;
        }
        if (gamepad1.aWasPressed()) {
            spinning = !spinning;
        }
        if (gamepad1.bWasPressed()) {
            stepIndex = (stepIndex + 1) % stepSizes.length;
            stepSize = stepSizes[stepIndex];
        }
        if (gamepad1.dpadLeftWasPressed())  kV -= stepSize;
        if (gamepad1.dpadRightWasPressed()) kV += stepSize;
        if (gamepad1.dpadUpWasPressed())    kP += stepSize;
        if (gamepad1.dpadDownWasPressed())  kP -= stepSize;

        kV = Math.max(0, kV);
        kP = Math.max(0, kP);

        // Re-read the (possibly Dashboard-edited) velocities every loop
        double curTargetVelocity = targetIsHigh ? highVelocity : lowVelocity;

        // ----- Control: feedforward + P, scaled for battery voltage -----
        double voltage = Math.max(battery.getVoltage(), 1.0); // avoid divide-by-zero
        double curVelocity = shooter.getVelocity();
        double error = curTargetVelocity - curVelocity;

        double power = 0;
        if (spinning) {
            power = (kV * curTargetVelocity + kP * error) * (12.0 / voltage);
        }
        shooter.setPower(Range.clip(power, 0, 1));

        // ----- Telemetry (raw numbers so the Dashboard can graph them) -----
        telemetry.addData("Running", spinning ? "YES (A to stop)" : "NO (A to start)");
        telemetry.addData("Target Velocity", curTargetVelocity);
        telemetry.addData("Current Velocity", curVelocity);
        telemetry.addData("Error", error);
        telemetry.addData("Power", power);
        telemetry.addData("Voltage", voltage);
        telemetry.addLine("----------------------");
        telemetry.addData("kP (D-Pad U/D)", kP);
        telemetry.addData("kV (D-Pad L/R)", kV);
        telemetry.addData("Step Size (B)", stepSize);
        telemetry.addLine("Y = switch high/low target");
        telemetry.update(); // required with MultipleTelemetry
    }

    @Override
    public void stop() {
        shooter.setPower(0);
    }
}
TELL US WHEN YOU DO THINGS OR AT LEAST MAKE THEM NOT THROW COMPILER ERRORS
*/