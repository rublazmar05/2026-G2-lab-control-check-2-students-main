package es.us.dp1.g2_26_27.control_check_2.match;

import es.us.dp1.g2_26_27.control_check_2.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Position extends BaseEntity {

    @NotNull
    @Min(1)
    @Max(8)
    @Column(name = "pos_x")
    Integer x;

    @NotNull
    @Min(1)
    @Max(8)
    @Column(name = "pos_y")
    Integer y;
}
