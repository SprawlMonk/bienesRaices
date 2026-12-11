package qro.core.bienesRaices.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import qro.core.bienesRaices.busqueda.model.entity.Busqueda;
import qro.core.bienesRaices.busqueda.repository.BusquedaRepository;
import qro.core.bienesRaices.propiedad.model.entity.Propiedad;
import qro.core.bienesRaices.propiedad.repository.PropiedadRepository;
import qro.core.bienesRaices.reporte.model.dto.ReporteMasBuscadasDTO;
import qro.core.bienesRaices.reporte.model.dto.ReporteMasTiempoDTO;
import qro.core.bienesRaices.reporte.model.dto.ReporteRentaDTO;
import qro.core.bienesRaices.reporte.model.dto.ReporteVendidasRapidoDTO;
import qro.core.bienesRaices.reporte.service.ReporteService;
import qro.core.bienesRaices.transaccion.model.entity.Transaccion;
import qro.core.bienesRaices.transaccion.repository.TransaccionRepository;
import qro.core.bienesRaices.usuario.model.entity.Usuario;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias para ReporteService")
class ReporteServiceTest {

    @Mock
    private PropiedadRepository propiedadRepository;

    @Mock
    private BusquedaRepository busquedaRepository;

    @Mock
    private TransaccionRepository transaccionRepository;

    @InjectMocks
    private ReporteService reporteService;

    private Propiedad propiedad1;
    private Propiedad propiedad2;
    private Busqueda busqueda1;
    private Busqueda busqueda2;
    private Transaccion transaccion1;

    @BeforeEach
    void setUp() {
        Usuario usuario = Usuario.builder().usuarioId(1).nombre("Cliente").email("cliente@test.com").build();

        propiedad1 = Propiedad.builder()
                .propiedadId(1)
                .titulo("Departamento en Juriquilla")
                .tipo("departamento")
                .precio(2500000.0)
                .build();

        propiedad2 = Propiedad.builder()
                .propiedadId(2)
                .titulo("Casa en Corregidora")
                .tipo("casa")
                .precio(3500000.0)
                .build();

        busqueda1 = Busqueda.builder()
                .busquedaId(1)
                .tipoPropiedad("departamento")
                .precioMin(2000000.0)
                .precioMax(3000000.0)
                .build();

        busqueda2 = Busqueda.builder()
                .busquedaId(2)
                .tipoPropiedad("departamento")
                .precioMin(2200000.0)
                .precioMax(2800000.0)
                .build();

        transaccion1 = Transaccion.builder()
                .transaccionId(1)
                .propiedad(propiedad1)
                .comprador(usuario)
                .precioFinal(2400000.0)
                .build();
    }

    @Test
    @DisplayName("Reporte 1: Propiedades más buscadas agrupa y calcula promedios correctamente")
    void testObtenerPropiedadesMasBuscadas() {
        when(busquedaRepository.findAll()).thenReturn(List.of(busqueda1, busqueda2));
        when(propiedadRepository.findAll()).thenReturn(List.of(propiedad1, propiedad2));

        List<ReporteMasBuscadasDTO> reporte = reporteService.obtenerPropiedadesMasBuscadas();

        assertNotNull(reporte);
        assertEquals(1, reporte.size());
        ReporteMasBuscadasDTO item = reporte.get(0);
        assertEquals("departamento", item.getTipoPropiedad());
        assertEquals(2, item.getTotalBusquedas());
        assertEquals(2100000.0, item.getPrecioMinPromedio());
        assertEquals(2900000.0, item.getPrecioMaxPromedio());
        assertEquals(1, item.getPropiedadesDisponibles().size());
    }

    @Test
    @DisplayName("Reporte 2: Propiedades vendidas más rápido calcula porcentaje negociado")
    void testObtenerVendidasMasRapido() {
        when(transaccionRepository.findAll()).thenReturn(List.of(transaccion1));

        List<ReporteVendidasRapidoDTO> reporte = reporteService.obtenerVendidasMasRapido();

        assertNotNull(reporte);
        assertEquals(1, reporte.size());
        ReporteVendidasRapidoDTO item = reporte.get(0);
        assertEquals(2500000.0, item.getPrecioOriginal());
        assertEquals(2400000.0, item.getPrecioFinal());
        assertEquals(100000.0, item.getDiferenciaPrecio());
        assertEquals(4.0, item.getPorcentajeNegociado(), 0.01);
    }

    @Test
    @DisplayName("Reporte 3: Propiedades con más tiempo en la base de datos clasifica vendidas vs disponibles")
    void testObtenerMasTiempoEnBaseDatos() {
        when(propiedadRepository.findAll()).thenReturn(List.of(propiedad1, propiedad2));
        when(transaccionRepository.findAll()).thenReturn(List.of(transaccion1));

        List<ReporteMasTiempoDTO> reporte = reporteService.obtenerMasTiempoEnBaseDatos();

        assertNotNull(reporte);
        assertEquals(2, reporte.size());
        assertTrue(reporte.stream().anyMatch(r -> r.getPropiedad().getPropiedadId() == 1 && r.getEstado().equals("Vendida")));
        assertTrue(reporte.stream().anyMatch(r -> r.getPropiedad().getPropiedadId() == 2 && r.getEstado().startsWith("Disponible")));
    }

    @Test
    @DisplayName("Reporte 4: Propiedades más buscadas en renta")
    void testObtenerMasBuscadasEnRenta() {
        when(busquedaRepository.findAll()).thenReturn(List.of(busqueda1, busqueda2));
        when(propiedadRepository.findAll()).thenReturn(List.of(propiedad1));

        List<ReporteRentaDTO> reporte = reporteService.obtenerMasBuscadasEnRenta();

        assertNotNull(reporte);
        assertFalse(reporte.isEmpty());
        assertEquals("departamento", reporte.get(0).getTipoPropiedad());
        assertEquals(2, reporte.get(0).getCantidadBusquedas());
    }
}
