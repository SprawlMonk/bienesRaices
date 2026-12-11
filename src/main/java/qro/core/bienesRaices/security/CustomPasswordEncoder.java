package qro.core.bienesRaices.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CustomPasswordEncoder implements PasswordEncoder {

    private final PasswordEncoder bcrypt = new BCryptPasswordEncoder();

    @Override
    public String encode(CharSequence rawPassword) {
        return bcrypt.encode(rawPassword);
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (encodedPassword == null || rawPassword == null) {
            return false;
        }

        // Si la contraseña almacenada es un hash BCrypt válido
        if (encodedPassword.startsWith("$2a$") || encodedPassword.startsWith("$2b$") || encodedPassword.startsWith("$2y$")) {
            return bcrypt.matches(rawPassword, encodedPassword);
        }

        // Si tiene prefijo {noop}
        if (encodedPassword.startsWith("{noop}")) {
            return rawPassword.toString().equals(encodedPassword.substring(6));
        }

        // Si tiene prefijo {bcrypt}
        if (encodedPassword.startsWith("{bcrypt}")) {
            return bcrypt.matches(rawPassword, encodedPassword.substring(8));
        }

        // Fallback para datos de prueba o legacy en texto plano
        return rawPassword.toString().equals(encodedPassword);
    }
}
