package es.us.dp1.g2_26_27.control_check_2.booking.planner;

import java.time.DayOfWeek;

/**
 * A weekly time slot of one hour in a classroom: for instance, the classroom
 * "Capablanca" on MONDAY from 10:00 to 11:00 is new Slot("Capablanca", MONDAY, 10).
 */
public record Slot(String classroom, DayOfWeek day, int hour) {

    /** For instance "Capablanca/MONDAY/10". */
    @Override
    public String toString() {
        return classroom + "/" + day + "/" + hour;
    }
}
