package es.us.dp1.g2_26_27.control_check_2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.repository.Query;

import es.us.dp1.g2_26_27.control_check_2.booking.Classroom;
import es.us.dp1.g2_26_27.control_check_2.booking.ClassroomRepository;
import es.us.dp1.g2_26_27.control_check_2.booking.RoomBooking;
import es.us.dp1.g2_26_27.control_check_2.user.SchoolMember;
import jakarta.persistence.EntityManager;

/**
 * Test of exercise 1: custom JPQL query of ClassroomRepository. Every method builds
 * its own classrooms (named "T1 ...") and bookings in 2027, far from the seeded
 * ones, and only those classrooms are compared, so that each method only depends on
 * the rule it checks.
 */
@DataJpaTest
public class Test1 extends ReflexiveTest {

    private static final LocalDateTime FROM = LocalDateTime.of(2027, 3, 10, 10, 0);
    private static final LocalDateTime TO = LocalDateTime.of(2027, 3, 10, 12, 0);

    @Autowired
    EntityManager em;

    @Autowired
    ClassroomRepository classroomRepository;

    private SchoolMember teacher;

    @BeforeEach
    public void setup() {
        teacher = em.find(SchoolMember.class, 4);
    }

    @Test
    public void test1ReturnsTheClassroomsWithoutBookings() throws Exception {
        Method method = ClassroomRepository.class.getMethod("findAvailableClassrooms",
                Integer.class, LocalDateTime.class, LocalDateTime.class);
        assertNotNull(method.getAnnotation(Query.class),
                "The method findAvailableClassrooms must be annotated with @Query");

        classroom("T1 Alpha", 10);
        classroom("T1 Beta", 4);

        assertEquals(Set.of("T1 Alpha", "T1 Beta"), Set.copyOf(available(1)),
                "The classrooms without bookings must be available");
    }

    @Test
    public void test1RequiresTheMinimumCapacity() {
        classroom("T1 Small", 5);
        classroom("T1 Exact", 6);
        classroom("T1 Large", 7);

        assertEquals(Set.of("T1 Exact", "T1 Large"), Set.copyOf(available(6)),
                "Only the classrooms with a capacity of at least minCapacity must be returned");
        assertEquals(Set.of("T1 Large"), Set.copyOf(available(7)),
                "Only the classrooms with a capacity of at least minCapacity must be returned");
    }

    @Test
    public void test1ExcludesClassroomsWithOverlappingBookings() {
        // The interval is [10:00, 12:00) on 2027-03-10
        booking(classroom("T1 Starts before", 10), at(9, 0), at(10, 30), false);
        booking(classroom("T1 Ends after", 10), at(11, 30), at(13, 0), false);
        booking(classroom("T1 Inside", 10), at(10, 30), at(11, 0), false);
        booking(classroom("T1 Covers", 10), at(9, 0), at(13, 0), false);
        Classroom later = classroom("T1 Later", 10);
        booking(later, at(14, 0), at(15, 0), false);
        booking(later, FROM.plusDays(1), TO.plusDays(1), false);
        // Only one of its bookings overlaps the interval
        Classroom mixed = classroom("T1 Mixed", 10);
        booking(mixed, at(16, 0), at(17, 0), false);
        booking(mixed, at(11, 0), at(11, 30), false);
        classroom("T1 Free", 10);

        assertEquals(Set.of("T1 Later", "T1 Free"), Set.copyOf(available(1)),
                "A classroom is not available if it has a booking that overlaps the interval");
    }

    @Test
    public void test1BookingsThatOnlyTouchTheIntervalDoNotOverlap() {
        booking(classroom("T1 Morning", 10), at(8, 0), at(10, 0), false);
        booking(classroom("T1 Afternoon", 10), at(12, 0), at(13, 0), false);

        assertEquals(Set.of("T1 Morning", "T1 Afternoon"), Set.copyOf(available(1)),
                "A booking that ends at 'from' or starts at 'to' does not overlap the interval");
    }

    @Test
    public void test1IgnoresCancelledBookings() {
        booking(classroom("T1 Cancelled", 10), at(10, 0), at(12, 0), true);
        classroom("T1 Free", 10);

        assertEquals(Set.of("T1 Cancelled", "T1 Free"), Set.copyOf(available(1)),
                "Cancelled bookings must not be taken into account");
    }

    @Test
    public void test1IgnoresBookingsOfOtherClassrooms() {
        classroom("T1 First", 10);
        classroom("T1 Second", 10);
        // A booking of another classroom (a seeded one) in the interval
        booking(em.find(Classroom.class, 1), at(10, 0), at(12, 0), false);

        assertEquals(Set.of("T1 First", "T1 Second"), Set.copyOf(available(1)),
                "Only the bookings of each classroom must be taken into account for that classroom");
    }

    @Test
    public void test1SortsByCapacityAndThenByName() {
        // Created in an order that is neither the expected one nor the alphabetical one
        classroom("T1 Zeta", 8);
        classroom("T1 Mid", 6);
        classroom("T1 Beta", 10);
        classroom("T1 Alpha", 8);

        assertEquals(List.of("T1 Mid", "T1 Alpha", "T1 Zeta", "T1 Beta"), available(1),
                "The classrooms must be sorted by capacity (ascending) and then by name (ascending)");
    }

    // ------------------------------------------------------------------
    // Fixture helpers
    // ------------------------------------------------------------------

    /** Names of the available classrooms created by the test, in the order returned by the query. */
    private List<String> available(Integer minCapacity) {
        em.flush();
        List<Classroom> rows = classroomRepository.findAvailableClassrooms(minCapacity, FROM, TO);
        assertNotNull(rows, "The query must return a list");
        List<String> names = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Object row : rows) {
            assertInstanceOf(Classroom.class, row, "Each element of the result must be a Classroom");
            String name = ((Classroom) row).getName();
            // Only the classrooms created by each test are checked (the seeded data is ignored)
            if (name.startsWith("T1 ")) {
                assertEquals(true, seen.add(name), "The classroom " + name + " must not be repeated");
                names.add(name);
            }
        }
        return names;
    }

    private LocalDateTime at(int hour, int minute) {
        return FROM.withHour(hour).withMinute(minute);
    }

    private Classroom classroom(String name, int capacity) {
        Classroom c = new Classroom();
        c.setName(name);
        c.setCapacity(capacity);
        c.setHourlyRate(20.0);
        c.setDemoBoard(false);
        em.persist(c);
        return c;
    }

    private RoomBooking booking(Classroom classroom, LocalDateTime start, LocalDateTime end, boolean cancelled) {
        RoomBooking b = new RoomBooking();
        b.setClassroom(classroom);
        b.setStartTime(start);
        b.setEndTime(end);
        b.setCancelled(cancelled);
        b.setBookedBy(teacher);
        em.persist(b);
        return b;
    }
}
