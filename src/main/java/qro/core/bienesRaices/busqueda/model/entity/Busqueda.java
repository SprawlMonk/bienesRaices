package qro.core.bienesRaices.busqueda.model.entity;

import jakarta.persistence.*;
import lombok.*;
import qro.core.bienesRaices.usuario.model.entity.Usuario;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "usuario")
@Table(name = "busqueda")
public class Busqueda {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_busqueda")
    private Integer busquedaId;
    @Column(name = "tipo_propiedad")
    private String tipoPropiedad;
    @Column(name = "precio_min")
    private Double precioMin;
    @Column(name = "precio_max")
    private Double precioMax;
    private String ubicacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;
}
