package qro.core.bienesRaices.reporte.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import qro.core.bienesRaices.propiedad.model.entity.Propiedad;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporteMasTiempoDTO {
    private Propiedad propiedad;
    private String estado;
    private Long diasAproximadosEnMercado;
}
