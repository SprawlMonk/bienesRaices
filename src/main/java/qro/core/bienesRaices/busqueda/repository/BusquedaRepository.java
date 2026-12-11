package qro.core.bienesRaices.busqueda.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import qro.core.bienesRaices.busqueda.model.entity.Busqueda;

import java.util.List;

public interface BusquedaRepository extends JpaRepository<Busqueda, Integer> {
    List<Busqueda> findByTipoPropiedad(String tipoPropiedad);

    @Query("SELECT b FROM Busqueda b WHERE LOWER(b.tipoPropiedad) LIKE LOWER(CONCAT('%', :filtro, '%')) OR LOWER(b.ubicacion) LIKE LOWER(CONCAT('%', :filtro, '%'))")
    List<Busqueda> buscarPorTipoOUbicacion(@Param("filtro") String filtro);
}
