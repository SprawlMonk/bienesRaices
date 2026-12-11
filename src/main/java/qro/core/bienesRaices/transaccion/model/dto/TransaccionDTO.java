package qro.core.bienesRaices.transaccion.model.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransaccionDTO {
    private Integer transaccionId;

    @NotNull(message = "Debe seleccionar una propiedad")
    private Integer propiedadId;

    @NotNull(message = "Debe seleccionar un comprador")
    private Integer compradorId;

    private Integer vendedorId;

    @NotNull(message = "El precio final es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio final debe ser mayor a 0")
    private Double precioFinal;
}
