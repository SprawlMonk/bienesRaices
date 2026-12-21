package qro.core.bienesRaices.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias para JwtService")
class JwtServiceTest {

    private JwtService jwtService;
    private final String secret = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private final long accessTokenExpiration = 900000L; // 15 min
    private final long refreshTokenExpiration = 604800000L; // 7 días

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", secret);
        ReflectionTestUtils.setField(jwtService, "accessTokenExpiration", accessTokenExpiration);
        ReflectionTestUtils.setField(jwtService, "refreshTokenExpiration", refreshTokenExpiration);
    }

    @Test
    @DisplayName("Generar token de acceso para UserDetails y extraer nombre de usuario correctamente")
    void testGenerateAccessTokenAndExtractUsername() {
        UserDetails userDetails = User.builder()
                .username("adminUser")
                .password("secretPass")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("ROLE_USER")))
                .build();

        String token = jwtService.generateAccessToken(userDetails);
        assertNotNull(token);
        assertFalse(token.trim().isEmpty());

        String extractedUsername = jwtService.extractUsername(token);
        assertEquals("adminUser", extractedUsername);
    }

    @Test
    @DisplayName("Extraer roles de los claims del token")
    void testExtractRolesFromToken() {
        UserDetails userDetails = User.builder()
                .username("analista")
                .password("pass123")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_ANALISTA")))
                .build();

        String token = jwtService.generateAccessToken(userDetails);
        List<String> roles = jwtService.extractRoles(token);

        assertNotNull(roles);
        assertEquals(1, roles.size());
        assertTrue(roles.contains("ROLE_ANALISTA"));
    }

    @Test
    @DisplayName("Validar token válido contra UserDetails")
    void testIsTokenValid_Success() {
        UserDetails userDetails = User.builder()
                .username("carlos")
                .password("pass123")
                .authorities(Collections.emptyList())
                .build();

        String token = jwtService.generateAccessToken(userDetails);
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    @DisplayName("Validar que token no es válido para otro usuario")
    void testIsTokenValid_DifferentUser() {
        UserDetails userDetails1 = User.builder()
                .username("carlos")
                .password("pass123")
                .authorities(Collections.emptyList())
                .build();

        UserDetails userDetails2 = User.builder()
                .username("marta")
                .password("pass456")
                .authorities(Collections.emptyList())
                .build();

        String token = jwtService.generateAccessToken(userDetails1);
        assertFalse(jwtService.isTokenValid(token, userDetails2));
    }

    @Test
    @DisplayName("Validar token directamente con isTokenValid(String)")
    void testIsTokenValidDirect() {
        UserDetails userDetails = User.builder()
                .username("roberto")
                .password("pass123")
                .authorities(Collections.emptyList())
                .build();

        String token = jwtService.generateAccessToken(userDetails);
        assertTrue(jwtService.isTokenValid(token));
        assertFalse(jwtService.isTokenValid("token.malformado.invalido"));
    }

    @Test
    @DisplayName("Generar token con expiración vencida y verificar detección")
    void testTokenExpiration() {
        // Configuramos expiración negativa (-1 segundo)
        ReflectionTestUtils.setField(jwtService, "accessTokenExpiration", -1000L);
        UserDetails userDetails = User.builder()
                .username("expirado")
                .password("pass123")
                .authorities(Collections.emptyList())
                .build();

        String token = jwtService.generateAccessToken(userDetails);
        assertFalse(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    @DisplayName("El refresh token se distingue del token de acceso")
    void testRefreshTokenSeDistingueDelAccessToken() {
        assertTrue(jwtService.isRefreshToken(jwtService.generateRefreshToken("usuario")));
        assertFalse(jwtService.isRefreshToken(jwtService.generateAccessToken("usuario", List.of("ROLE_USER"))));
    }

    @Test
    @DisplayName("Sin clave configurada se genera una aleatoria")
    void testClaveAleatoriaSinConfiguracion() {
        JwtService sinClave = new JwtService();
        ReflectionTestUtils.setField(sinClave, "secretKey", "");
        ReflectionTestUtils.setField(sinClave, "accessTokenExpiration", accessTokenExpiration);
        sinClave.inicializarClave();

        String token = sinClave.generateAccessToken("usuario", List.of("ROLE_USER"));
        assertTrue(sinClave.isTokenValid(token));
        assertFalse(jwtService.isTokenValid(token));
    }
}
