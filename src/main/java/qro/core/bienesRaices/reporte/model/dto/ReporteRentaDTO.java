package qro.core.bienesRaices.reporte.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import qro.core.bienesRaices.busqueda.model.entity.Busqueda;
import qro.core.bienesRaices.propiedad.model.entity.Propiedad;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporteRentaDTO {
    private String tipoPropiedad;
    private Long cantidadBusquedas;
    private List<Busqueda> busquedasRegistradas;
    private List<Propiedad> propiedadesSugeridas;
}
