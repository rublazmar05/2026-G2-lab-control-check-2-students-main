package es.us.dp1.g2_26_27.control_check_2.booking.planner;

import org.jpatterns.gof.CommandPattern;

@CommandPattern.ConcreteCommand
public class MoveCommand implements PlannerCommand {

    private final Timetable timetable;
    private final Slot from;
    private final Slot to;
    private String teacher;

    public MoveCommand(Timetable timetable, Slot from, Slot to) {
        this.timetable = timetable;
        this.from = from;
        this.to = to;
    }

    @Override
    public void execute() {
        if (!timetable.isBooked(from)) {
            throw new IllegalStateException("Slot " + from + " is not booked");
        }
        if (timetable.isBooked(to)) {
            throw new IllegalStateException("Slot " + to + " is already booked");
        }
        teacher = timetable.release(from);
        timetable.assign(to, teacher);
    }

    @Override
    public void undo() {
        timetable.release(to);
        timetable.assign(from, teacher);
    }

    @Override
    public String getDescription() {
        return "move " + from + " -> " + to;
    }
}
