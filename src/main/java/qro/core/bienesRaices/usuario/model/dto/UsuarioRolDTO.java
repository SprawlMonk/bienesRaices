package qro.core.bienesRaices.usuario.model.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioRolDTO {
    private UsuarioDTO usuario;
    private RolDTO rol;
}
