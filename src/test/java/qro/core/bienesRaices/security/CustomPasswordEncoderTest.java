package qro.core.bienesRaices.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias para CustomPasswordEncoder")
class CustomPasswordEncoderTest {

    private CustomPasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = new CustomPasswordEncoder();
    }

    @Test
    @DisplayName("Codificar y verificar contraseña con BCrypt")
    void testEncodeAndMatchBcrypt() {
        String rawPassword = "miPasswordSeguro123!";
        String encoded = passwordEncoder.encode(rawPassword);

        assertNotNull(encoded);
        assertTrue(encoded.startsWith("$2a$") || encoded.startsWith("$2b$"));
        assertTrue(passwordEncoder.matches(rawPassword, encoded));
        assertFalse(passwordEncoder.matches("passwordIncorrecto", encoded));
    }

    @Test
    @DisplayName("Verificar contraseña legacy con prefijo {noop}")
    void testMatchesPrefixNoop() {
        String rawPassword = "password123";
        String encoded = "{noop}password123";

        assertTrue(passwordEncoder.matches(rawPassword, encoded));
        assertFalse(passwordEncoder.matches("otraContrasena", encoded));
    }

    @Test
    @DisplayName("Verificar contraseña con prefijo {bcrypt}")
    void testMatchesPrefixBcrypt() {
        String rawPassword = "password123";
        String rawBcrypt = passwordEncoder.encode(rawPassword);
        String encodedWithPrefix = "{bcrypt}" + rawBcrypt;

        assertTrue(passwordEncoder.matches(rawPassword, encodedWithPrefix));
        assertFalse(passwordEncoder.matches("otraContrasena", encodedWithPrefix));
    }

    @Test
    @DisplayName("Verificar contraseña legacy en texto plano")
    void testMatchesPlainTextFallback() {
        String rawPassword = "plainTextPassword";
        assertTrue(passwordEncoder.matches(rawPassword, "plainTextPassword"));
        assertFalse(passwordEncoder.matches(rawPassword, "otherPassword"));
    }

    @Test
    @DisplayName("Manejo de contraseñas nulas")
    void testNullPasswordHandling() {
        assertFalse(passwordEncoder.matches(null, "hash"));
        assertFalse(passwordEncoder.matches("raw", null));
    }
}
