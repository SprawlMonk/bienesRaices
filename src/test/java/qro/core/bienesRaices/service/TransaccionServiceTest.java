package qro.core.bienesRaices.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import qro.core.bienesRaices.propiedad.model.entity.Propiedad;
import qro.core.bienesRaices.propiedad.repository.PropiedadRepository;
import qro.core.bienesRaices.transaccion.model.dto.TransaccionDTO;
import qro.core.bienesRaices.transaccion.model.entity.Transaccion;
import qro.core.bienesRaices.transaccion.repository.TransaccionRepository;
import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.usuario.repository.UsuarioRepository;
import qro.core.bienesRaices.transaccion.service.TransaccionService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias para TransaccionService")
class TransaccionServiceTest {

    @Mock
    private TransaccionRepository transaccionRepository;

    @Mock
    private PropiedadRepository propiedadRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private TransaccionService transaccionService;

    private Usuario comprador;
    private Usuario vendedor;
    private Propiedad propiedad;
    private Transaccion transaccion;

    @BeforeEach
    void setUp() {
        vendedor = Usuario.builder().usuarioId(1).nombre("Vendedor Uno").email("vend@test.com").build();
        comprador = Usuario.builder().usuarioId(2).nombre("Comprador Uno").email("comp@test.com").build();
        propiedad = Propiedad.builder().propiedadId(10).titulo("Casa en Venta").precio(2000000.0).usuario(vendedor).build();
        transaccion = Transaccion.builder()
                .transaccionId(100)
                .propiedad(propiedad)
                .comprador(comprador)
                .vendedor(vendedor)
                .precioFinal(1950000.0)
                .build();
    }

    @Test
    @DisplayName("Crear transacción exitosamente")
    void testCrearTransaccion_Success() {
        TransaccionDTO dto = TransaccionDTO.builder()
                .propiedadId(10)
                .compradorId(2)
                .vendedorId(1)
                .precioFinal(1950000.0)
                .build();

        when(propiedadRepository.findById(10)).thenReturn(Optional.of(propiedad));
        when(usuarioRepository.findById(2)).thenReturn(Optional.of(comprador));
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(vendedor));
        when(transaccionRepository.save(any(Transaccion.class))).thenAnswer(inv -> {
            Transaccion t = inv.getArgument(0);
            t.setTransaccionId(101);
            return t;
        });

        Transaccion creada = transaccionService.crear(dto);

        assertNotNull(creada);
        assertEquals(101, creada.getTransaccionId());
        assertEquals(1950000.0, creada.getPrecioFinal());
        assertEquals(comprador, creada.getComprador());
        assertEquals(vendedor, creada.getVendedor());
    }

    @Test
    @DisplayName("Crear transacción falla si la propiedad no existe")
    void testCrearTransaccion_PropiedadNotFound() {
        TransaccionDTO dto = TransaccionDTO.builder()
                .propiedadId(999)
                .compradorId(2)
                .precioFinal(1000000.0)
                .build();

        when(propiedadRepository.findById(999)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> transaccionService.crear(dto));
    }

    @Test
    @DisplayName("Consultar transacción por ID existente")
    void testReadOne_Success() {
        when(transaccionRepository.findById(100)).thenReturn(Optional.of(transaccion));

        Transaccion result = transaccionService.readOne(100);
        assertNotNull(result);
        assertEquals(100, result.getTransaccionId());
    }

    @Test
    @DisplayName("Consultar transacción por ID inexistente")
    void testReadOne_NotFound() {
        when(transaccionRepository.findById(999)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> transaccionService.readOne(999));
    }

    @Test
    @DisplayName("Consultar todas las transacciones")
    void testReadAll() {
        when(transaccionRepository.findAll()).thenReturn(List.of(transaccion));
        List<Transaccion> lista = transaccionService.readAll();
        assertEquals(1, lista.size());
    }

    @Test
    @DisplayName("Eliminar transacción")
    void testDeleteTransaccion() {
        when(transaccionRepository.findById(100)).thenReturn(Optional.of(transaccion));
        doNothing().when(transaccionRepository).delete(transaccion);

        transaccionService.delete(100);
        verify(transaccionRepository, times(1)).delete(transaccion);
    }
}
