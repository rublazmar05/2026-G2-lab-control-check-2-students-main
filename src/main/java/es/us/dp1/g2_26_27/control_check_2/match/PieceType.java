package es.us.dp1.g2_26_27.control_check_2.match;

import es.us.dp1.g2_26_27.control_check_2.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class PieceType extends BaseEntity {

    @NotBlank
    @Column(unique = true)
    String name;

    // "value" is a reserved word in H2, so the column gets another name
    @NotNull
    @Min(0)
    @Column(name = "piece_value")
    Integer value;
}
