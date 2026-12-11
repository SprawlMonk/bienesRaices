package qro.core.bienesRaices.busqueda.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qro.core.bienesRaices.busqueda.model.dto.BusquedaDTO;
import qro.core.bienesRaices.busqueda.model.entity.Busqueda;
import qro.core.bienesRaices.busqueda.repository.BusquedaRepository;
import qro.core.bienesRaices.usuario.repository.UsuarioRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BusquedaService {

    private final BusquedaRepository busquedaRepository;
    private final UsuarioRepository usuarioRepository;

    /// Create
    @Transactional
    public Busqueda crear(BusquedaDTO busquedaDto) {
        log.info("Creando nuevo criterio de búsqueda: tipo={}, min={}, max={}, ubicacion='{}'",
                busquedaDto.getTipoPropiedad(), busquedaDto.getPrecioMin(), busquedaDto.getPrecioMax(), busquedaDto.getUbicacion());

        Busqueda busqueda = Busqueda.builder()
                .tipoPropiedad(busquedaDto.getTipoPropiedad())
                .precioMin(busquedaDto.getPrecioMin())
                .precioMax(busquedaDto.getPrecioMax())
                .ubicacion(busquedaDto.getUbicacion())
                .build();

        if (busquedaDto.getUsuarioId() != null) {
            busqueda.setUsuario(usuarioRepository.findById(busquedaDto.getUsuarioId()).orElse(null));
        }

        Busqueda guardada = busquedaRepository.save(busqueda);
        log.info("Búsqueda guardada exitosamente con ID={}", guardada.getBusquedaId());
        return guardada;
    }

    /// Read
    @Transactional(readOnly = true)
    public Busqueda readOne(Integer id) {
        log.debug("Buscando búsqueda con id={}", id);
        return busquedaRepository.findById(id).orElseThrow(() -> {
            log.warn("Búsqueda no encontrada con ID: {}", id);
            return new RuntimeException("Búsqueda no encontrada con id: " + id);
        });
    }

    /// ReadAll
    @Transactional(readOnly = true)
    public List<Busqueda> readAll() {
        log.debug("Consultando listado completo de búsquedas");
        return busquedaRepository.findAll();
    }

    /// Update
    @Transactional
    public Busqueda update(Integer id, BusquedaDTO busquedaDTO) {
        log.info("Actualizando búsqueda con id={}", id);
        Busqueda busqueda = readOne(id);
        busqueda.setTipoPropiedad(busquedaDTO.getTipoPropiedad());
        busqueda.setPrecioMin(busquedaDTO.getPrecioMin());
        busqueda.setPrecioMax(busquedaDTO.getPrecioMax());
        busqueda.setUbicacion(busquedaDTO.getUbicacion());
        if (busquedaDTO.getUsuarioId() != null) {
            busqueda.setUsuario(usuarioRepository.findById(busquedaDTO.getUsuarioId()).orElse(null));
        }
        Busqueda actualizada = busquedaRepository.save(busqueda);
        log.info("Búsqueda con id={} actualizada exitosamente", id);
        return actualizada;
    }

    /// Delete
    @Transactional
    public void delete(Integer id) {
        log.info("Eliminando búsqueda con id={}", id);
        Busqueda busqueda = readOne(id);
        busquedaRepository.delete(busqueda);
        log.info("Búsqueda con id={} eliminada exitosamente", id);
    }

    /// Encontrar por tipo de propiedad
    @Transactional(readOnly = true)
    public List<Busqueda> busquedasTipoPropiedad(String tipo) {
        log.debug("Buscando criterios por tipo='{}'", tipo);
        return busquedaRepository.findByTipoPropiedad(tipo);
    }

    /// Buscar por tipo o ubicación
    @Transactional(readOnly = true)
    public List<Busqueda> buscarPorFiltro(String filtro) {
        if (filtro == null || filtro.trim().isEmpty()) {
            return readAll();
        }
        log.debug("Buscando búsquedas por filtro='{}'", filtro);
        return busquedaRepository.buscarPorTipoOUbicacion(filtro.trim());
    }
}
