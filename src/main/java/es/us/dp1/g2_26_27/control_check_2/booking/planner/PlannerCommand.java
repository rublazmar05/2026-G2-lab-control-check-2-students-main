package es.us.dp1.g2_26_27.control_check_2.booking.planner;

import org.jpatterns.gof.CommandPattern;

@CommandPattern.Command
public interface PlannerCommand {

    void execute();

    void undo();

    String getDescription();
}
