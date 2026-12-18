package es.us.dp1.g2_26_27.control_check_2.booking;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

public interface RoomBookingRepository extends CrudRepository<RoomBooking, Integer> {

    /** All the bookings of the classroom (including the cancelled ones), in no particular order. */
    List<RoomBooking> findByClassroom(Classroom classroom);
}
