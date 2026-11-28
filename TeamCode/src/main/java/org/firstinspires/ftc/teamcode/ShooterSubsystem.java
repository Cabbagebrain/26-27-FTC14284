/*
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.command.SubsystemBase;

public class ShooterSubsystem extends SubsystemBase{

    private DcMotorEx shooter;
    private Servo gate;
    public ShooterSubsystem(HardwareMap hardwareMap) {
        double f =18.0020 ;
        double p = 23.652;
        shooter = hardwareMap.get(DcMotorEx.class, "shooter"); //port 3 control
        gate = hardwareMap.get(Servo.class,"servoGate"); //port 0 expansion
        shooter.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(p, 0, 0, f);
        shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
    }

    //public void runShooter(double power) {
      // shooter.setPower(power);
   // }
    public void runShooter(double velocity){
        shooter.setVelocity(velocity);
    }
    public void stopShooter(){
        shooter.setVelocity(0);
    }
    //public void stopShooter(){
        //shooter.setPower(0);
   // }

    public void openGate()
    {
        gate.setPosition(0.83);
    }

    public void closeGate()
    {
        gate.setPosition(0.28);
    }

    public DcMotorEx getShooter() {
        return shooter;
    }
}
/*
 */
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.Range;
import com.seattlesolvers.solverslib.command.SubsystemBase;

public class ShooterSubsystem extends SubsystemBase {

    private final DcMotorEx shooter;
    private final Servo gate;
    private final VoltageSensor battery;

    private static final double kV = 0.000556;   // power per tick/sec
    private static final double kP = 0.0098;       // power per tick/sec of error
    private static final double NOMINAL_VOLTAGE = 12.0;
    private static final double AT_SPEED_TOLERANCE = 50;  // ticks/sec

    private double targetVelocity = 0;
    private double currentVelocity = 0;
    private double lastPower = 0;

    public ShooterSubsystem(HardwareMap hardwareMap) {
        shooter = hardwareMap.get(DcMotorEx.class, "shooter"); //port 3 control
        gate = hardwareMap.get(Servo.class, "servoGate");      //port 0 expansion
        battery = hardwareMap.voltageSensor.iterator().next();

        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        register();  // makes the CommandScheduler call periodic()
    }

    public void runShooter(double velocity) {
        targetVelocity = velocity;
    }

    public void stopShooter() {
        targetVelocity = 0;
    }

    @Override
    public void periodic() {
        currentVelocity = shooter.getVelocity();

        if (targetVelocity <= 0) {
            lastPower = 0;
            shooter.setPower(0);
            return;
        }

        double error = targetVelocity - currentVelocity;
        double voltage = battery.getVoltage();

        lastPower = (kV * targetVelocity + kP * error) * (NOMINAL_VOLTAGE / voltage);
        lastPower = Range.clip(lastPower, 0, 1);
        shooter.setPower(lastPower);
    }

    public boolean atSpeed() {
        return targetVelocity > 0
                && Math.abs(targetVelocity - currentVelocity) < AT_SPEED_TOLERANCE;
    }

    public double getTargetVelocity() { return targetVelocity; }
    public double getVelocity() { return currentVelocity; }
    public double getPower() { return lastPower; }

    public void openGate() {
        gate.setPosition(0.83);
    }

    public void closeGate() {
        gate.setPosition(0.28);
    }

    public DcMotorEx getShooter() {
        return shooter;
    }
}