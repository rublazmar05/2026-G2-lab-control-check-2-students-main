package es.us.dp1.g2_26_27.control_check_2.booking.planner;

import java.util.HashMap;
import java.util.Map;

import org.jpatterns.gof.CommandPattern;

/**
 * The weekly timetable of the classrooms: which teacher has booked each slot.
 * Already implemented: its methods do not check anything (for instance,
 * assign replaces the teacher of a slot that is already booked).
 */
@CommandPattern.Receiver
public class Timetable {

    private final Map<Slot, String> bookings = new HashMap<>();

    /** The username of the teacher that has booked the slot, or null if it is free. */
    public String teacherAt(Slot slot) {
        return bookings.get(slot);
    }

    public boolean isBooked(Slot slot) {
        return bookings.containsKey(slot);
    }

    /** Books the slot for the teacher. */
    public void assign(Slot slot, String teacher) {
        bookings.put(slot, teacher);
    }

    /** Frees the slot and returns the teacher that had booked it (null if it was free). */
    public String release(Slot slot) {
        return bookings.remove(slot);
    }

    /** Number of booked slots. */
    public int size() {
        return bookings.size();
    }
}
