package qro.core.bienesRaices.usuario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.usuario.model.entity.UsuarioRol;

import java.util.List;

public interface UsuarioRolRepository extends JpaRepository<UsuarioRol, UsuarioRol.UsuarioRolId> {
    List<UsuarioRol> findByUsuario(Usuario usuario);
    List<UsuarioRol> findByUsuarioUsuarioId(Integer usuarioId);
}
