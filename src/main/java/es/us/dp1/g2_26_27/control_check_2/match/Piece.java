package es.us.dp1.g2_26_27.control_check_2.match;

import com.fasterxml.jackson.annotation.JsonIgnore;

import es.us.dp1.g2_26_27.control_check_2.model.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Piece extends BaseEntity {

    @NotNull
    @Enumerated(EnumType.STRING)
    PieceColor color;

    @NotNull
    Boolean captured = false;

    @Valid
    @NotNull
    @OneToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "position_id")
    Position position;  

    @NotNull
    @ManyToOne(optional = false)
    PieceType type;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "board_id")
    ChessBoard board;
}
