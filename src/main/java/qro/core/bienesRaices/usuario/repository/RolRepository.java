package qro.core.bienesRaices.usuario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import qro.core.bienesRaices.usuario.model.entity.Rol;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Integer> {
    Optional<Rol> findByNombre(String nombre);
    Optional<Rol> findByNombreIgnoreCase(String nombre);
}
