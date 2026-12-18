package es.us.dp1.g2_26_27.control_check_2.booking.planner;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.jpatterns.gof.CommandPattern;

/**
 * Plans the weekly bookings of the classrooms of the school. The public methods
 * of this class must keep their signatures; its implementation, and any other
 * class you need, are up to you (see the statement of Test 2).
 */
@CommandPattern.Invoker
public class WeeklyPlanner {

    private final Timetable timetable = new Timetable();
    private final Deque<PlannerCommand> undoStack = new ArrayDeque<>();
    private final Deque<PlannerCommand> redoStack = new ArrayDeque<>();

    // ------------------------------------------------------------------
    // Operations of the planner
    // ------------------------------------------------------------------

    public void book(Slot slot, String teacher) {
        executeCommand(new BookCommand(timetable, slot, teacher));
    }

    public void cancel(Slot slot) {
        executeCommand(new CancelCommand(timetable, slot));
    }

    public void move(Slot from, Slot to) {
        executeCommand(new MoveCommand(timetable, from, to));
    }

    public void undo() {
        if (undoStack.isEmpty()) {
            throw new IllegalStateException("There is nothing to undo");
        }
        PlannerCommand command = undoStack.removeLast();
        command.undo();
        redoStack.addLast(command);
    }

    public void redo() {
        if (redoStack.isEmpty()) {
            throw new IllegalStateException("There is nothing to redo");
        }
        PlannerCommand command = redoStack.removeLast();
        command.execute();
        undoStack.addLast(command);
    }

    public List<String> getHistory() {
        List<String> history = new ArrayList<>();
        for (PlannerCommand command : undoStack) {
            history.add(command.getDescription());
        }
        return history;
    }

    private void executeCommand(PlannerCommand command) {
        command.execute();
        undoStack.addLast(command);
        redoStack.clear();
    }

    // ------------------------------------------------------------------
    // Already implemented: queries on the timetable
    // ------------------------------------------------------------------

    /** The username of the teacher that has booked the slot, or null if it is free. */
    public String whoBooked(Slot slot) {
        return timetable.teacherAt(slot);
    }

    /** Number of booked slots. */
    public int bookedSlots() {
        return timetable.size();
    }
}
