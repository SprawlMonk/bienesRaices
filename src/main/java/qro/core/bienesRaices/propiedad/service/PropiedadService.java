package qro.core.bienesRaices.propiedad.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qro.core.bienesRaices.propiedad.model.dto.PropiedadDTO;
import qro.core.bienesRaices.propiedad.model.entity.Propiedad;
import qro.core.bienesRaices.propiedad.repository.PropiedadRepository;
import qro.core.bienesRaices.usuario.repository.UsuarioRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PropiedadService {

    private final PropiedadRepository propiedadRepository;
    private final UsuarioRepository usuarioRepository;

    /// Create
    @Transactional
    public Propiedad crear(PropiedadDTO propiedadDto) {
        log.info("Creando nueva propiedad: título='{}', tipo='{}', precio={}", propiedadDto.getTitulo(), propiedadDto.getTipo(), propiedadDto.getPrecio());
        Propiedad propiedad = Propiedad.builder()
                .tipo(propiedadDto.getTipo())
                .titulo(propiedadDto.getTitulo())
                .descripcion(propiedadDto.getDescripcion())
                .precio(propiedadDto.getPrecio())
                .ubicacion(propiedadDto.getUbicacion())
                .usuario(propiedadDto.getUsuarioId() != null ? usuarioRepository.findById(propiedadDto.getUsuarioId()).orElse(null) : null)
                .build();

        Propiedad guardada = propiedadRepository.save(propiedad);
        log.info("Propiedad creada exitosamente con ID={}", guardada.getPropiedadId());
        return guardada;
    }

    /// Read
    @Transactional(readOnly = true)
    public Propiedad readOne(Integer id) {
        log.debug("Buscando propiedad con id={}", id);
        return propiedadRepository.findById(id).orElseThrow(() -> {
            log.warn("Propiedad no encontrada con id={}", id);
            return new RuntimeException("Propiedad no encontrada con id: " + id);
        });
    }

    /// ReadAll
    @Transactional(readOnly = true)
    public List<Propiedad> readAll() {
        log.debug("Consultando listado completo de propiedades");
        return propiedadRepository.findAll();
    }

    /// Update
    @Transactional
    public Propiedad update(Integer id, PropiedadDTO propiedadDTO) {
        log.info("Actualizando propiedad con id={}", id);
        Propiedad propiedad = readOne(id);
        propiedad.setTipo(propiedadDTO.getTipo());
        propiedad.setTitulo(propiedadDTO.getTitulo());
        propiedad.setDescripcion(propiedadDTO.getDescripcion());
        propiedad.setPrecio(propiedadDTO.getPrecio());
        propiedad.setUbicacion(propiedadDTO.getUbicacion());
        if (propiedadDTO.getUsuarioId() != null) {
            propiedad.setUsuario(usuarioRepository.findById(propiedadDTO.getUsuarioId()).orElse(null));
        }
        Propiedad actualizada = propiedadRepository.save(propiedad);
        log.info("Propiedad con id={} actualizada exitosamente", id);
        return actualizada;
    }

    /// Delete
    @Transactional
    public void delete(Integer id) {
        log.info("Eliminando propiedad con id={}", id);
        Propiedad propiedad = readOne(id);
        propiedadRepository.delete(propiedad);
        log.info("Propiedad con id={} eliminada exitosamente", id);
    }

    /// Find by price
    @Transactional(readOnly = true)
    public List<Propiedad> findByPrice(Double precio) {
        log.debug("Buscando propiedades con precio={}", precio);
        return propiedadRepository.findPropiedadByPrecio(precio);
    }

    /// Find by title
    @Transactional(readOnly = true)
    public List<Propiedad> findByTitulo(String titulo) {
        log.debug("Buscando propiedades por título: '{}'", titulo);
        return propiedadRepository.findByTituloContainingIgnoreCase(titulo);
    }
}
