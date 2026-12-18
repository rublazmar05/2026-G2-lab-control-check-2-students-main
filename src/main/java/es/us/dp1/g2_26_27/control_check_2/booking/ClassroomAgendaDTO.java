package es.us.dp1.g2_26_27.control_check_2.booking;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassroomAgendaDTO {

    private String classroom;

    private Integer capacity;

    private List<AgendaBookingDTO> bookings;

    private Double bookedHours;
}
