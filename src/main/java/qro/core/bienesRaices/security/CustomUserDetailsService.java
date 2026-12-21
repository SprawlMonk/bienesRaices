package qro.core.bienesRaices.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.usuario.model.entity.UsuarioRol;
import qro.core.bienesRaices.usuario.repository.UsuarioRepository;
import qro.core.bienesRaices.usuario.repository.UsuarioRolRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${spring.security.user.name:}")
    private String defaultUsername;

    @Value("${spring.security.user.password:}")
    private String defaultPassword;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        log.debug("Cargando detalles de usuario para autenticación: {}", usernameOrEmail);

        if (usernameOrEmail == null || usernameOrEmail.trim().isEmpty()) {
            log.warn("Intento de autenticación con identificador de usuario vacío");
            throw new UsernameNotFoundException("El nombre de usuario o email no puede estar vacío");
        }

        String searchKey = usernameOrEmail.trim();

        // Buscar en base de datos por nombre o por email
        Optional<Usuario> usuarioOpt = usuarioRepository.findByNombre(searchKey);
        if (usuarioOpt.isEmpty()) {
            usuarioOpt = usuarioRepository.findByEmail(searchKey);
        }

        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            List<GrantedAuthority> authorities = new ArrayList<>();

            List<UsuarioRol> roles = usuarioRolRepository.findByUsuario(usuario);
            if (roles != null && !roles.isEmpty()) {
                for (UsuarioRol ur : roles) {
                    if (ur.getRol() != null && ur.getRol().getNombre() != null) {
                        String roleName = ur.getRol().getNombre().trim().toUpperCase();
                        if (!roleName.startsWith("ROLE_")) {
                            authorities.add(new SimpleGrantedAuthority("ROLE_" + roleName));
                        } else {
                            authorities.add(new SimpleGrantedAuthority(roleName));
                        }
                    }
                }
            }

            // Si es admin por nombre o no tiene roles explícitos
            if (usuario.getNombre() != null && usuario.getNombre().equalsIgnoreCase("admin")) {
                if (authorities.stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                }
            }

            // Rol por defecto si no tiene ninguno asignado
            if (authorities.isEmpty()) {
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
            }

            log.info("Usuario encontrado en BD: id={}, roles={}", usuario.getUsuarioId(), authorities);
            return User.builder()
                    .username(usuario.getNombre())
                    .password(usuario.getPassword())
                    .authorities(authorities)
                    .build();
        }

        // Administrador inicial: solo existe si se definió su contraseña en la configuración
        if (!defaultPassword.isBlank() && searchKey.equals(defaultUsername)) {
            log.info("Usuario por defecto configurado detectado: {}", defaultUsername);
            return User.builder()
                    .username(defaultUsername)
                    .password(passwordEncoder.encode(defaultPassword))
                    .roles("USER", "ADMIN")
                    .build();
        }

        log.warn("Usuario no encontrado en el sistema: {}", usernameOrEmail);
        throw new UsernameNotFoundException("Usuario no encontrado con identificador: " + usernameOrEmail);
    }
}
