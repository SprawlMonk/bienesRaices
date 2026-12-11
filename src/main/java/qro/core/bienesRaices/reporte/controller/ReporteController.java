package qro.core.bienesRaices.reporte.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import qro.core.bienesRaices.reporte.service.ReporteService;

@Slf4j
@Controller
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping
    public String verReportes(@RequestParam(value = "tipo", required = false, defaultValue = "mas-buscadas") String tipo,
                              Model model) {
        log.debug("Cargando vista de reportes, pestaña seleccionada: {}", tipo);
        model.addAttribute("tipoActual", tipo);
        model.addAttribute("message", "Consultas y Reportes del Sistema Inmobiliario");

        // Cargar datos para todas las consultas para visualización en menú/pestañas
        model.addAttribute("masBuscadas", reporteService.obtenerPropiedadesMasBuscadas());
        model.addAttribute("vendidasRapido", reporteService.obtenerVendidasMasRapido());
        model.addAttribute("masTiempo", reporteService.obtenerMasTiempoEnBaseDatos());
        model.addAttribute("masRenta", reporteService.obtenerMasBuscadasEnRenta());

        return "reportes";
    }
}
