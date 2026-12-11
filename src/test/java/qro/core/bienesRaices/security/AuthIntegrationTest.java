package qro.core.bienesRaices.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import qro.core.bienesRaices.usuario.model.entity.Rol;
import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.usuario.model.entity.UsuarioRol;
import qro.core.bienesRaices.usuario.repository.RolRepository;
import qro.core.bienesRaices.usuario.repository.UsuarioRepository;
import qro.core.bienesRaices.usuario.repository.UsuarioRolRepository;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Pruebas de Integración Exhaustivas de Autenticación, JWT, Refresh Token, Autorización y Logout")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRolRepository usuarioRolRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private CookieService cookieService;

    @Autowired
    private CustomPasswordEncoder passwordEncoder;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private ObjectMapper objectMapper;

    private Usuario testUser;

    @BeforeEach
    void setUp() {
        refreshTokenRepository.deleteAll();
        usuarioRolRepository.deleteAll();
        usuarioRepository.deleteAll();
        rolRepository.deleteAll();

        Rol rolAdmin = rolRepository.save(Rol.builder().nombre("ADMIN").build());
        Rol rolUser = rolRepository.save(Rol.builder().nombre("USER").build());

        testUser = Usuario.builder()
                .nombre("integracionUser")
                .email("integracion@test.com")
                .password(passwordEncoder.encode("Password123!"))
                .build();
        testUser = usuarioRepository.save(testUser);

        usuarioRolRepository.save(new UsuarioRol(testUser, rolAdmin));
        usuarioRolRepository.save(new UsuarioRol(testUser, rolUser));
    }

    @Test
    @DisplayName("Form Login: Autenticación exitosa genera cookies y redirige al inicio")
    void testFormLogin_Success() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "integracionUser")
                        .param("password", "Password123!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(cookie().exists("ACCESS_TOKEN"))
                .andExpect(cookie().exists("REFRESH_TOKEN"))
                .andExpect(cookie().httpOnly("ACCESS_TOKEN", true))
                .andExpect(cookie().httpOnly("REFRESH_TOKEN", true));

        List<RefreshToken> tokens = refreshTokenRepository.findAll();
        assertFalse(tokens.isEmpty());
        assertEquals("integracionUser", tokens.get(0).getUsername());
    }

    @Test
    @DisplayName("Form Login: Autenticación fallida con credenciales incorrectas")
    void testFormLogin_Failure() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "integracionUser")
                        .param("password", "claveErronea"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"))
                .andExpect(cookie().doesNotExist("ACCESS_TOKEN"));
    }

    @Test
    @DisplayName("JSON Login: Autenticación exitosa retorna respuesta JSON 200 con payload")
    void testJsonLogin_Success() throws Exception {
        Map<String, String> loginRequest = Map.of(
                "username", "integracion@test.com",
                "password", "Password123!"
        );

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.username").value("integracionUser"))
                .andExpect(jsonPath("$.roles").isArray())
                .andExpect(cookie().exists("ACCESS_TOKEN"))
                .andExpect(cookie().exists("REFRESH_TOKEN"));
    }

    @Test
    @DisplayName("JSON Login: Falla de autenticación retorna 401 Unauthorized en JSON")
    void testJsonLogin_Unauthorized() throws Exception {
        Map<String, String> loginRequest = Map.of(
                "username", "integracion@test.com",
                "password", "passwordInvalido"
        );

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.authenticated").value(false))
                .andExpect(jsonPath("$.message").value("Usuario o contraseña incorrectos"));
    }

    @Test
    @DisplayName("Autorización: Acceso a ruta protegida denegado para usuario no autenticado")
    void testProtectedResource_Unauthenticated() throws Exception {
        mockMvc.perform(get("/venta").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    @DisplayName("Autorización: Acceso a ruta protegida exitoso mediante Cookie JWT")
    void testProtectedResource_WithValidJwtCookie() throws Exception {
        UserDetails userDetails = User.builder()
                .username("integracionUser")
                .password("Password123!")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER"), new SimpleGrantedAuthority("ROLE_ADMIN")))
                .build();
        String token = jwtService.generateAccessToken(userDetails);

        mockMvc.perform(get("/venta")
                        .cookie(new Cookie("ACCESS_TOKEN", token)))
                .andExpect(status().isOk())
                .andExpect(view().name("venta"));
    }

    @Test
    @DisplayName("Autorización: Acceso a ruta protegida exitoso mediante Header Authorization Bearer")
    void testProtectedResource_WithBearerHeader() throws Exception {
        UserDetails userDetails = User.builder()
                .username("integracionUser")
                .password("Password123!")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER"), new SimpleGrantedAuthority("ROLE_ADMIN")))
                .build();
        String token = jwtService.generateAccessToken(userDetails);

        mockMvc.perform(get("/venta")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(view().name("venta"));
    }

    @Test
    @DisplayName("Refresh Token: Renovación de Access Token vía Cookie")
    void testRefreshToken_ViaCookie() throws Exception {
        RefreshToken refreshToken = refreshTokenService.createRefreshToken("integracionUser");

        MvcResult result = mockMvc.perform(post("/auth/refresh")
                        .cookie(new Cookie("REFRESH_TOKEN", refreshToken.getToken()))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.username").value("integracionUser"))
                .andExpect(cookie().exists("ACCESS_TOKEN"))
                .andReturn();

        String setCookie = result.getResponse().getHeader(HttpHeaders.SET_COOKIE);
        assertNotNull(setCookie);
        assertTrue(setCookie.contains("ACCESS_TOKEN="));
    }

    @Test
    @DisplayName("Refresh Token: Renovación vía payload JSON")
    void testRefreshToken_ViaJsonBody() throws Exception {
        RefreshToken refreshToken = refreshTokenService.createRefreshToken("integracionUser");

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", refreshToken.getToken()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.username").value("integracionUser"));
    }

    @Test
    @DisplayName("Refresh Token: Falla cuando el token no existe o ha sido revocado")
    void testRefreshToken_InvalidOrRevoked() throws Exception {
        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", "token-inexistente-1234"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Logout: Revocación de refresh token y limpieza de cookies")
    void testLogout_Success() throws Exception {
        RefreshToken refreshToken = refreshTokenService.createRefreshToken("integracionUser");
        assertNotNull(refreshTokenRepository.findByToken(refreshToken.getToken()).orElse(null));

        mockMvc.perform(post("/auth/logout")
                        .cookie(new Cookie("REFRESH_TOKEN", refreshToken.getToken())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"))
                .andExpect(cookie().maxAge("ACCESS_TOKEN", 0))
                .andExpect(cookie().maxAge("REFRESH_TOKEN", 0));

        // El token debe haber sido revocado / eliminado
        assertTrue(refreshTokenRepository.findByToken(refreshToken.getToken()).isEmpty());
    }

    @Test
    @DisplayName("Logout: Soporte para solicitud JSON")
    void testLogout_JsonAccept() throws Exception {
        mockMvc.perform(post("/auth/logout")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }
}
