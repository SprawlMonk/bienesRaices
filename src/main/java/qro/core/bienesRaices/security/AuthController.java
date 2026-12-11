package qro.core.bienesRaices.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.DelegatingSecurityContextRepository;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import qro.core.bienesRaices.security.dto.AuthResponse;
import qro.core.bienesRaices.security.dto.LoginRequest;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final CookieService cookieService;
    private final CustomUserDetailsService userDetailsService;
    private final ObjectMapper objectMapper;

    private final SecurityContextRepository securityContextRepository = new DelegatingSecurityContextRepository(
            new RequestAttributeSecurityContextRepository(),
            new HttpSessionSecurityContextRepository()
    );

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            log.debug("Usuario ya autenticado '{}', redirigiendo al inicio", auth.getName());
            return "redirect:/";
        }

        if (error != null) {
            log.warn("Visualizando pantalla de login con error de autenticación");
            model.addAttribute("error", "Credenciales incorrectas o usuario no encontrado");
        }
        if (logout != null) {
            log.info("Visualizando pantalla de login tras cierre de sesión");
            model.addAttribute("mensaje", "Ha cerrado sesión satisfactoriamente");
        }

        if (!model.containsAttribute("loginRequest")) {
            model.addAttribute("loginRequest", new LoginRequest());
        }

        return "login";
    }

    @PostMapping(value = {"/auth/login", "/login"})
    public Object processLogin(
            @RequestParam(value = "username", required = false) String formUsername,
            @RequestParam(value = "password", required = false) String formPassword,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String username = null;
        String password = null;
        boolean isJson = false;

        String contentType = request.getContentType();
        String accept = request.getHeader("Accept");

        if (contentType != null && contentType.contains(MediaType.APPLICATION_JSON_VALUE)) {
            isJson = true;
            try {
                LoginRequest jsonRequest = objectMapper.readValue(request.getInputStream(), LoginRequest.class);
                if (jsonRequest != null) {
                    username = jsonRequest.getUsername();
                    password = jsonRequest.getPassword();
                }
            } catch (Exception e) {
                log.warn("Error leyendo payload JSON de login: {}", e.getMessage());
            }
        } else {
            username = formUsername != null ? formUsername : request.getParameter("username");
            password = formPassword != null ? formPassword : request.getParameter("password");
        }

        if (accept != null && accept.contains(MediaType.APPLICATION_JSON_VALUE)) {
            isJson = true;
        }

        log.info("Intento de inicio de sesión para identificador: {} (modo JSON: {})", username, isJson);

        try {
            if (username == null || password == null) {
                throw new BadCredentialsException("Credenciales no provistas");
            }

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String accessToken = jwtService.generateAccessToken(userDetails);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getUsername());

            cookieService.addAuthCookies(response, accessToken, refreshToken.getToken());

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, request, response);

            log.info("Autenticación exitosa para usuario: {}", userDetails.getUsername());

            if (isJson) {
                List<String> roles = userDetails.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toList());

                return ResponseEntity.ok(AuthResponse.builder()
                        .username(userDetails.getUsername())
                        .roles(roles)
                        .message("Autenticación exitosa")
                        .authenticated(true)
                        .build());
            }

            return "redirect:/";
        } catch (BadCredentialsException e) {
            log.warn("Fallo de autenticación: Credenciales inválidas para {}", username);
            SecurityContextHolder.clearContext();
            if (isJson) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(AuthResponse.builder()
                        .message("Usuario o contraseña incorrectos")
                        .authenticated(false)
                        .build());
            }
            return "redirect:/login?error=true";
        } catch (Exception e) {
            log.error("Error durante el proceso de autenticación: {}", e.getMessage());
            SecurityContextHolder.clearContext();
            if (isJson) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(AuthResponse.builder()
                        .message("Error en el servidor: " + e.getMessage())
                        .authenticated(false)
                        .build());
            }
            return "redirect:/login?error=true";
        }
    }

    @PostMapping("/auth/refresh")
    public Object refreshToken(
            HttpServletRequest request,
            HttpServletResponse response,
            @RequestParam(value = "refreshToken", required = false) String formToken
    ) {
        log.debug("Procesando solicitud de renovación de token (Refresh Token)");

        String token = cookieService.extractRefreshToken(request);
        String contentType = request.getContentType();
        String accept = request.getHeader("Accept");
        boolean isJson = (contentType != null && contentType.contains(MediaType.APPLICATION_JSON_VALUE))
                || (accept != null && accept.contains(MediaType.APPLICATION_JSON_VALUE));

        if (token == null && contentType != null && contentType.contains(MediaType.APPLICATION_JSON_VALUE)) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, String> body = objectMapper.readValue(request.getInputStream(), Map.class);
                if (body != null) {
                    token = body.get("refreshToken");
                }
            } catch (Exception e) {
                log.warn("Error leyendo JSON de refresh token: {}", e.getMessage());
            }
        }

        if (token == null && formToken != null) {
            token = formToken;
        }

        if (token == null || token.trim().isEmpty()) {
            log.warn("Solicitud de refresco sin Refresh Token presente");
            cookieService.clearAuthCookies(response);
            if (isJson) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Refresh Token no proporcionado"));
            }
            return "redirect:/login?error=expired";
        }

        try {
            Optional<RefreshToken> tokenOpt = refreshTokenService.findByToken(token);
            if (tokenOpt.isEmpty()) {
                log.warn("Refresh Token no encontrado en la base de datos");
                cookieService.clearAuthCookies(response);
                if (isJson) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(Map.of("error", "Refresh Token inválido"));
                }
                return "redirect:/login?error=expired";
            }

            RefreshToken verifiedToken = refreshTokenService.verifyExpiration(tokenOpt.get());
            String username = verifiedToken.getUsername();

            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            String newAccessToken = jwtService.generateAccessToken(userDetails);

            response.addHeader(HttpHeaders.SET_COOKIE, cookieService.createAccessTokenCookie(newAccessToken).toString());

            log.info("Access Token renovado exitosamente para el usuario: {}", username);
            if (isJson) {
                return ResponseEntity.ok(Map.of(
                        "message", "Token de acceso renovado exitosamente",
                        "username", username,
                        "status", "success"
                ));
            }
            return "redirect:/";
        } catch (Exception e) {
            log.error("Error al procesar Refresh Token: {}", e.getMessage());
            cookieService.clearAuthCookies(response);
            if (isJson) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", e.getMessage()));
            }
            return "redirect:/login?error=expired";
        }
    }

    @RequestMapping(value = {"/auth/logout", "/logout"}, method = {RequestMethod.POST, RequestMethod.GET})
    public Object logout(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String refreshToken = cookieService.extractRefreshToken(request);
        if (refreshToken != null) {
            try {
                refreshTokenService.revokeToken(refreshToken);
            } catch (Exception e) {
                log.warn("No se pudo revocar el refresh token: {}", e.getMessage());
            }
        }

        cookieService.clearAuthCookies(response);
        SecurityContextHolder.clearContext();

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        log.info("Cierre de sesión completado correctamente");

        String accept = request.getHeader("Accept");
        if (accept != null && accept.contains("application/json")) {
            return ResponseEntity.ok(Map.of("message", "Sesión cerrada correctamente", "status", "success"));
        }

        return "redirect:/login?logout=true";
    }
}
