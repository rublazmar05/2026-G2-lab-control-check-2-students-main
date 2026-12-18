package es.us.dp1.g2_26_27.control_check_2.booking.planner;

import org.jpatterns.gof.CommandPattern;

@CommandPattern.ConcreteCommand
public class CancelCommand implements PlannerCommand {

    private final Timetable timetable;
    private final Slot slot;
    private String previousTeacher;

    public CancelCommand(Timetable timetable, Slot slot) {
        this.timetable = timetable;
        this.slot = slot;
    }

    @Override
    public void execute() {
        if (!timetable.isBooked(slot)) {
            throw new IllegalStateException("Slot " + slot + " is not booked");
        }
        previousTeacher = timetable.release(slot);
    }

    @Override
    public void undo() {
        timetable.assign(slot, previousTeacher);
    }

    @Override
    public String getDescription() {
        return "cancel " + slot;
    }
}
