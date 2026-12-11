package qro.core.bienesRaices.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import qro.core.bienesRaices.propiedad.model.dto.PropiedadDTO;
import qro.core.bienesRaices.propiedad.model.entity.Propiedad;
import qro.core.bienesRaices.propiedad.repository.PropiedadRepository;
import qro.core.bienesRaices.propiedad.service.PropiedadService;
import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.usuario.repository.UsuarioRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias para PropiedadService")
class PropiedadServiceTest {

    @Mock
    private PropiedadRepository propiedadRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PropiedadService propiedadService;

    private Usuario mockUsuario;
    private Propiedad mockPropiedad;

    @BeforeEach
    void setUp() {
        mockUsuario = Usuario.builder()
                .usuarioId(10)
                .nombre("Agente Inmobiliario")
                .email("agente@test.com")
                .build();

        mockPropiedad = Propiedad.builder()
                .propiedadId(100)
                .titulo("Casa en Querétaro")
                .tipo("casa")
                .descripcion("Hermosa residencia")
                .precio(3500000.0)
                .ubicacion("Juriquilla")
                .usuario(mockUsuario)
                .build();
    }

    @Test
    @DisplayName("Crear propiedad exitosamente")
    void testCrearPropiedad() {
        PropiedadDTO dto = PropiedadDTO.builder()
                .titulo("Departamento moderno")
                .tipo("departamento")
                .descripcion("Cerca de centro comercial")
                .precio(2100000.0)
                .ubicacion("Centro")
                .usuarioId(10)
                .build();

        when(usuarioRepository.findById(10)).thenReturn(Optional.of(mockUsuario));
        when(propiedadRepository.save(any(Propiedad.class))).thenAnswer(inv -> {
            Propiedad p = inv.getArgument(0);
            p.setPropiedadId(101);
            return p;
        });

        Propiedad resultado = propiedadService.crear(dto);

        assertNotNull(resultado);
        assertEquals(101, resultado.getPropiedadId());
        assertEquals("Departamento moderno", resultado.getTitulo());
        assertEquals(mockUsuario, resultado.getUsuario());
        verify(propiedadRepository, times(1)).save(any(Propiedad.class));
    }

    @Test
    @DisplayName("Consultar propiedad por ID existente")
    void testReadOne_Found() {
        when(propiedadRepository.findById(100)).thenReturn(Optional.of(mockPropiedad));

        Propiedad resultado = propiedadService.readOne(100);
        assertNotNull(resultado);
        assertEquals("Casa en Querétaro", resultado.getTitulo());
    }

    @Test
    @DisplayName("Consultar propiedad por ID inexistente lanza excepción")
    void testReadOne_NotFound() {
        when(propiedadRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> propiedadService.readOne(999));
    }

    @Test
    @DisplayName("Consultar todas las propiedades")
    void testReadAll() {
        when(propiedadRepository.findAll()).thenReturn(List.of(mockPropiedad));

        List<Propiedad> lista = propiedadService.readAll();
        assertNotNull(lista);
        assertEquals(1, lista.size());
    }

    @Test
    @DisplayName("Actualizar propiedad existente")
    void testUpdatePropiedad() {
        PropiedadDTO updateDto = PropiedadDTO.builder()
                .titulo("Casa remodelada")
                .tipo("casa")
                .descripcion("Descripción actualizada")
                .precio(3800000.0)
                .ubicacion("Juriquilla Poniente")
                .usuarioId(10)
                .build();

        when(propiedadRepository.findById(100)).thenReturn(Optional.of(mockPropiedad));
        when(usuarioRepository.findById(10)).thenReturn(Optional.of(mockUsuario));
        when(propiedadRepository.save(any(Propiedad.class))).thenAnswer(inv -> inv.getArgument(0));

        Propiedad actualizada = propiedadService.update(100, updateDto);

        assertNotNull(actualizada);
        assertEquals("Casa remodelada", actualizada.getTitulo());
        assertEquals(3800000.0, actualizada.getPrecio());
    }

    @Test
    @DisplayName("Eliminar propiedad")
    void testDeletePropiedad() {
        when(propiedadRepository.findById(100)).thenReturn(Optional.of(mockPropiedad));
        doNothing().when(propiedadRepository).delete(mockPropiedad);

        propiedadService.delete(100);
        verify(propiedadRepository, times(1)).delete(mockPropiedad);
    }

    @Test
    @DisplayName("Buscar propiedades por título")
    void testFindByTitulo() {
        when(propiedadRepository.findByTituloContainingIgnoreCase("Querétaro"))
                .thenReturn(List.of(mockPropiedad));

        List<Propiedad> resultado = propiedadService.findByTitulo("Querétaro");
        assertEquals(1, resultado.size());
        assertEquals("Casa en Querétaro", resultado.get(0).getTitulo());
    }
}
