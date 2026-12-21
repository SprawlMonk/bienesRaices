package qro.core.bienesRaices.busqueda.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import qro.core.bienesRaices.busqueda.model.dto.BusquedaDTO;
import qro.core.bienesRaices.busqueda.model.entity.Busqueda;
import qro.core.bienesRaices.busqueda.service.BusquedaService;
import qro.core.bienesRaices.usuario.service.UsuarioService;

import java.util.List;

@Slf4j
@Controller
@RequestMapping("/busqueda")
@RequiredArgsConstructor
public class BusquedaController {

    private final BusquedaService busquedaService;
    private final UsuarioService usuarioService;

    @GetMapping
    public String listarBusquedas(@RequestParam(value = "buscar", required = false) String buscar,
                                  Model model) {
        log.debug("Listando criterios de búsqueda. Filtro: {}", buscar);
        List<Busqueda> busquedas;
        if (buscar != null && !buscar.trim().isEmpty()) {
            busquedas = busquedaService.buscarPorFiltro(buscar.trim());
            model.addAttribute("buscar", buscar);
        } else {
            busquedas = busquedaService.readAll();
        }

        model.addAttribute("busquedas", busquedas);
        model.addAttribute("usuarios", usuarioService.readAll());

        if (!model.containsAttribute("busqueda")) {
            model.addAttribute("busqueda", new BusquedaDTO());
        }
        if (!model.containsAttribute("modoEdicion")) {
            model.addAttribute("modoEdicion", false);
        }
        model.addAttribute("message", "Manejo de CRUD de búsquedas");
        return "busqueda";
    }

    @GetMapping("/nuevo")
    public String nuevaBusqueda() {
        log.debug("Redirigiendo a formulario de nueva búsqueda");
        return "redirect:/busqueda";
    }

    @GetMapping("/editar/{id}")
    public String editarBusqueda(@PathVariable("id") Integer id,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        log.debug("Solicitud para editar búsqueda con ID: {}", id);
        try {
            Busqueda busqueda = busquedaService.readOne(id);
            BusquedaDTO busquedaDTO = BusquedaDTO.builder()
                    .busquedaId(busqueda.getBusquedaId())
                    .tipoPropiedad(busqueda.getTipoPropiedad())
                    .precioMin(busqueda.getPrecioMin())
                    .precioMax(busqueda.getPrecioMax())
                    .ubicacion(busqueda.getUbicacion())
                    .usuarioId(busqueda.getUsuario() != null ? busqueda.getUsuario().getUsuarioId() : null)
                    .build();

            model.addAttribute("busqueda", busquedaDTO);
            model.addAttribute("busquedas", busquedaService.readAll());
            model.addAttribute("usuarios", usuarioService.readAll());
            model.addAttribute("modoEdicion", true);
            model.addAttribute("message", "Manejo de CRUD de búsquedas");
            return "busqueda";
        } catch (Exception e) {
            log.error("Error al cargar búsqueda con ID {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "No se encontró la búsqueda con ID: " + id);
            return "redirect:/busqueda";
        }
    }

    @PostMapping("/guardar")
    public String guardarBusqueda(@Valid @ModelAttribute("busqueda") BusquedaDTO busquedaDTO,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            log.warn("Errores de validación al guardar búsqueda: {}", bindingResult.getAllErrors());
            model.addAttribute("busquedas", busquedaService.readAll());
            model.addAttribute("usuarios", usuarioService.readAll());
            model.addAttribute("modoEdicion", busquedaDTO.getBusquedaId() != null);
            model.addAttribute("message", "Manejo de CRUD de búsquedas");
            return "busqueda";
        }

        try {
            if (busquedaDTO.getBusquedaId() != null && busquedaDTO.getBusquedaId() > 0) {
                log.info("Actualizando búsqueda con ID: {}", busquedaDTO.getBusquedaId());
                busquedaService.update(busquedaDTO.getBusquedaId(), busquedaDTO);
                redirectAttributes.addFlashAttribute("mensajeExito", "Búsqueda actualizada exitosamente.");
            } else {
                log.info("Creando nuevo registro de búsqueda");
                busquedaService.crear(busquedaDTO);
                redirectAttributes.addFlashAttribute("mensajeExito", "Búsqueda guardada exitosamente.");
            }
        } catch (Exception e) {
            log.error("Error al guardar búsqueda: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "Error al guardar la búsqueda: " + e.getMessage());
        }

        return "redirect:/busqueda";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarBusqueda(@PathVariable("id") Integer id,
                                   RedirectAttributes redirectAttributes) {
        log.info("Solicitud para eliminar búsqueda con ID: {}", id);
        try {
            busquedaService.delete(id);
            log.info("Búsqueda #{} eliminada satisfactoriamente", id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Búsqueda eliminada exitosamente.");
        } catch (Exception e) {
            log.error("Error al eliminar la búsqueda con ID {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo eliminar la búsqueda con ID " + id + ": " + e.getMessage());
        }
        return "redirect:/busqueda";
    }
}
