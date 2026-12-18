package es.us.dp1.g2_26_27.control_check_2.booking;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AgendaBookingDTO {

    private LocalDateTime start;

    private LocalDateTime end;

    private String teacher;

    private String course;
}
