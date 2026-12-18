package es.us.dp1.g2_26_27.control_check_2.booking;

import java.time.LocalDateTime;

import es.us.dp1.g2_26_27.control_check_2.course.ChessCourse;
import es.us.dp1.g2_26_27.control_check_2.model.BaseEntity;
import es.us.dp1.g2_26_27.control_check_2.user.SchoolMember;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class RoomBooking extends BaseEntity {

    @NotNull
    LocalDateTime startTime;

    @NotNull
    LocalDateTime endTime;

    @NotNull
    Boolean cancelled;

    @NotNull
    @ManyToOne(optional = false)
    Classroom classroom;

    @NotNull
    @ManyToOne(optional = false)
    SchoolMember bookedBy;

    @ManyToOne
    ChessCourse course;
}
