package es.us.dp1.g2_26_27.control_check_2.match;

import java.time.LocalDateTime;

import es.us.dp1.g2_26_27.control_check_2.model.BaseEntity;
import es.us.dp1.g2_26_27.control_check_2.user.SchoolMember;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ChessMatch extends BaseEntity {

    @NotNull
    LocalDateTime start;

    LocalDateTime finish;

    @NotNull
    @Positive
    Long turnDuration;

    @NotNull
    Boolean drawAgreed = false;

    @NotNull
    @ManyToOne(optional = false)
    SchoolMember requester;

    @NotNull
    @ManyToOne(optional = false)
    SchoolMember acceptor;

    @ManyToOne
    SchoolMember resignedBy;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "board_id")
    ChessBoard board;
}
