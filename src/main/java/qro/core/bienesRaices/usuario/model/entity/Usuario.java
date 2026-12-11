package qro.core.bienesRaices.usuario.model.entity;

import jakarta.persistence.*;
import lombok.*;
import qro.core.bienesRaices.usuario.model.dto.UsuarioDTO;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "usuario")
public class Usuario{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer usuarioId;
    private String nombre;
    private String email;
    private String password;
}
