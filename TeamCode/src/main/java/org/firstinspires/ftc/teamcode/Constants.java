package org.firstinspires.ftc.teamcode;

public class Constants {
    //TODO Determine PID & april constants
    public static class DriveConstants{
        //PID TUNING CONSTANTS
        public static final double HEADING_KP = 0.0107;
        public static final double HEADING_KI = 0.0014;
        public static final double HEADING_KD = 0.0019;

        //anti-windup: max output [0.0, 1.0]
        public static final double MAX_PID_OUTPUT = 1.0;

    }
    public static class AprilConstants {
        public static final double DESIRED_TA = 0;
        public static final double DESIRED_TX = 0;
    }
}
