package qro.core.bienesRaices.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import qro.core.bienesRaices.usuario.model.dto.UsuarioDTO;
import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.usuario.repository.UsuarioRepository;
import qro.core.bienesRaices.usuario.service.UsuarioService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias para UsuarioService")
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario mockUsuario;

    @BeforeEach
    void setUp() {
        mockUsuario = Usuario.builder()
                .usuarioId(1)
                .nombre("juanperez")
                .email("juan@test.com")
                .password("$2a$10$encodedpassword")
                .build();
    }

    @Test
    @DisplayName("Crear usuario encriptando contraseña")
    void testCrearUsuario_EncodesPassword() {
        UsuarioDTO dto = UsuarioDTO.builder()
                .nombre("nuevousuario")
                .email("nuevo@test.com")
                .password("plainTextPassword")
                .build();

        when(passwordEncoder.encode("plainTextPassword")).thenReturn("$2a$10$hashed");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setUsuarioId(2);
            return u;
        });

        Usuario creado = usuarioService.crear(dto);

        assertNotNull(creado);
        assertEquals(2, creado.getUsuarioId());
        assertEquals("$2a$10$hashed", creado.getPassword());
        verify(passwordEncoder, times(1)).encode("plainTextPassword");
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    @DisplayName("Consultar usuario por ID existente")
    void testReadOne_Found() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(mockUsuario));

        Usuario result = usuarioService.readOne(1);
        assertNotNull(result);
        assertEquals("juanperez", result.getNombre());
    }

    @Test
    @DisplayName("Consultar usuario por ID inexistente")
    void testReadOne_NotFound() {
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> usuarioService.readOne(99));
    }

    @Test
    @DisplayName("Consultar todos los usuarios")
    void testReadAll() {
        when(usuarioRepository.findAll()).thenReturn(List.of(mockUsuario));
        List<Usuario> lista = usuarioService.readAll();
        assertEquals(1, lista.size());
    }

    @Test
    @DisplayName("Actualizar usuario modificando contraseña")
    void testUpdateUsuario() {
        UsuarioDTO dto = UsuarioDTO.builder()
                .nombre("juanActualizado")
                .email("juan_new@test.com")
                .password("newSecretPass")
                .build();

        when(usuarioRepository.findById(1)).thenReturn(Optional.of(mockUsuario));
        when(passwordEncoder.encode("newSecretPass")).thenReturn("$2a$10$newhashed");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario updated = usuarioService.update(1, dto);

        assertNotNull(updated);
        assertEquals("juanActualizado", updated.getNombre());
        assertEquals("$2a$10$newhashed", updated.getPassword());
    }

    @Test
    @DisplayName("Eliminar usuario")
    void testDeleteUsuario() {
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(mockUsuario));
        doNothing().when(usuarioRepository).delete(mockUsuario);

        usuarioService.delete(1);
        verify(usuarioRepository, times(1)).delete(mockUsuario);
    }
}
