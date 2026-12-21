package qro.core.bienesRaices.propiedad.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import qro.core.bienesRaices.propiedad.model.dto.PropiedadDTO;
import qro.core.bienesRaices.propiedad.model.entity.Propiedad;
import qro.core.bienesRaices.propiedad.service.PropiedadService;
import qro.core.bienesRaices.usuario.service.UsuarioService;

import java.util.List;

@Slf4j
@Controller
@RequestMapping("/venta")
@RequiredArgsConstructor
public class VentaController {

    private final PropiedadService propiedadService;
    private final UsuarioService usuarioService;

    @GetMapping
    public String listarPropiedades(@RequestParam(value = "buscar", required = false) String buscar,
                                    Model model) {
        log.debug("Listando propiedades en venta. Filtro de búsqueda: {}", buscar);
        List<Propiedad> propiedades;
        if (buscar != null && !buscar.trim().isEmpty()) {
            propiedades = propiedadService.findByTitulo(buscar.trim());
            model.addAttribute("buscar", buscar);
        } else {
            propiedades = propiedadService.readAll();
        }

        model.addAttribute("propiedades", propiedades);
        model.addAttribute("usuarios", usuarioService.readAll());

        if (!model.containsAttribute("propiedad")) {
            model.addAttribute("propiedad", new PropiedadDTO());
        }
        if (!model.containsAttribute("modoEdicion")) {
            model.addAttribute("modoEdicion", false);
        }
        model.addAttribute("message", "Manejo de CRUD de ventas");
        return "venta";
    }

    @GetMapping("/nuevo")
    public String nuevaPropiedad() {
        log.debug("Redirigiendo a formulario de nueva propiedad");
        return "redirect:/venta";
    }

    @GetMapping("/editar/{id}")
    public String editarPropiedad(@PathVariable("id") Integer id,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        log.debug("Solicitud para editar propiedad con ID: {}", id);
        try {
            Propiedad propiedad = propiedadService.readOne(id);
            PropiedadDTO propiedadDTO = PropiedadDTO.builder()
                    .propiedadId(propiedad.getPropiedadId())
                    .tipo(propiedad.getTipo())
                    .titulo(propiedad.getTitulo())
                    .descripcion(propiedad.getDescripcion())
                    .precio(propiedad.getPrecio())
                    .ubicacion(propiedad.getUbicacion())
                    .usuarioId(propiedad.getUsuario() != null ? propiedad.getUsuario().getUsuarioId() : null)
                    .build();

            model.addAttribute("propiedad", propiedadDTO);
            model.addAttribute("propiedades", propiedadService.readAll());
            model.addAttribute("usuarios", usuarioService.readAll());
            model.addAttribute("modoEdicion", true);
            model.addAttribute("message", "Manejo de CRUD de ventas");
            return "venta";
        } catch (Exception e) {
            log.error("Error al cargar propiedad con ID {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "No se encontró la propiedad con ID: " + id);
            return "redirect:/venta";
        }
    }

    @PostMapping("/guardar")
    public String guardarPropiedad(@Valid @ModelAttribute("propiedad") PropiedadDTO propiedadDTO,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            log.warn("Errores de validación al guardar propiedad: {}", bindingResult.getAllErrors());
            model.addAttribute("propiedades", propiedadService.readAll());
            model.addAttribute("usuarios", usuarioService.readAll());
            model.addAttribute("modoEdicion", propiedadDTO.getPropiedadId() != null);
            model.addAttribute("message", "Manejo de CRUD de ventas");
            return "venta";
        }

        try {
            if (propiedadDTO.getPropiedadId() != null && propiedadDTO.getPropiedadId() > 0) {
                log.info("Actualizando propiedad con ID: {}", propiedadDTO.getPropiedadId());
                propiedadService.update(propiedadDTO.getPropiedadId(), propiedadDTO);
                redirectAttributes.addFlashAttribute("mensajeExito", "Propiedad '" + propiedadDTO.getTitulo() + "' actualizada exitosamente.");
            } else {
                log.info("Creando nueva propiedad con título: {}", propiedadDTO.getTitulo());
                propiedadService.crear(propiedadDTO);
                redirectAttributes.addFlashAttribute("mensajeExito", "Propiedad '" + propiedadDTO.getTitulo() + "' creada exitosamente.");
            }
        } catch (Exception e) {
            log.error("Error al guardar propiedad: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "Error al guardar propiedad: " + e.getMessage());
        }

        return "redirect:/venta";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarPropiedad(@PathVariable("id") Integer id,
                                    RedirectAttributes redirectAttributes) {
        log.info("Solicitud para eliminar propiedad con ID: {}", id);
        try {
            Propiedad propiedad = propiedadService.readOne(id);
            String titulo = propiedad != null ? propiedad.getTitulo() : ("ID " + id);
            propiedadService.delete(id);
            log.info("Propiedad '{}' eliminada satisfactoriamente", titulo);
            redirectAttributes.addFlashAttribute("mensajeExito", "Propiedad '" + titulo + "' eliminada exitosamente.");
        } catch (Exception e) {
            log.error("Error al eliminar la propiedad con ID {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo eliminar la propiedad con ID " + id + ". Verifique si tiene dependencias asociadas.");
        }
        return "redirect:/venta";
    }
}
