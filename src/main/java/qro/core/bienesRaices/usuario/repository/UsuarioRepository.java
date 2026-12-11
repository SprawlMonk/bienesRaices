package qro.core.bienesRaices.usuario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import qro.core.bienesRaices.usuario.model.entity.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByNombre(String nombre);
    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findByNombreOrEmail(String nombre, String email);
}
