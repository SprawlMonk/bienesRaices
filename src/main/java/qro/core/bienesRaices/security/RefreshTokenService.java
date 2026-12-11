package qro.core.bienesRaices.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.usuario.repository.UsuarioRepository;

import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    @Transactional
    public RefreshToken createRefreshToken(String username) {
        log.debug("Creando Refresh Token para el usuario: {}", username);

        // Opcional: revocar tokens previos del usuario para rotación
        try {
            refreshTokenRepository.deleteByUsername(username);
        } catch (Exception e) {
            log.warn("No se pudieron eliminar tokens previos del usuario {}: {}", username, e.getMessage());
        }

        String tokenString = jwtService.generateRefreshToken(username);
        Instant expiryDate = Instant.now().plusMillis(jwtService.getRefreshTokenExpiration());

        Optional<Usuario> usuarioOpt = usuarioRepository.findByNombre(username);
        if (usuarioOpt.isEmpty()) {
            usuarioOpt = usuarioRepository.findByEmail(username);
        }

        RefreshToken refreshToken = RefreshToken.builder()
                .token(tokenString)
                .username(username)
                .usuario(usuarioOpt.orElse(null))
                .expiryDate(expiryDate)
                .revoked(false)
                .build();

        RefreshToken savedToken = refreshTokenRepository.save(refreshToken);
        log.info("Refresh Token creado exitosamente para el usuario: {}", username);
        return savedToken;
    }

    @Transactional(readOnly = true)
    public Optional<RefreshToken> findByToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return Optional.empty();
        }
        return refreshTokenRepository.findByToken(token);
    }

    @Transactional
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now()) || token.isRevoked()) {
            log.warn("El Refresh Token para el usuario {} ha expirado o está revocado", token.getUsername());
            refreshTokenRepository.delete(token);
            throw new RuntimeException("El Refresh Token ha expirado o ha sido revocado. Por favor inicie sesión nuevamente.");
        }
        return token;
    }

    @Transactional
    public void deleteByUsername(String username) {
        log.info("Eliminando Refresh Tokens para el usuario: {}", username);
        refreshTokenRepository.deleteByUsername(username);
    }

    @Transactional
    public void revokeToken(String token) {
        log.info("Revocando Refresh Token");
        findByToken(token).ifPresent(t -> {
            t.setRevoked(true);
            refreshTokenRepository.delete(t);
        });
    }
}
