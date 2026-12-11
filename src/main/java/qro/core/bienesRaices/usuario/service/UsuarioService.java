package qro.core.bienesRaices.usuario.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qro.core.bienesRaices.usuario.model.dto.UsuarioDTO;
import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.usuario.repository.UsuarioRepository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    /// Create
    @Transactional
    public Usuario crear(UsuarioDTO usuarioDto) {
        log.info("Creando nuevo usuario con nombre='{}' y email='{}'", usuarioDto.getNombre(), usuarioDto.getEmail());
        String encodedPassword = usuarioDto.getPassword();
        if (encodedPassword != null && !encodedPassword.startsWith("$2a$") && !encodedPassword.startsWith("$2b$")) {
            encodedPassword = passwordEncoder.encode(encodedPassword);
        }

        Usuario usuario = Usuario.builder()
                .nombre(usuarioDto.getNombre())
                .email(usuarioDto.getEmail())
                .password(encodedPassword)
                .build();

        Usuario guardado = usuarioRepository.save(usuario);
        log.info("Usuario creado exitosamente con ID={}", guardado.getUsuarioId());
        return guardado;
    }

    /// Read
    @Transactional(readOnly = true)
    public Usuario readOne(Integer id) {
        log.debug("Buscando usuario con id={}", id);
        return usuarioRepository.findById(id).orElseThrow(() -> {
            log.warn("Usuario no encontrado con id={}", id);
            return new RuntimeException("Usuario no encontrado con id: " + id);
        });
    }

    /// ReadAll
    @Transactional(readOnly = true)
    public List<Usuario> readAll() {
        log.debug("Consultando listado completo de usuarios");
        return usuarioRepository.findAll();
    }

    /// Update
    @Transactional
    public Usuario update(Integer id, UsuarioDTO usuarioDTO) {
        log.info("Actualizando usuario con id={}", id);
        Usuario usuario = readOne(id);
        usuario.setNombre(usuarioDTO.getNombre());
        usuario.setEmail(usuarioDTO.getEmail());

        if (usuarioDTO.getPassword() != null && !usuarioDTO.getPassword().trim().isEmpty()) {
            String pass = usuarioDTO.getPassword();
            if (!pass.startsWith("$2a$") && !pass.startsWith("$2b$")) {
                pass = passwordEncoder.encode(pass);
            }
            usuario.setPassword(pass);
        }

        Usuario actualizado = usuarioRepository.save(usuario);
        log.info("Usuario con id={} actualizado exitosamente", id);
        return actualizado;
    }

    @Transactional
    public void delete(Integer id) {
        log.info("Eliminando usuario con id={}", id);
        Usuario usuario = readOne(id);
        usuarioRepository.delete(usuario);
        log.info("Usuario con id={} eliminado exitosamente", id);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> findByName(String nombre) {
        log.debug("Buscando usuario por nombre='{}'", nombre);
        return usuarioRepository.findByNombre(nombre);
    }
}
