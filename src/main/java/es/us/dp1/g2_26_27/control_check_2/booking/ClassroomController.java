package es.us.dp1.g2_26_27.control_check_2.booking;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/classrooms")
public class ClassroomController {

    ClassroomService classroomService;

    @Autowired
    public ClassroomController(ClassroomService classroomService) {
        this.classroomService = classroomService;
    }

    @GetMapping("/{classroomId}")
    public ResponseEntity<Classroom> findById(@PathVariable Integer classroomId) {
        return ResponseEntity.ok(classroomService.findById(classroomId));
    }

    @GetMapping("/{classroomId}/agenda")
    public ResponseEntity<ClassroomAgendaDTO> getAgenda(@PathVariable Integer classroomId) {
        Classroom classroom = classroomService.findById(classroomId);
        List<RoomBooking> activeBookings = classroomService.findBookings(classroom).stream()
                .filter(b -> !Boolean.TRUE.equals(b.getCancelled()))
                .sorted(Comparator.comparing(RoomBooking::getStartTime))
                .toList();

        List<AgendaBookingDTO> bookingDTOs = activeBookings.stream()
                .map(b -> new AgendaBookingDTO(
                        b.getStartTime(),
                        b.getEndTime(),
                        b.getBookedBy().getUsername(),
                        b.getCourse() != null ? b.getCourse().getTitle() : null))
                .toList();

        long totalSeconds = activeBookings.stream()
                .mapToLong(b -> Duration.between(b.getStartTime(), b.getEndTime()).toSeconds())
                .sum();
        double bookedHours = totalSeconds / 3600.0;

        ClassroomAgendaDTO agenda = new ClassroomAgendaDTO(
                classroom.getName(),
                classroom.getCapacity(),
                bookingDTOs,
                bookedHours);
        return ResponseEntity.ok(agenda);
    }
}
