package es.us.dp1.g2_26_27.control_check_2.booking;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.us.dp1.g2_26_27.control_check_2.exceptions.ResourceNotFoundException;

@Service
public class ClassroomService {

    ClassroomRepository classroomRepository;
    RoomBookingRepository bookingRepository;

    @Autowired
    public ClassroomService(ClassroomRepository classroomRepository, RoomBookingRepository bookingRepository) {
        this.classroomRepository = classroomRepository;
        this.bookingRepository = bookingRepository;
    }

    /**
     * The classroom with the given id.
     *
     * @throws ResourceNotFoundException if there is no classroom with that id.
     */
    @Transactional(readOnly = true)
    public Classroom findById(Integer id) {
        return classroomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom", "id", id));
    }

    /** All the bookings of the classroom (including the cancelled ones), in no particular order. */
    @Transactional(readOnly = true)
    public List<RoomBooking> findBookings(Classroom classroom) {
        return bookingRepository.findByClassroom(classroom);
    }
}
