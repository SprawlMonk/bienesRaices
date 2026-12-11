package qro.core.bienesRaices.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.usuario.repository.UsuarioRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias para RefreshTokenService")
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    private Usuario mockUsuario;

    @BeforeEach
    void setUp() {
        mockUsuario = Usuario.builder()
                .usuarioId(1)
                .nombre("adminUser")
                .email("admin@test.com")
                .password("encodedPass")
                .build();
    }

    @Test
    @DisplayName("Crear nuevo refresh token satisfactoriamente")
    void testCreateRefreshToken_Success() {
        when(jwtService.generateRefreshToken("adminUser")).thenReturn("dummy-refresh-token");
        when(jwtService.getRefreshTokenExpiration()).thenReturn(604800000L);
        when(usuarioRepository.findByNombre("adminUser")).thenReturn(Optional.of(mockUsuario));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RefreshToken created = refreshTokenService.createRefreshToken("adminUser");

        assertNotNull(created);
        assertEquals("dummy-refresh-token", created.getToken());
        assertEquals("adminUser", created.getUsername());
        assertFalse(created.isRevoked());
        assertEquals(mockUsuario, created.getUsuario());
        verify(refreshTokenRepository, times(1)).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("Buscar refresh token existente")
    void testFindByToken_Found() {
        RefreshToken token = RefreshToken.builder()
                .token("valid-token")
                .username("adminUser")
                .expiryDate(Instant.now().plus(7, ChronoUnit.DAYS))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByToken("valid-token")).thenReturn(Optional.of(token));

        Optional<RefreshToken> result = refreshTokenService.findByToken("valid-token");
        assertTrue(result.isPresent());
        assertEquals("adminUser", result.get().getUsername());
    }

    @Test
    @DisplayName("Buscar refresh token con valor nulo o vacío retorna vacío")
    void testFindByToken_NullOrEmpty() {
        assertTrue(refreshTokenService.findByToken(null).isEmpty());
        assertTrue(refreshTokenService.findByToken("   ").isEmpty());
    }

    @Test
    @DisplayName("Verificar expiración de token válido no lanza excepción")
    void testVerifyExpiration_Valid() {
        RefreshToken token = RefreshToken.builder()
                .token("valid-token")
                .username("adminUser")
                .expiryDate(Instant.now().plus(1, ChronoUnit.DAYS))
                .revoked(false)
                .build();

        RefreshToken verified = refreshTokenService.verifyExpiration(token);
        assertEquals(token, verified);
        verify(refreshTokenRepository, never()).delete(any(RefreshToken.class));
    }

    @Test
    @DisplayName("Verificar expiración de token vencido lanza excepción y lo elimina")
    void testVerifyExpiration_Expired() {
        RefreshToken expiredToken = RefreshToken.builder()
                .token("expired-token")
                .username("adminUser")
                .expiryDate(Instant.now().minus(1, ChronoUnit.MINUTES))
                .revoked(false)
                .build();

        RuntimeException ex = assertThrows(RuntimeException.class, () -> refreshTokenService.verifyExpiration(expiredToken));
        assertTrue(ex.getMessage().contains("expirado"));
        verify(refreshTokenRepository, times(1)).delete(expiredToken);
    }

    @Test
    @DisplayName("Verificar token revocado lanza excepción y lo elimina")
    void testVerifyExpiration_Revoked() {
        RefreshToken revokedToken = RefreshToken.builder()
                .token("revoked-token")
                .username("adminUser")
                .expiryDate(Instant.now().plus(1, ChronoUnit.DAYS))
                .revoked(true)
                .build();

        RuntimeException ex = assertThrows(RuntimeException.class, () -> refreshTokenService.verifyExpiration(revokedToken));
        assertTrue(ex.getMessage().contains("expirado") || ex.getMessage().contains("revocado"));
        verify(refreshTokenRepository, times(1)).delete(revokedToken);
    }

    @Test
    @DisplayName("Revocar token existente")
    void testRevokeToken() {
        RefreshToken token = RefreshToken.builder()
                .token("to-revoke")
                .username("adminUser")
                .expiryDate(Instant.now().plus(1, ChronoUnit.DAYS))
                .revoked(false)
                .build();

        when(refreshTokenRepository.findByToken("to-revoke")).thenReturn(Optional.of(token));

        refreshTokenService.revokeToken("to-revoke");
        assertTrue(token.isRevoked());
        verify(refreshTokenRepository, times(1)).delete(token);
    }
}
