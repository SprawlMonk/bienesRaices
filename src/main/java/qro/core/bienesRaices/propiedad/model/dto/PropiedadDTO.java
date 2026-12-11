package qro.core.bienesRaices.propiedad.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropiedadDTO {
    private Integer propiedadId;

    @NotBlank(message = "El tipo de propiedad es obligatorio")
    private String tipo;

    @NotBlank(message = "El título es obligatorio")
    private String titulo;

    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    private Double precio;

    @NotBlank(message = "La ubicación es obligatoria")
    private String ubicacion;

    private Integer usuarioId;
}
