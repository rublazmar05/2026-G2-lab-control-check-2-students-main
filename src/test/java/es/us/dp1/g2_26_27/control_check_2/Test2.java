package es.us.dp1.g2_26_27.control_check_2;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.DayOfWeek;
import java.util.List;

import org.junit.jupiter.api.Test;

import es.us.dp1.g2_26_27.control_check_2.booking.planner.Slot;
import es.us.dp1.g2_26_27.control_check_2.booking.planner.WeeklyPlanner;

/**
 * Test of exercise 2 (design scenario): behaviour only. These tests use only the
 * public methods of WeeklyPlanner and check that the requirement works, whatever
 * the design. The first two are the prerequisite of the grade of the exercise; the
 * third one (a new operation discards the operations undone) is graded on its own
 * (20% of the exercise). The design
 * (decision and application of the pattern) is graded with additional tests that
 * are not provided, and that replace this file when the exam is graded.
 */
public class Test2 extends ReflexiveTest {

    private static final Slot A = new Slot("Capablanca", DayOfWeek.MONDAY, 10);
    private static final Slot B = new Slot("Capablanca", DayOfWeek.MONDAY, 11);
    private static final Slot C = new Slot("Tal", DayOfWeek.FRIDAY, 18);
    private static final Slot D = new Slot("Polgar", DayOfWeek.WEDNESDAY, 17);

    @Test
    public void test2OperationsChangeTheTimetable() {
        WeeklyPlanner planner = new WeeklyPlanner();
        assertEquals(List.of(), planner.getHistory(), "A new planner has no operations in its history");
        planner.book(A, "teacher1");
        assertEquals("teacher1", planner.whoBooked(A), "book must assign the slot to the teacher");
        planner.book(B, "teacher2");
        planner.move(A, C);
        assertNull(planner.whoBooked(A), "move must free the original slot");
        assertEquals("teacher1", planner.whoBooked(C), "move must assign the new slot to the same teacher");
        planner.cancel(B);
        assertNull(planner.whoBooked(B), "cancel must free the slot");
        assertEquals(1, planner.bookedSlots());
        List<String> history = List.of("book Capablanca/MONDAY/10 teacher1", "book Capablanca/MONDAY/11 teacher2",
                "move Capablanca/MONDAY/10 -> Tal/FRIDAY/18", "cancel Capablanca/MONDAY/11");
        assertEquals(history, planner.getHistory(), "The history must describe the operations performed, in order");

        assertThrows(IllegalStateException.class, () -> planner.book(C, "teacher2"),
                "A slot that is already booked cannot be booked again");
        assertEquals("teacher1", planner.whoBooked(C), "A rejected book must not change the timetable");
        assertThrows(IllegalStateException.class, () -> planner.cancel(A), "A free slot cannot be cancelled");
        assertThrows(IllegalStateException.class, () -> planner.move(A, D), "A free slot cannot be moved");
        planner.book(B, "teacher2");
        assertThrows(IllegalStateException.class, () -> planner.move(B, C),
                "A booking cannot be moved to a slot that is already booked");
        assertEquals("teacher2", planner.whoBooked(B), "A rejected move must not change the timetable");
        assertEquals("teacher1", planner.whoBooked(C), "A rejected move must not change the timetable");
        assertEquals(2, planner.bookedSlots(), "Rejected operations must not change the timetable");
        assertEquals(5, planner.getHistory().size(), "Rejected operations must not be recorded in the history");
    }

    @Test
    public void test2UndoAndRedo() {
        WeeklyPlanner planner = new WeeklyPlanner();
        assertThrows(IllegalStateException.class, planner::undo, "There is nothing to undo in a new planner");
        assertThrows(IllegalStateException.class, planner::redo, "There is nothing to redo in a new planner");

        planner.book(A, "teacher1");
        planner.book(B, "teacher2");
        planner.move(A, C);
        planner.cancel(B);

        planner.undo();
        assertEquals("teacher2", planner.whoBooked(B), "Undoing a cancel must give the slot back to its teacher");
        assertEquals(3, planner.getHistory().size(), "An undone operation must leave the history");
        planner.undo();
        assertEquals("teacher1", planner.whoBooked(A), "Undoing a move must give back the original slot");
        assertNull(planner.whoBooked(C), "Undoing a move must free the new slot");
        assertEquals(List.of("book Capablanca/MONDAY/10 teacher1", "book Capablanca/MONDAY/11 teacher2"),
                planner.getHistory(), "The history must only contain the operations that have not been undone");

        planner.redo();
        assertNull(planner.whoBooked(A), "Redoing a move must perform it again");
        assertEquals("teacher1", planner.whoBooked(C), "Redoing a move must perform it again");
        planner.redo();
        assertNull(planner.whoBooked(B), "Redoing a cancel must perform it again");
        assertEquals("cancel Capablanca/MONDAY/11", planner.getHistory().get(3),
                "A redone operation must go back to the history");
        assertThrows(IllegalStateException.class, planner::redo, "There is nothing left to redo");

        for (int i = 0; i < 4; i++)
            planner.undo();
        assertEquals(0, planner.bookedSlots(), "Undoing every operation must leave the timetable empty");
        assertEquals(List.of(), planner.getHistory(), "Undoing every operation must leave the history empty");
        assertThrows(IllegalStateException.class, planner::undo, "There is nothing left to undo");

        planner.redo();
        assertEquals("teacher1", planner.whoBooked(A), "Redoing a book must perform it again");
        planner.book(D, "teacher3");
        assertEquals(List.of("book Capablanca/MONDAY/10 teacher1", "book Polgar/WEDNESDAY/17 teacher3"),
                planner.getHistory());
    }

    @Test
    public void test2NewOperationDiscardsTheOperationsUndone() {
        WeeklyPlanner planner = new WeeklyPlanner();
        planner.book(A, "teacher1");
        planner.book(B, "teacher2");
        planner.undo();
        assertThrows(IllegalStateException.class, () -> planner.cancel(C), "A free slot cannot be cancelled");
        assertDoesNotThrow(planner::redo, "A rejected operation must not discard the operations that can be redone");
        assertEquals("teacher2", planner.whoBooked(B), "Redoing a book must perform it again");

        planner.undo();
        planner.book(D, "teacher3");
        assertThrows(IllegalStateException.class, planner::redo,
                "A new operation must discard the operations that could be redone");
        assertNull(planner.whoBooked(B), "The operations discarded must not be performed again");
        assertEquals(List.of("book Capablanca/MONDAY/10 teacher1", "book Polgar/WEDNESDAY/17 teacher3"),
                planner.getHistory());
    }
}
