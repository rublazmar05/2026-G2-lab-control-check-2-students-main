package es.us.dp1.g2_26_27.control_check_2.booking;

import es.us.dp1.g2_26_27.control_check_2.model.NamedEntity;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Classroom extends NamedEntity {

    @NotNull
    @Min(1)
    Integer capacity;

    @NotNull
    @DecimalMin("0.0")
    Double hourlyRate;

    @NotNull
    Boolean demoBoard;
}
