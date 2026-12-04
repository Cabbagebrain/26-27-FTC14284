package org.firstinspires.ftc.teamcode;

import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;

public class Shoot extends SequentialCommandGroup {
    public Shoot(ShooterSubsystem shooter, IntakeSubsystem intake) {
        addCommands(
                new InstantCommand(shooter::openGate),
                new InstantCommand(() -> intake.startLoad(.5))
        );
        addRequirements(shooter);
        addRequirements(intake);
    }

    @Override
    //must be overridden or command will not end
    public boolean isFinished() {
        return true;
    }
}
