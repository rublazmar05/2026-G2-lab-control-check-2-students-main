package es.us.dp1.g2_26_27.control_check_2.course;

import es.us.dp1.g2_26_27.control_check_2.user.SchoolMember;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
public class RankingEntry {

    SchoolMember member;

    Long points;

    public RankingEntry(SchoolMember member, Long points) {
        this.member = member;
        this.points = points;
    }
}
