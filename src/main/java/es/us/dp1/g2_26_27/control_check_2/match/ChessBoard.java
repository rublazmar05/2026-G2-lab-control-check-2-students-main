package es.us.dp1.g2_26_27.control_check_2.match;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import es.us.dp1.g2_26_27.control_check_2.model.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ChessBoard extends BaseEntity {

    @NotNull
    Boolean whiteTurn = true;

    LocalDateTime currentTurnStart;

    @NotNull
    Boolean jaque = false;

    @OneToMany(mappedBy = "board", cascade = CascadeType.ALL, orphanRemoval = true)
    List<Piece> pieces = new ArrayList<>();

    public void addPiece(Piece piece) {
        piece.setBoard(this);
        if (!pieces.contains(piece))
            pieces.add(piece);
    }
}
