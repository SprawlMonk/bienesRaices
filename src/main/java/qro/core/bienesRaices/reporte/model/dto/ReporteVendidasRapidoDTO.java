package qro.core.bienesRaices.reporte.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import qro.core.bienesRaices.propiedad.model.entity.Propiedad;
import qro.core.bienesRaices.usuario.model.entity.Usuario;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporteVendidasRapidoDTO {
    private Integer transaccionId;
    private Propiedad propiedad;
    private Usuario comprador;
    private Double precioOriginal;
    private Double precioFinal;
    private Double diferenciaPrecio;
    private Double porcentajeNegociado;
}
