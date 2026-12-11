package qro.core.bienesRaices.propiedad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import qro.core.bienesRaices.propiedad.model.entity.PropiedadDetalle;

import java.util.Optional;

public interface PropiedadDetalleRepository extends JpaRepository<PropiedadDetalle, Integer> {
    Optional<PropiedadDetalle> findByPropiedadDetalleId(Integer propiedadDetalleId);
}
