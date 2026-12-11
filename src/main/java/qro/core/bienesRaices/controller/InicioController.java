package qro.core.bienesRaices.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import qro.core.bienesRaices.busqueda.service.BusquedaService;
import qro.core.bienesRaices.propiedad.service.PropiedadService;
import qro.core.bienesRaices.transaccion.service.TransaccionService;
import qro.core.bienesRaices.usuario.service.UsuarioService;

@Slf4j
@Controller
@RequiredArgsConstructor
public class InicioController {

    private final UsuarioService usuarioService;
    private final PropiedadService propiedadService;
    private final TransaccionService transaccionService;
    private final BusquedaService busquedaService;

    @GetMapping("/")
    public String inicio(Model model) {
        log.debug("Cargando página principal de inicio y dashboard");
        model.addAttribute("message", "Qro Bienes Raíces - Sistema Inmobiliario");

        // Métricas informativas para la landing page
        try {
            int totalUsuarios = usuarioService != null ? usuarioService.readAll().size() : 0;
            int totalPropiedades = propiedadService != null ? propiedadService.readAll().size() : 0;
            int totalTransacciones = transaccionService != null ? transaccionService.readAll().size() : 0;
            int totalBusquedas = busquedaService != null ? busquedaService.readAll().size() : 0;

            model.addAttribute("totalUsuarios", totalUsuarios);
            model.addAttribute("totalPropiedades", totalPropiedades);
            model.addAttribute("totalTransacciones", totalTransacciones);
            model.addAttribute("totalBusquedas", totalBusquedas);
            log.info("Dashboard cargado: usuarios={}, propiedades={}, transacciones={}, búsquedas={}",
                    totalUsuarios, totalPropiedades, totalTransacciones, totalBusquedas);
        } catch (Exception e) {
            log.error("Error al calcular métricas para el dashboard de inicio: {}", e.getMessage());
            model.addAttribute("totalUsuarios", 0);
            model.addAttribute("totalPropiedades", 0);
            model.addAttribute("totalTransacciones", 0);
            model.addAttribute("totalBusquedas", 0);
        }

        return "inicio";
    }
}
