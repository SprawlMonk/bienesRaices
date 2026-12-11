package qro.core.bienesRaices.transaccion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import qro.core.bienesRaices.transaccion.model.entity.Transaccion;

import java.util.List;
import java.util.Optional;

public interface TransaccionRepository extends JpaRepository<Transaccion, Integer> {
    Optional<Transaccion> findByTransaccionId(Integer integer);

    @Query("SELECT t FROM Transaccion t LEFT JOIN t.propiedad p LEFT JOIN t.comprador c LEFT JOIN t.vendedor v " +
           "WHERE LOWER(p.titulo) LIKE LOWER(CONCAT('%', :filtro, '%')) " +
           "OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :filtro, '%')) " +
           "OR LOWER(v.nombre) LIKE LOWER(CONCAT('%', :filtro, '%'))")
    List<Transaccion> buscarPorPropiedadOComprador(@Param("filtro") String filtro);
}
