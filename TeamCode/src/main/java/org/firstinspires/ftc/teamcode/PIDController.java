package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.teamcode.Constants.DriveConstants.MAX_PID_OUTPUT;

public class PIDController {
    private double kp; //proportional gain
    private double ki; //integral gain
    private double kd; //derivative gain
    private double target;
    private double integralSum;
    private double previousError;
    private double derivativeAlpha = 0.3; // 0-1: lower = smoother, higher = more responsive


    public PIDController(double initkp, double initki, double initkd) {
        kp = initkp;
        ki = initki;
        kd = initkd;
        integralSum = 0;
        previousError = 0;
    }

    public void setAngleTarget(double initTarget) {
        // Normalizes the target to [-180, 180] degrees
        target = normalizeAngle(initTarget);
    }

    public void setDistTarget(double initTarget) {
        target = initTarget;
    }

    public void reset() {
        integralSum = 0;
        previousError = 0;
    }
    public void setPID(double initkp, double initki, double initkd) {
        kp = initkp;
        ki = initki;
        kd = initkd;
    }

    public double getTarget(){
        return target;
    }

    //helper method to ensure angles are within the standard [-180, 180] range
    private double normalizeAngle(double angle) {
        double mod = angle % 360.0;
        if (mod > 180.0) {
            mod -= 360.0;
        } else if (mod <= -180.0) {
            mod += 360.0;
        }
        return mod;
    }
    public double calculateHeadingOutput(double headingError, double deltaTime) {
        headingError = normalizeAngle(headingError);
        // Integral with anti-windup (clamped so kI * integralSum stays within limit)
        integralSum += headingError * deltaTime;
        if (ki != 0) {
            double maxSum = 1 / Math.abs(ki);
            integralSum = Math.max(-maxSum, Math.min(maxSum, integralSum));
        }
        double derivative = (headingError - previousError) / deltaTime;

        double output = (kp * headingError) + (ki * integralSum) + (kd * derivative);
        output = Math.max(-MAX_PID_OUTPUT, Math.min(MAX_PID_OUTPUT, output));
        return output;
    }
}

