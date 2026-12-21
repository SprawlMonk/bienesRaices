package qro.core.bienesRaices.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import qro.core.bienesRaices.usuario.model.entity.Rol;
import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.usuario.model.entity.UsuarioRol;
import qro.core.bienesRaices.usuario.repository.RolRepository;
import qro.core.bienesRaices.usuario.repository.UsuarioRepository;
import qro.core.bienesRaices.usuario.repository.UsuarioRolRepository;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo-users:false}")
    private boolean crearUsuariosDemo;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Iniciando verificación e inicialización de roles y usuarios del sistema...");

        Rol rolVendedor = asegurarRol("vendedor");
        Rol rolComprador = asegurarRol("comprador");
        asegurarRol("admin");

        // Cuentas con contraseña conocida: solo para desarrollo y pruebas
        if (crearUsuariosDemo) {
            asegurarUsuario("vendedor", "vendedor@email.com", "password123", rolVendedor);
            asegurarUsuario("comprador", "comprador@email.com", "password123", rolComprador);
        }

        log.info("Verificación de roles y usuarios completada con éxito.");
    }

    private Rol asegurarRol(String nombreRol) {
        return rolRepository.findByNombreIgnoreCase(nombreRol)
                .or(() -> rolRepository.findByNombreIgnoreCase("ROLE_" + nombreRol))
                .orElseGet(() -> {
                    Rol nuevoRol = Rol.builder().nombre(nombreRol.toLowerCase()).build();
                    Rol guardado = rolRepository.save(nuevoRol);
                    log.info("Rol '{}' registrado en el sistema.", nombreRol);
                    return guardado;
                });
    }

    private void asegurarUsuario(String nombre, String email, String rawPassword, Rol rol) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByNombre(nombre)
                .or(() -> usuarioRepository.findByEmail(email));

        Usuario usuario;
        if (usuarioOpt.isEmpty()) {
            usuario = Usuario.builder()
                    .nombre(nombre)
                    .email(email)
                    .password(passwordEncoder.encode(rawPassword))
                    .build();
            usuario = usuarioRepository.save(usuario);
            log.info("Usuario '{}' ({}) creado exitosamente.", nombre, email);
        } else {
            usuario = usuarioOpt.get();
        }

        // Verificar asignación de rol
        boolean tieneRol = usuarioRolRepository.findByUsuario(usuario).stream()
                .anyMatch(ur -> ur.getRol() != null && ur.getRol().getIdRol().equals(rol.getIdRol()));

        if (!tieneRol) {
            usuarioRolRepository.save(new UsuarioRol(usuario, rol));
            log.info("Rol '{}' asignado al usuario '{}'.", rol.getNombre(), usuario.getNombre());
        }
    }
}
