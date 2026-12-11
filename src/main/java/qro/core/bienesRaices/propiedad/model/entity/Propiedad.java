package qro.core.bienesRaices.propiedad.model.entity;

import jakarta.persistence.*;
import lombok.*;

import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.propiedad.model.entity.PropiedadDetalle;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "usuario")
@Table(name = "propiedad")
public class Propiedad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_propiedad")
    private Integer propiedadId;
    private String tipo;
    private String titulo;
    private String descripcion;
    private Double precio;
    private String ubicacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;
}
