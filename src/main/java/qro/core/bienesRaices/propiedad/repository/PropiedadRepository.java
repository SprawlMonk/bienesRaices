package qro.core.bienesRaices.propiedad.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import qro.core.bienesRaices.propiedad.model.entity.Propiedad;

import java.util.List;

public interface PropiedadRepository extends JpaRepository<Propiedad, Integer> {
    List<Propiedad> findPropiedadByPrecio(Double precio);
    List<Propiedad> findByTituloContainingIgnoreCase(String titulo);
    List<Propiedad> findByTipoIgnoreCase(String tipo);
}
