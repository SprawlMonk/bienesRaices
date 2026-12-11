package qro.core.bienesRaices.propiedad.model.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropiedadDetalleDTO {
    private PropiedadDTO propiedad;
    private Integer habitaciones;
    private Double banios;
    private Integer area;
    private Integer construidos;
}
