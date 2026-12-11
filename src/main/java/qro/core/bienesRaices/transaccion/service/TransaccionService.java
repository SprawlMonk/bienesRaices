package qro.core.bienesRaices.transaccion.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qro.core.bienesRaices.propiedad.model.entity.Propiedad;
import qro.core.bienesRaices.propiedad.repository.PropiedadRepository;
import qro.core.bienesRaices.transaccion.model.dto.TransaccionDTO;
import qro.core.bienesRaices.transaccion.model.entity.Transaccion;
import qro.core.bienesRaices.transaccion.repository.TransaccionRepository;
import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.usuario.repository.UsuarioRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransaccionService {

    private final TransaccionRepository transaccionRepository;
    private final PropiedadRepository propiedadRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public Transaccion crear(TransaccionDTO dto) {
        log.info("Registrando nueva transacción: propiedadId={}, compradorId={}, precioFinal={}",
                dto.getPropiedadId(), dto.getCompradorId(), dto.getPrecioFinal());

        Propiedad propiedad = propiedadRepository.findById(dto.getPropiedadId())
                .orElseThrow(() -> {
                    log.error("Propiedad no encontrada con ID: {}", dto.getPropiedadId());
                    return new IllegalArgumentException("Propiedad no encontrada con ID: " + dto.getPropiedadId());
                });

        Usuario comprador = usuarioRepository.findById(dto.getCompradorId())
                .orElseThrow(() -> {
                    log.error("Usuario comprador no encontrado con ID: {}", dto.getCompradorId());
                    return new IllegalArgumentException("Usuario comprador no encontrado con ID: " + dto.getCompradorId());
                });

        Usuario vendedor = null;
        if (dto.getVendedorId() != null) {
            vendedor = usuarioRepository.findById(dto.getVendedorId()).orElse(null);
        }
        if (vendedor == null && propiedad.getUsuario() != null) {
            vendedor = propiedad.getUsuario();
        }

        Transaccion transaccion = Transaccion.builder()
                .propiedad(propiedad)
                .comprador(comprador)
                .vendedor(vendedor)
                .precioFinal(dto.getPrecioFinal())
                .build();

        Transaccion guardada = transaccionRepository.save(transaccion);
        log.info("Transacción registrada exitosamente con ID={}", guardada.getTransaccionId());
        return guardada;
    }

    @Transactional(readOnly = true)
    public Transaccion readOne(Integer id) {
        log.debug("Buscando transacción con id={}", id);
        return transaccionRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Transacción no encontrada con ID: {}", id);
                    return new IllegalArgumentException("Transacción no encontrada con ID: " + id);
                });
    }

    @Transactional(readOnly = true)
    public List<Transaccion> readAll() {
        log.debug("Consultando listado completo de transacciones");
        return transaccionRepository.findAll();
    }

    @Transactional
    public Transaccion update(Integer id, TransaccionDTO dto) {
        log.info("Actualizando transacción con id={}", id);
        Transaccion transaccion = readOne(id);

        if (dto.getPropiedadId() != null) {
            Propiedad propiedad = propiedadRepository.findById(dto.getPropiedadId())
                    .orElseThrow(() -> new IllegalArgumentException("Propiedad no encontrada con ID: " + dto.getPropiedadId()));
            transaccion.setPropiedad(propiedad);
        }

        if (dto.getCompradorId() != null) {
            Usuario comprador = usuarioRepository.findById(dto.getCompradorId())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario comprador no encontrado con ID: " + dto.getCompradorId()));
            transaccion.setComprador(comprador);
        }

        if (dto.getVendedorId() != null) {
            Usuario vendedor = usuarioRepository.findById(dto.getVendedorId()).orElse(null);
            transaccion.setVendedor(vendedor);
        } else if (transaccion.getVendedor() == null && transaccion.getPropiedad() != null && transaccion.getPropiedad().getUsuario() != null) {
            transaccion.setVendedor(transaccion.getPropiedad().getUsuario());
        }

        transaccion.setPrecioFinal(dto.getPrecioFinal());

        Transaccion actualizada = transaccionRepository.save(transaccion);
        log.info("Transacción con id={} actualizada exitosamente", id);
        return actualizada;
    }

    @Transactional
    public void delete(Integer id) {
        log.info("Eliminando transacción con id={}", id);
        Transaccion transaccion = readOne(id);
        transaccionRepository.delete(transaccion);
        log.info("Transacción con id={} eliminada exitosamente", id);
    }

    @Transactional(readOnly = true)
    public List<Transaccion> buscar(String filtro) {
        log.debug("Buscando transacciones con filtro: '{}'", filtro);
        return transaccionRepository.buscarPorPropiedadOComprador(filtro);
    }
}
