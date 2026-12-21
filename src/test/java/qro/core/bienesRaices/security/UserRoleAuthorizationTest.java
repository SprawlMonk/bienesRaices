package qro.core.bienesRaices.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.usuario.repository.UsuarioRepository;
import qro.core.bienesRaices.usuario.repository.UsuarioRolRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("Pruebas de Autorización y Control de Acceso por Roles: Vendedor y Comprador")
class UserRoleAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioRolRepository usuarioRolRepository;

    @Test
    @DisplayName("Inicialización: Los usuarios 'vendedor' y 'comprador' existen con sus roles correctos")
    void testUsuariosCreadosConRoles() {
        Optional<Usuario> vendedorOpt = usuarioRepository.findByNombre("vendedor");
        assertTrue(vendedorOpt.isPresent(), "El usuario 'vendedor' debe existir");
        boolean tieneRolVendedor = usuarioRolRepository.findByUsuario(vendedorOpt.get()).stream()
                .anyMatch(ur -> ur.getRol().getNombre().equalsIgnoreCase("vendedor"));
        assertTrue(tieneRolVendedor, "El usuario 'vendedor' debe tener asignado el rol 'vendedor'");

        Optional<Usuario> compradorOpt = usuarioRepository.findByNombre("comprador");
        assertTrue(compradorOpt.isPresent(), "El usuario 'comprador' debe existir");
        boolean tieneRolComprador = usuarioRolRepository.findByUsuario(compradorOpt.get()).stream()
                .anyMatch(ur -> ur.getRol().getNombre().equalsIgnoreCase("comprador"));
        assertTrue(tieneRolComprador, "El usuario 'comprador' debe tener asignado el rol 'comprador'");
    }

    @Test
    @DisplayName("Autenticación: Login exitoso para 'vendedor'")
    void testLoginVendedorExitoso() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "vendedor")
                        .param("password", "password123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    @DisplayName("Autenticación: Login exitoso para 'comprador'")
    void testLoginCompradorExitoso() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "comprador")
                        .param("password", "password123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    @WithMockUser(username = "vendedor", roles = {"VENDEDOR"})
    @DisplayName("Vendedor: Acceso permitido a vistas de Venta, Compra, Búsqueda, Reportes e Inicio")
    void testVendedorAccesoPermitido() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/venta"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/compra"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/busqueda"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/reportes"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "vendedor", roles = {"VENDEDOR"})
    @DisplayName("Vendedor: Acceso denegado a la gestión de Usuarios (/usuarios)")
    void testVendedorAccesoDenegadoAUsuarios() throws Exception {
        mockMvc.perform(get("/usuarios"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/error/403"));
    }

    @Test
    @WithMockUser(username = "comprador", roles = {"COMPRADOR"})
    @DisplayName("Comprador: Acceso permitido únicamente a Búsqueda e Inicio")
    void testCompradorAccesoPermitido() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/busqueda"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "comprador", roles = {"COMPRADOR"})
    @DisplayName("Comprador: Acceso denegado a Usuarios, Venta, Compra y Reportes")
    void testCompradorAccesoDenegado() throws Exception {
        mockMvc.perform(get("/usuarios"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/error/403"));

        mockMvc.perform(get("/venta"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/error/403"));

        mockMvc.perform(get("/compra"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/error/403"));

        mockMvc.perform(get("/reportes"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/error/403"));
    }

    @Test
    @WithMockUser(username = "vendedor", roles = {"VENDEDOR"})
    @DisplayName("Eliminar: rechaza GET y exige token CSRF en POST")
    void testEliminarExigePostConCsrf() throws Exception {
        mockMvc.perform(get("/venta/eliminar/1"))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(post("/venta/eliminar/1"))
                .andExpect(redirectedUrl("/error/403"));

        mockMvc.perform(post("/venta/eliminar/1").with(csrf()))
                .andExpect(redirectedUrl("/venta"));
    }

    @Test
    @DisplayName("Un refresh token no autentica peticiones")
    void testRefreshTokenNoAutentica() throws Exception {
        mockMvc.perform(get("/venta").header("Authorization", "Bearer " + jwtService.generateRefreshToken("vendedor")))
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Editar usuario con contraseña vacía conserva la actual")
    void testEditarUsuarioSinCambiarContrasena() throws Exception {
        Usuario vendedor = usuarioRepository.findByNombre("vendedor").orElseThrow();
        String original = vendedor.getPassword();

        mockMvc.perform(post("/usuarios/guardar").with(csrf())
                        .param("usuarioId", vendedor.getUsuarioId().toString())
                        .param("nombre", "vendedor")
                        .param("email", "nuevo@email.com")
                        .param("password", ""))
                .andExpect(redirectedUrl("/usuarios"));

        Usuario editado = usuarioRepository.findByNombre("vendedor").orElseThrow();
        assertEquals("nuevo@email.com", editado.getEmail());
        assertEquals(original, editado.getPassword());
    }
}
