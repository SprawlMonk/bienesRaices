package qro.core.bienesRaices.reporte.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import qro.core.bienesRaices.propiedad.model.entity.Propiedad;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporteMasBuscadasDTO {
    private String tipoPropiedad;
    private Long totalBusquedas;
    private Double precioMinPromedio;
    private Double precioMaxPromedio;
    private List<Propiedad> propiedadesDisponibles;
}
