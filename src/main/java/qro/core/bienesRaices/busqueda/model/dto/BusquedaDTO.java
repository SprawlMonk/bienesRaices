package qro.core.bienesRaices.busqueda.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusquedaDTO {
    private Integer usuarioId;
    private Integer busquedaId;

    @NotBlank(message = "El tipo de propiedad es obligatorio")
    private String tipoPropiedad;

    @NotNull(message = "El precio mínimo es obligatorio")
    @DecimalMin(value = "0.0", inclusive = true, message = "El precio mínimo debe ser mayor o igual a 0")
    private Double precioMin;

    @NotNull(message = "El precio máximo es obligatorio")
    @DecimalMin(value = "0.0", inclusive = true, message = "El precio máximo debe ser mayor o igual a 0")
    private Double precioMax;

    @NotBlank(message = "La ubicación es obligatoria")
    private String ubicacion;
}
