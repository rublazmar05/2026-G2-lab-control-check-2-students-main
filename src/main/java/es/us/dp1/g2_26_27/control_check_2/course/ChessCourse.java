package es.us.dp1.g2_26_27.control_check_2.course;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import es.us.dp1.g2_26_27.control_check_2.match.ChessMatch;
import es.us.dp1.g2_26_27.control_check_2.model.BaseEntity;
import es.us.dp1.g2_26_27.control_check_2.user.SchoolMember;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ChessCourse extends BaseEntity {

    @NotBlank
    @Size(min = 3, max = 100)
    String title;

    @NotNull
    LocalDate startDate;

    @NotNull
    LocalDate endDate;

    @NotNull
    @Min(2)
    Integer maxStudents;

    @NotNull
    @ManyToOne(optional = false)
    SchoolMember teacher;

    @NotNull
    @Size(min = 2)
    @ManyToMany
    @JoinTable(name = "course_students",
        joinColumns = @JoinColumn(name = "course_id"),
        inverseJoinColumns = @JoinColumn(name = "student_id"))
    List<SchoolMember> students = new ArrayList<>();

    @ManyToMany
    @JoinTable(name = "course_practice_matches",
        joinColumns = @JoinColumn(name = "course_id"),
        inverseJoinColumns = @JoinColumn(name = "match_id"))
    List<ChessMatch> practiceMatches = new ArrayList<>();
}
