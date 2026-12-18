package es.us.dp1.g2_26_27.control_check_2.booking;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface ClassroomRepository extends CrudRepository<Classroom, Integer> {

    @Query("SELECT c FROM Classroom c "
        + "WHERE c.capacity >= :minCapacity "
        + "AND NOT EXISTS ("
        + "  SELECT b FROM RoomBooking b "
        + "  WHERE b.classroom = c "
        + "    AND b.cancelled = FALSE "
        + "    AND b.startTime < :to "
        + "    AND b.endTime > :from"
        + ") "
        + "ORDER BY c.capacity ASC, c.name ASC")
    List<Classroom> findAvailableClassrooms(Integer minCapacity, LocalDateTime from, LocalDateTime to);
}
