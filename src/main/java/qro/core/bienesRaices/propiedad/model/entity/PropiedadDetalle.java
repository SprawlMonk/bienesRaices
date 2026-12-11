package qro.core.bienesRaices.propiedad.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "propiedad_detalle")
public class PropiedadDetalle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer propiedadDetalleId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_propiedad")
    private Propiedad propiedad;
    private Integer habitaciones;
    private Integer banos;
    private Integer area;
    private Integer construidos;


}
